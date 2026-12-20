[CmdletBinding()]
param(
    [ValidateSet('Setup', 'Build', 'Start', 'Status', 'Stop')]
    [string]$Action = 'Status',
    [ValidateSet('Core', 'Full')]
    [string]$Profile = 'Core',
    [switch]$Rebuild
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$runtimeRoot = Join-Path $projectRoot '.local/native'
$logRoot = Join-Path $runtimeRoot 'logs'
$toolsRoot = Join-Path $env:LOCALAPPDATA 'EcommerceTools'
$mysqlHome = Join-Path $toolsRoot 'mysql-8.4.13.1-winx64'
$statePath = Join-Path $runtimeRoot 'processes.json'
$credentialPath = Join-Path $runtimeRoot 'credentials.xml'
$utf8 = [Text.UTF8Encoding]::new($false)
$script:processRecords = @()
$savedEnvironment = @{}

function Write-Utf8([string]$Path, [string]$Text) {
    [IO.File]::WriteAllText($Path, $Text, $utf8)
}

function Set-TaskEnvironment([string]$Name, [string]$Value) {
    if (-not $savedEnvironment.ContainsKey($Name)) {
        $savedEnvironment[$Name] = [Environment]::GetEnvironmentVariable($Name, 'Process')
    }
    [Environment]::SetEnvironmentVariable($Name, $Value, 'Process')
}

function New-RandomValue {
    $bytes = New-Object byte[] 32
    $generator = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $generator.GetBytes($bytes) }
    finally { $generator.Dispose() }
    return [Convert]::ToBase64String($bytes)
}

function Test-Port([int]$Port) {
    $client = [Net.Sockets.TcpClient]::new()
    try {
        $connection = $client.ConnectAsync('127.0.0.1', $Port)
        return ($connection.Wait(500) -and $client.Connected)
    }
    catch { return $false }
    finally { $client.Dispose() }
}

function Get-OwnedProcess($Record) {
    if ($null -eq $Record) { return $null }
    $process = Get-Process -Id $Record.Id -ErrorAction SilentlyContinue
    if ($process -and $process.Path -eq $Record.Path -and
        $process.StartTime.ToUniversalTime().ToString('o') -eq $Record.StartedAt) {
        return $process
    }
    return $null
}

function Save-Processes {
    Write-Utf8 $statePath (ConvertTo-Json -InputObject @($script:processRecords) -Depth 5)
}

function Start-OwnedProcess([string]$Name, [string]$Executable, [string[]]$Arguments, [string]$Directory) {
    $record = $script:processRecords | Where-Object Name -eq $Name | Select-Object -First 1
    if (Get-OwnedProcess $record) { return }
    $argumentLine = ($Arguments | ForEach-Object { '"' + $_.Replace('"', '\"') + '"' }) -join ' '
    $parameters = @{
        FilePath = $Executable
        WorkingDirectory = $Directory
        WindowStyle = 'Hidden'
        PassThru = $true
        RedirectStandardOutput = Join-Path $logRoot ($Name + '.out.log')
        RedirectStandardError = Join-Path $logRoot ($Name + '.err.log')
    }
    if ($argumentLine) { $parameters.ArgumentList = $argumentLine }
    $process = Start-Process @parameters
    $script:processRecords = @($script:processRecords | Where-Object Name -ne $Name)
    $script:processRecords += [pscustomobject]@{
        Name = $Name; Id = $process.Id; Path = [IO.Path]::GetFullPath($Executable)
        StartedAt = $process.StartTime.ToUniversalTime().ToString('o')
    }
    Save-Processes
    Write-Host ("Started {0} (PID {1})" -f $Name, $process.Id)
}

function Wait-Http([string]$Name, [string]$Url, [int]$TimeoutSeconds = 120, [switch]$AllowUnauthorized) {
    $timer = [Diagnostics.Stopwatch]::StartNew()
    while ($timer.Elapsed.TotalSeconds -lt $TimeoutSeconds) {
        $record = $script:processRecords | Where-Object Name -eq $Name | Select-Object -First 1
        if (-not (Get-OwnedProcess $record)) {
            # Windows can briefly report a PID before its executable path is available.
            if (-not (Get-Process -Id $record.Id -ErrorAction SilentlyContinue)) {
                throw "$Name exited. Check .local/native/logs/$Name.err.log and $Name.out.log."
            }
            Start-Sleep -Milliseconds 200
            continue
        }
        try {
            $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 3
            if ($response.StatusCode -eq 200) { Write-Host "$Name HTTP ready"; return }
        }
        catch {
            if ($AllowUnauthorized -and $_.Exception.Response -and [int]$_.Exception.Response.StatusCode -eq 401) {
                Write-Host "$Name HTTP reachable; health endpoint requires a token (API smoke test still required)."
                return
            }
        }
        Start-Sleep -Seconds 1
    }
    throw "$Name did not become healthy. See .local/native/logs."
}

function Install-MySql {
    if (Test-Path -LiteralPath (Join-Path $mysqlHome 'bin/mysqld.exe')) { return }
    $downloads = Join-Path $toolsRoot 'downloads'
    New-Item -ItemType Directory -Path $downloads -Force | Out-Null
    $archive = Join-Path $downloads 'mysql-8.4.13.1-winx64.zip'
    Write-Host 'Downloading the official MySQL 8.4 Windows archive.'
    & curl.exe -f -L --silent --show-error --connect-timeout 15 --max-time 600 --output $archive 'https://dev.mysql.com/get/Downloads/MySQL-8.4/mysql-8.4.13.1-winx64.zip'
    if ($LASTEXITCODE -ne 0) { throw 'MySQL download failed.' }
    if ((Get-FileHash -LiteralPath $archive -Algorithm MD5).Hash -ne 'd05e97a33b1bb0f49d88f09447bc3f9c') {
        throw 'MySQL package checksum does not match the official download page.'
    }
    Expand-Archive -LiteralPath $archive -DestinationPath $toolsRoot -Force
}

function Invoke-MySql([string]$Sql, [Management.Automation.PSCredential]$Credential) {
    $clientConfig = Join-Path $runtimeRoot 'client.tmp.cnf'
    $sqlPath = Join-Path $runtimeRoot 'query.tmp.sql'
    $password = $Credential.GetNetworkCredential().Password
    Write-Utf8 $clientConfig "[client]`nhost=127.0.0.1`nport=3307`nuser=$($Credential.UserName)`npassword=$password`n"
    Write-Utf8 $sqlPath $Sql
    try {
        $process = Start-Process -FilePath (Join-Path $mysqlHome 'bin/mysql.exe') -ArgumentList @("--defaults-extra-file=`"$clientConfig`"", '--batch') -WindowStyle Hidden -PassThru -Wait -RedirectStandardInput $sqlPath -RedirectStandardOutput (Join-Path $logRoot 'mysql-client.out.log') -RedirectStandardError (Join-Path $logRoot 'mysql-client.err.log')
        if ($process.ExitCode -ne 0) { throw 'MySQL command failed. See .local/native/logs/mysql-client.err.log (credentials are not printed).' }
    }
    finally {
        Remove-Item -LiteralPath $clientConfig, $sqlPath -Force -ErrorAction SilentlyContinue
    }
}

function Initialize-Database {
    Install-MySql
    if (-not (Test-Path -LiteralPath $credentialPath)) {
        $rootSecret = ConvertTo-SecureString (New-RandomValue) -AsPlainText -Force
        $appSecret = ConvertTo-SecureString (New-RandomValue) -AsPlainText -Force
        [pscustomobject]@{
            Root = [Management.Automation.PSCredential]::new('root', $rootSecret)
            App = [Management.Automation.PSCredential]::new('ecommerce_local', $appSecret)
            Jwt = ConvertTo-SecureString (New-RandomValue) -AsPlainText -Force
        } | Export-Clixml -LiteralPath $credentialPath
    }
    $script:credentials = Import-Clixml -LiteralPath $credentialPath
    $dataPath = Join-Path $runtimeRoot 'mysql-data'
    $mysqlConfig = Join-Path $runtimeRoot 'mysql.ini'
    $base = $mysqlHome.Replace('\', '/')
    $data = $dataPath.Replace('\', '/')
    $errorLog = (Join-Path $logRoot 'mysql-server.log').Replace('\', '/')
    Write-Utf8 $mysqlConfig "[mysqld]`nbasedir=$base`ndatadir=$data`nport=3307`nbind-address=127.0.0.1`nmysqlx=0`nmax_connections=50`ninnodb_buffer_pool_size=128M`ntable_open_cache=128`nlog-error=$errorLog`n"
    if (-not (Test-Path -LiteralPath (Join-Path $dataPath 'mysql'))) {
        if (Test-Path -LiteralPath $dataPath) { throw 'A partial data directory already exists; inspect it instead of overwriting it.' }
        & (Join-Path $mysqlHome 'bin/mysqld.exe') "--defaults-file=$mysqlConfig" --initialize-insecure
        if ($LASTEXITCODE -ne 0) { throw 'MySQL initialization failed; see mysql-server.log.' }
    }
    $ownedMySql = $script:processRecords | Where-Object Name -eq 'mysql' | Select-Object -First 1
    if ((Test-Port 3307) -and -not (Get-OwnedProcess $ownedMySql)) {
        throw 'Port 3307 is already used by another process. Nothing was stopped or overwritten.'
    }
    Start-OwnedProcess 'mysql' (Join-Path $mysqlHome 'bin/mysqld.exe') @("--defaults-file=$mysqlConfig") $projectRoot
    for ($attempt=0; $attempt -lt 60 -and -not (Test-Port 3307); $attempt++) { Start-Sleep -Seconds 1 }
    if (-not (Test-Port 3307)) { throw 'MySQL did not start; see mysql-server.log.' }
    $initialized = Join-Path $runtimeRoot 'root-password-set'
    if (-not (Test-Path -LiteralPath $initialized)) {
        $emptyCredential = [Management.Automation.PSCredential]::new('root', [Security.SecureString]::new())
        $rootPassword = $script:credentials.Root.GetNetworkCredential().Password
        Invoke-MySql "ALTER USER 'root'@'localhost' IDENTIFIED BY '$rootPassword';" $emptyCredential
        Write-Utf8 $initialized 'Root password initialized. Do not remove credentials.xml.'
    }
    $appPassword = $script:credentials.App.GetNetworkCredential().Password
    $sql = "CREATE USER IF NOT EXISTS 'ecommerce_local'@'localhost' IDENTIFIED BY '$appPassword';`n"
    foreach ($database in @('authservice','productservice','orderservice','inventoryservice','paymentservice','shippingservice','promotionservice','notificationservice')) {
        $sql += "CREATE DATABASE IF NOT EXISTS $database CHARACTER SET utf8mb4; GRANT ALL ON $database.* TO 'ecommerce_local'@'localhost';`n"
    }
    Invoke-MySql $sql $script:credentials.Root
    Write-Host 'MySQL ready on 127.0.0.1:3307; local credentials are encrypted with Windows DPAPI.'
}

function Start-Messaging {
    $kafkaHome = Join-Path $toolsRoot 'kafka_2.13-3.7.1'
    if (-not (Test-Path -LiteralPath (Join-Path $kafkaHome 'libs/kafka_2.13-3.7.1.jar'))) {
        $archive = Join-Path $toolsRoot 'downloads/kafka_2.13-3.7.1.tgz'
        $checksum = Invoke-WebRequest -Uri 'https://archive.apache.org/dist/kafka/3.7.1/kafka_2.13-3.7.1.tgz.sha512' -UseBasicParsing -TimeoutSec 30
        & curl.exe -f -L --silent --show-error --max-time 600 --output $archive 'https://archive.apache.org/dist/kafka/3.7.1/kafka_2.13-3.7.1.tgz'
        if ($LASTEXITCODE -ne 0) { throw 'Kafka download failed.' }
        $actual = (Get-FileHash -LiteralPath $archive -Algorithm SHA512).Hash
        if (-not (($checksum.Content -replace '\s', '').ToUpperInvariant()).Contains($actual)) { throw 'Kafka checksum mismatch.' }
        & tar.exe -xzf $archive -C $toolsRoot
        if ($LASTEXITCODE -ne 0) { throw 'Kafka extraction failed.' }
    }
    $brokerRecord = $script:processRecords | Where-Object Name -eq 'kafka' | Select-Object -First 1
    if ((Test-Port 9092) -and -not (Get-OwnedProcess $brokerRecord)) { throw 'Port 9092 is occupied by another process.' }
    $brokerProperties = Join-Path $runtimeRoot 'kafka.properties'
    $brokerData = (Join-Path $runtimeRoot 'kafka-data').Replace('\', '/')
    Write-Utf8 $brokerProperties @"
process.roles=broker,controller
node.id=1
controller.quorum.voters=1@127.0.0.1:9093
listeners=PLAINTEXT://127.0.0.1:9092,CONTROLLER://127.0.0.1:9093
advertised.listeners=PLAINTEXT://127.0.0.1:9092
listener.security.protocol.map=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT
controller.listener.names=CONTROLLER
inter.broker.listener.name=PLAINTEXT
log.dirs=$brokerData
num.partitions=1
offsets.topic.num.partitions=1
offsets.topic.replication.factor=1
transaction.state.log.replication.factor=1
transaction.state.log.min.isr=1
group.initial.rebalance.delay.ms=0
log.segment.bytes=104857600
"@
    $java = Join-Path $env:JAVA_HOME 'bin/java.exe'
    $classPath = Join-Path $kafkaHome 'libs/*'
    if (-not (Test-Path -LiteralPath (Join-Path $runtimeRoot 'kafka-data/meta.properties'))) {
        $clusterId = & $java -cp $classPath kafka.tools.StorageTool random-uuid
        if ($LASTEXITCODE -ne 0) { throw 'Kafka cluster ID creation failed.' }
        & $java -cp $classPath kafka.tools.StorageTool format -t $clusterId -c $brokerProperties
        if ($LASTEXITCODE -ne 0) { throw 'Kafka storage initialization failed.' }
    }
    Start-OwnedProcess 'kafka' $java @('-Xms64m','-Xmx256m','-XX:ActiveProcessorCount=2','-cp',$classPath,'kafka.Kafka',$brokerProperties) $projectRoot
    for ($attempt=0; $attempt -lt 90 -and -not (Test-Port 9092); $attempt++) { Start-Sleep -Seconds 1 }
    if (-not (Test-Port 9092)) { throw 'Kafka did not start. See kafka.err.log and kafka.out.log.' }

    $mailpit = Join-Path $toolsRoot 'mailpit/mailpit.exe'
    if (-not (Test-Path -LiteralPath $mailpit)) {
        $archive = Join-Path $toolsRoot 'downloads/mailpit-windows-amd64.zip'
        & curl.exe -f -L --silent --show-error --max-time 180 --output $archive 'https://github.com/axllent/mailpit/releases/download/v1.35.1/mailpit-windows-amd64.zip'
        if ($LASTEXITCODE -ne 0) { throw 'Mailpit download failed.' }
        if ((Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash -ne '9d2c3cff5066130b4ec441a6d4e8bc53bc291ad9eaaab640ae120f912d708d27') { throw 'Mailpit checksum mismatch.' }
        Expand-Archive -LiteralPath $archive -DestinationPath (Split-Path -Parent $mailpit) -Force
    }
    $mailRecord = $script:processRecords | Where-Object Name -eq 'mailpit' | Select-Object -First 1
    if (((Test-Port 1025) -or (Test-Port 8025)) -and -not (Get-OwnedProcess $mailRecord)) { throw 'Mailpit ports 1025/8025 are occupied.' }
    Start-OwnedProcess 'mailpit' $mailpit @('--listen','127.0.0.1:8025','--smtp','127.0.0.1:1025') $projectRoot
    Wait-Http 'mailpit' 'http://127.0.0.1:8025'
    Write-Host 'Kafka ready on 9092; email is captured locally at http://localhost:8025, not sent to real recipients.'
}

function Build-Application {
    foreach ($record in $script:processRecords) {
        if ($record.Name -like '*-service' -or $record.Name -eq 'api-gateway' -or $record.Name -eq 'frontend') {
            if (Get-OwnedProcess $record) { throw 'Stop the native application before rebuilding: run native.ps1 -Action Stop, then Build, then Start.' }
        }
    }
    Push-Location $projectRoot
    try {
        Set-TaskEnvironment 'MAVEN_OPTS' '-Xmx640m'
        & .\mvnw.cmd -B -ntp verify
        if ($LASTEXITCODE -ne 0) { throw 'Backend build/tests failed.' }
        Push-Location (Join-Path $projectRoot 'frontend')
        try {
            if (-not (Test-Path -LiteralPath 'node_modules')) {
                & npm.cmd ci --no-audit --no-fund
                if ($LASTEXITCODE -ne 0) { throw 'npm ci failed.' }
            }
            & npm.cmd run build
            if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed.' }
        }
        finally { Pop-Location }
    }
    finally { Pop-Location }
}

New-Item -ItemType Directory -Path $logRoot -Force | Out-Null
$lock = $null
try {
    $lock = [IO.File]::Open((Join-Path $runtimeRoot 'run.lock'), 'OpenOrCreate', 'ReadWrite', 'None')
    if (Test-Path -LiteralPath $statePath) { $script:processRecords = Get-Content -LiteralPath $statePath -Raw | ConvertFrom-Json }
    if ($Action -eq 'Status') {
        foreach ($record in $script:processRecords) {
            [pscustomobject]@{Name=$record.Name; PID=$record.Id; Running=[bool](Get-OwnedProcess $record)}
        }
        if (-not $script:processRecords.Count) { Write-Host 'No native processes recorded.' }
        return
    }
    if ($Action -eq 'Stop') {
        foreach ($record in @($script:processRecords | Sort-Object @{Expression={ $_.Name -eq 'mysql' }})) {
            $process = Get-OwnedProcess $record
            if ($process) {
                if ($record.Name -eq 'mysql' -and (Test-Path -LiteralPath $credentialPath)) {
                    $script:credentials = Import-Clixml -LiteralPath $credentialPath
                    Invoke-MySql 'SHUTDOWN;' $script:credentials.Root
                    $process.WaitForExit(15000) | Out-Null
                }
                else { Stop-Process -Id $process.Id -ErrorAction Stop }
                Write-Host ('Stopped ' + $record.Name)
            }
        }
        $script:processRecords = @()
        Save-Processes
        Write-Host 'Native processes stopped; database files were kept.'
        return
    }
    $javaHome = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
    if ($javaHome) {
        Set-TaskEnvironment 'JAVA_HOME' $javaHome
        Set-TaskEnvironment 'Path' ((Join-Path $javaHome 'bin') + ';' + $env:Path)
    }
    if ($Action -eq 'Build') { Build-Application; return }
    Initialize-Database
    if ($Action -eq 'Setup') {
        if ($Profile -eq 'Full') { Start-Messaging }
        return
    }

    $modules = @('auth-service','product-service','order-service','api-gateway')
    if ($Profile -eq 'Full') { $modules = @('auth-service','product-service','order-service','inventory-service','shipping-service','promotion-service','payment-service','notification-service','api-gateway') }
    $needsBuild = $Rebuild.IsPresent
    foreach ($module in $modules) {
        if (-not (Test-Path -LiteralPath (Join-Path $projectRoot "$module/target/$module-1.0-SNAPSHOT.jar"))) { $needsBuild = $true }
    }
    if (-not (Test-Path -LiteralPath (Join-Path $projectRoot 'frontend/.next/standalone/server.js'))) { $needsBuild = $true }
    if ($needsBuild) { Build-Application }

    Set-TaskEnvironment 'MYSQL_HOST' '127.0.0.1'
    Set-TaskEnvironment 'MYSQL_PORT' '3307'
    Set-TaskEnvironment 'MYSQL_USER' $script:credentials.App.UserName
    Set-TaskEnvironment 'MYSQL_PASSWORD' $script:credentials.App.GetNetworkCredential().Password
    Set-TaskEnvironment 'SPRING_DATASOURCE_USERNAME' $script:credentials.App.UserName
    Set-TaskEnvironment 'SPRING_DATASOURCE_PASSWORD' $script:credentials.App.GetNetworkCredential().Password
    $jwtCredential = [Management.Automation.PSCredential]::new('jwt', $script:credentials.Jwt)
    Set-TaskEnvironment 'JWT_SECRET' $jwtCredential.GetNetworkCredential().Password
    Set-TaskEnvironment 'JWT_ISSUER' 'ecommerce-auth-service'
    Set-TaskEnvironment 'AUTH_SERVICE_URL' 'http://127.0.0.1:8088'
    Set-TaskEnvironment 'PRODUCT_SERVICE_URL' 'http://127.0.0.1:8086'
    Set-TaskEnvironment 'ORDER_SERVICE_URL' 'http://127.0.0.1:8084'
    Set-TaskEnvironment 'KAFKA_SERVERS' '127.0.0.1:9092'
    Set-TaskEnvironment 'MAIL_USERNAME' 'ecommerce@example.test'
    Set-TaskEnvironment 'MAIL_PASSWORD' 'unused-local-smtp'
    if ($Profile -eq 'Full') { Start-Messaging }
    $gatewayText = Get-Content -LiteralPath (Join-Path $projectRoot 'api-gateway/src/main/resources/application.yml') -Raw
    $gatewayText = $gatewayText -replace 'http://[a-z]+-service:', 'http://127.0.0.1:'
    $gatewayPath = Join-Path $runtimeRoot 'gateway.yml'
    Write-Utf8 $gatewayPath $gatewayText
    $ports = @{'auth-service'=8088; 'product-service'=8086; 'order-service'=8084; 'api-gateway'=8888; 'inventory-service'=8082; 'shipping-service'=8087; 'promotion-service'=8093; 'payment-service'=8085; 'notification-service'=8089}
    foreach ($module in $modules) {
        $record = $script:processRecords | Where-Object Name -eq $module | Select-Object -First 1
        if ((Test-Port $ports[$module]) -and -not (Get-OwnedProcess $record)) { throw "Port $($ports[$module]) is occupied by another process; nothing was stopped." }
        $jarPath = Join-Path $projectRoot "$module/target/$module-1.0-SNAPSHOT.jar"
        $javaArguments = @('-Xms32m','-Xmx192m','-XX:ActiveProcessorCount=2','-jar',$jarPath,'--server.address=127.0.0.1',"--server.port=$($ports[$module])",'--management.tracing.enabled=false','--spring.datasource.hikari.maximum-pool-size=3')
        if ($module -ne 'api-gateway') {
            $database = $module.Replace('-', '')
            $javaArguments += "--spring.datasource.url=jdbc:mysql://127.0.0.1:3307/${database}?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true"
        }
        if ($module -eq 'api-gateway') { $javaArguments += ('--spring.config.additional-location=file:' + $gatewayPath.Replace('\','/')) }
        if ($module -eq 'notification-service') {
            $javaArguments += @('--spring.mail.host=127.0.0.1','--spring.mail.port=1025','--spring.mail.properties.mail.smtp.auth=false','--spring.mail.properties.mail.smtp.starttls.enable=false','--spring.mail.properties.mail.smtp.starttls.required=false','--management.server.address=127.0.0.1')
        }
        if ($module -eq 'promotion-service') { $javaArguments += '--ecommerce.services.product=http://127.0.0.1:8086' }
        Start-OwnedProcess $module (Join-Path $env:JAVA_HOME 'bin/java.exe') $javaArguments $projectRoot
        $healthPort = if ($module -eq 'notification-service') { 9090 } else { $ports[$module] }
        $healthPath = if ($module -eq 'promotion-service') { '/promotion/actuator/health' } else { '/actuator/health' }
        Wait-Http $module "http://127.0.0.1:$healthPort$healthPath" -AllowUnauthorized:($module -in @('order-service','inventory-service','payment-service'))
    }
    $frontendRecord = $script:processRecords | Where-Object Name -eq 'frontend' | Select-Object -First 1
    if ((Test-Port 3000) -and -not (Get-OwnedProcess $frontendRecord)) { throw 'Port 3000 is occupied by another process.' }
    Set-TaskEnvironment 'PORT' '3000'
    Set-TaskEnvironment 'HOSTNAME' '127.0.0.1'
    # Standalone output does not include public/static assets automatically.
    foreach ($asset in @('public', '.next/static')) {
        $sourceAssets = Join-Path (Join-Path $projectRoot 'frontend') $asset
        $targetAssets = Join-Path (Join-Path $projectRoot 'frontend/.next/standalone') $asset
        if (Test-Path -LiteralPath $sourceAssets) {
            New-Item -ItemType Directory -Path $targetAssets -Force | Out-Null
            & robocopy.exe $sourceAssets $targetAssets /E /NFL /NDL /NJH /NJS /NP /R:1 /W:1 | Out-Null
            if ($LASTEXITCODE -ge 8) { throw 'Frontend static asset synchronization failed.' }
        }
    }
    Start-OwnedProcess 'frontend' (Get-Command node.exe).Source @('.next/standalone/server.js') (Join-Path $projectRoot 'frontend')
    Wait-Http 'frontend' 'http://127.0.0.1:3000/login'
    Write-Host "$Profile learning stack ready: http://localhost:3000 ; gateway http://localhost:8888"
    if ($Profile -eq 'Core') { Write-Host 'Payment/Kafka/notification/promotion are not started by this core profile. Use -Profile Full when needed.' }
}
finally {
    foreach ($name in $savedEnvironment.Keys) { [Environment]::SetEnvironmentVariable($name, $savedEnvironment[$name], 'Process') }
    if ($lock) { $lock.Dispose() }
}
