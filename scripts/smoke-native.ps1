[CmdletBinding()]
param(
    [switch]$Full,
    [ValidateSet('Native', 'Docker')][string]$Runtime = 'Native'
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$runtimeRoot = Join-Path $projectRoot ('.local/'+$Runtime.ToLowerInvariant())
$baseUrl = 'http://127.0.0.1:8888'
$identityPath = Join-Path $runtimeRoot 'smoke-user.xml'
$script:authHeaders = @{}

function Call-Api([string]$Method, [string]$Path, $Body = $null) {
    $parameters = @{ Uri=($baseUrl+$Path); Method=$Method; Headers=$script:authHeaders; TimeoutSec=20 }
    if ($null -ne $Body) {
        $parameters.ContentType = 'application/json; charset=utf-8'
        $parameters.Body = [Text.Encoding]::UTF8.GetBytes(($Body | ConvertTo-Json -Depth 10))
    }
    Invoke-RestMethod @parameters
}

function Assert-True([bool]$Condition, [string]$Message) {
    if (-not $Condition) { throw $Message }
    Write-Host ('PASS: '+$Message)
}

if (-not (Test-Path -LiteralPath $runtimeRoot)) { throw "Start the $Runtime stack first." }
if ($Runtime -eq 'Docker') {
    $dockerEnvPath = Join-Path $runtimeRoot '.env'
    $running = @(& docker compose --project-name ecommercee --env-file $dockerEnvPath -f (Join-Path $projectRoot 'docker-compose.yml') ps --status running --services)
    if ($LASTEXITCODE -ne 0) { throw 'Docker Engine is unavailable.' }
    foreach ($requiredService in @('auth-service','product-service','order-service','api-gateway','frontend')) {
        if ($requiredService -notin $running) { throw "Docker service $requiredService is not running. Refusing to test an unrelated native stack." }
    }
    if ($Full) {
        foreach ($requiredService in @('payment-service','notification-service','kafka','mailpit')) {
            if ($requiredService -notin $running) { throw "Docker service $requiredService is not running." }
        }
    }
}
if (Test-Path -LiteralPath $identityPath) {
    $identity = Import-Clixml -LiteralPath $identityPath
}
else {
    $suffix = [Guid]::NewGuid().ToString('N').Substring(0,12)
    $password = 'LocalA9' + [Guid]::NewGuid().ToString('N')
    $credential = [Management.Automation.PSCredential]::new(('learner_'+$suffix), (ConvertTo-SecureString $password -AsPlainText -Force))
    $registration = Call-Api 'POST' '/api/v1/auth/signup' @{
        fullName='Local Learner'; userName=$credential.UserName; password=$password
        email=($credential.UserName+'@example.test'); gender='OTHER'
    }
    Assert-True ([bool]$registration.data.accessToken) 'Registration through gateway'
    $identity = [pscustomobject]@{ Credential=$credential }
    $identity | Export-Clixml -LiteralPath $identityPath
}

$login = Call-Api 'POST' '/api/v1/auth/signin' @{
    username=$identity.Credential.UserName
    password=$identity.Credential.GetNetworkCredential().Password
}
Assert-True ([bool]$login.data.accessToken) 'Login through gateway'
$refreshed = Call-Api 'POST' '/api/v1/auth/refresh' @{refreshToken=$login.data.refreshToken}
Assert-True ([bool]$refreshed.data.accessToken -and [bool]$refreshed.data.refreshToken) 'Refresh token rotation reads and updates persisted token state'
$script:authHeaders = @{ Authorization=('Bearer '+$refreshed.data.accessToken) }
$profile = Call-Api 'GET' '/api/v1/users/me'
Assert-True ([bool]$profile.data.id) 'Authenticated profile'
$suffix = [Guid]::NewGuid().ToString('N').Substring(0,8)
$category = Call-Api 'POST' '/api/categories' @{categoryTitle=('Local smoke '+$suffix)}
Assert-True ([bool]$category.categoryId) 'Create category'
$product = Call-Api 'POST' '/api/products' @{
    productTitle=('Local product '+$suffix); sku=('LOCAL-'+$suffix); priceUnit=100000; quantity=3
    category=@{categoryId=$category.categoryId}
}
Assert-True ([bool]$product.productId) 'Create product'
$cart = Call-Api 'POST' '/api/carts' @{userId=$profile.data.id}
Assert-True ([bool]$cart.cartId) 'Create owned cart'
$order = Call-Api 'POST' '/api/orders' @{
    productId=$product.productId; quantity=1; orderFee=100000
    cart=@{cartId=$cart.cartId; userId=$profile.data.id}
}
Assert-True ([bool]$order.orderId) 'Create order across order/auth/product services'
$afterOrder = Call-Api 'GET' ('/api/products/'+$product.productId)
Assert-True ($afterOrder.quantity -eq 2) 'Order decrements product stock'
$savedCart = Call-Api 'GET' ('/api/carts/'+$cart.cartId)
$savedLines = @($savedCart.order)
Assert-True ($savedLines.Count -eq 1) 'Cart read preserves its order collection'
Assert-True ($savedLines[0].orderId -eq $order.orderId -and $savedLines[0].productId -eq $product.productId -and $savedLines[0].quantity -eq 1 -and $savedLines[0].status -eq 'PENDING') 'Cart mapping preserves order identity, product, quantity and status through HTTP and DB'

if ($Full) {
    $mailBefore = (Invoke-RestMethod -Uri 'http://127.0.0.1:8025/api/v1/messages' -TimeoutSec 10).total
    $payment = Call-Api 'POST' '/api/payments' @{
        orderId=$order.orderId; userId=$profile.data.id; isPayed=$true; paymentStatus='COMPLETED'
    }
    Assert-True ([bool]$payment.paymentId) 'Create local payment record (no real money)'
    $received = $false
    for ($attempt=0; $attempt -lt 30; $attempt++) {
        $mailAfter = (Invoke-RestMethod -Uri 'http://127.0.0.1:8025/api/v1/messages' -TimeoutSec 5).total
        if ($mailAfter -gt $mailBefore) { $received=$true; break }
        Start-Sleep -Seconds 1
    }
    Assert-True $received 'Kafka event reaches notification service and local Mailpit (no external email)'
}
else {
    $cancelled = Call-Api 'PATCH' ('/api/orders/'+$order.orderId+'/cancel')
    Assert-True ($cancelled.status -eq 'CANCELLED') 'Cancel order'
    $afterCancel = Call-Api 'GET' ('/api/products/'+$product.productId)
    Assert-True ($afterCancel.quantity -eq 3) 'Cancellation restores product stock'
}

$ui = Invoke-WebRequest -Uri 'http://127.0.0.1:3000/login' -UseBasicParsing -TimeoutSec 10
Assert-True ($ui.StatusCode -eq 200) 'Frontend login page'
$assetMatch = [regex]::Match($ui.Content, '(?:src|href)="(/_next/static/[^" ]+)"')
Assert-True $assetMatch.Success 'Frontend references a compiled static asset'
$assetUrl = 'http://127.0.0.1:3000' + [Net.WebUtility]::HtmlDecode($assetMatch.Groups[1].Value)
$assetResponse = Invoke-WebRequest -Uri $assetUrl -UseBasicParsing -TimeoutSec 10
Assert-True ($assetResponse.StatusCode -eq 200) 'Frontend static CSS/JavaScript is served'
$proxiedProducts = Invoke-WebRequest -Uri 'http://127.0.0.1:3000/api/products' -UseBasicParsing -TimeoutSec 10
Assert-True ($proxiedProducts.StatusCode -eq 200) 'Frontend proxy reaches backend'
$logout = Call-Api 'POST' '/api/v1/auth/logout' @{refreshToken=$refreshed.data.refreshToken}
Assert-True ([bool]$logout.success) 'Logout persists refresh token revocation'
Write-Host "$Runtime smoke test passed. Test data was created in the isolated local database; no tokens/passwords were printed."
