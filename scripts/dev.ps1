[CmdletBinding()]
param(
    [ValidateSet('Check', 'Build', 'Start')]
    [string]$Action = 'Check'
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot

# Existing VS Code terminals may still have PATH from before the installation.
$userJavaHome = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
if ($userJavaHome -and (Test-Path -LiteralPath (Join-Path $userJavaHome 'bin/java.exe'))) {
    $env:JAVA_HOME = $userJavaHome
    $env:Path = (Join-Path $userJavaHome 'bin') + ';' + $env:Path
}
$dockerBin = Join-Path $env:ProgramFiles 'Docker/Docker/resources/bin'
if (Test-Path -LiteralPath $dockerBin) {
    $env:Path = $dockerBin + ';' + $env:Path
}

function Assert-ExitCode([string]$operation) {
    if ($LASTEXITCODE -ne 0) { throw "$operation failed (exit $LASTEXITCODE)." }
}

Push-Location $projectRoot
try {
    foreach ($tool in @('java', 'node', 'npm.cmd')) {
        if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) {
            throw "Missing $tool. Restart VS Code after installing the required tools."
        }
    }

    & java -version
    Assert-ExitCode 'Java check'
    & .\mvnw.cmd --version
    Assert-ExitCode 'Maven Wrapper check'
    & node --version
    Assert-ExitCode 'Node check'

    if ($Action -eq 'Build') {
        $env:MAVEN_OPTS = '-Xmx768m'
        & .\mvnw.cmd -B -ntp verify
        Assert-ExitCode 'Backend build and tests'
        Push-Location (Join-Path $projectRoot 'frontend')
        try {
            & npm.cmd ci --no-audit --no-fund
            Assert-ExitCode 'Frontend dependency install'
            & npm.cmd run build
            Assert-ExitCode 'Frontend build'
        }
        finally { Pop-Location }
        Write-Host 'Builds passed. This does not verify databases or the full running system.'
        return
    }

    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        throw 'Docker Desktop is missing or its installation is incomplete.'
    }
    & docker compose version
    Assert-ExitCode 'Compose check'
    & docker compose config --quiet
    Assert-ExitCode 'Compose configuration check'
    & docker info --format '{{.ServerVersion}}'
    if ($LASTEXITCODE -ne 0) {
        throw 'Docker engine is unavailable. Use scripts/native.ps1 -Action Start to run on Windows without Docker, or fix Windows/WSL for Docker mode. See LOCAL_SETUP.md. No containers were started.'
    }

    if ($Action -eq 'Start') {
        # Do not build all Java images concurrently on a 16 GB development PC.
        & docker compose --parallel 1 build
        Assert-ExitCode 'Container builds'
        & docker compose up -d --wait --wait-timeout 240
        Assert-ExitCode 'Container startup'
        & docker compose ps --all
        Assert-ExitCode 'Container status'
        Write-Host 'Containers started. Check http://localhost:3000 and run an API smoke test.'
    }
    else { Write-Host 'Tooling, Compose configuration and Docker engine checks passed.' }
}
finally { Pop-Location }
