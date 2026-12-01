# scripts/verify.ps1 - End-to-end build, test, and verification harness for Windows
param()

$ErrorActionPreference = "Stop"

# Ensure JDK 17 is in PATH and JAVA_HOME
$jdk17 = Get-ChildItem "C:\Program Files\Eclipse Adoptium" -Filter "jdk-17*" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($jdk17) {
    $env:JAVA_HOME = $jdk17.FullName
    $env:Path = "$($jdk17.FullName)\bin;$env:Path"
}

Write-Host "=========================================="
Write-Host "PHASE 1: Building and Running Tests"
Write-Host "=========================================="

& .\mvnw.cmd -q clean verify
if ($LASTEXITCODE -ne 0) {
    Write-Host "Build and test verification failed with exit code $LASTEXITCODE" -ForegroundColor Red
    exit $LASTEXITCODE
}
Write-Host "Build & unit/integration tests passed successfully." -ForegroundColor Green

Write-Host "=========================================="
Write-Host "PHASE 2: Starting Application Background Process"
Write-Host "=========================================="

$jarPath = "target\apartment-maintenance-1.0.0.jar"
if (-not (Test-Path $jarPath)) {
    Write-Host "JAR file not found at $jarPath, packaging..."
    & .\mvnw.cmd -q package -DskipTests
}

$appProcess = $null
try {
    # Launch Spring Boot app using JDK 17
    $javaBin = if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) { "$env:JAVA_HOME\bin\java.exe" } else { "java" }
    $appProcess = Start-Process -FilePath $javaBin -ArgumentList "-jar", $jarPath -PassThru

    Write-Host "Waiting for application to become healthy on http://localhost:8080 (up to 60s)..."
    $ready = $false
    $timeout = 60
    $elapsed = 0

    while ($elapsed -lt $timeout) {
        Start-Sleep -Seconds 2
        $elapsed += 2

        try {
            $resp = Invoke-WebRequest -Uri "http://localhost:8080/api/reports/summary" -Method Get -UseBasicParsing -TimeoutSec 2
            if ($resp.StatusCode -eq 200) {
                $ready = $true
                break
            }
        } catch {
            # Still booting
        }
    }

    if (-not $ready) {
        Write-Host "Timed out waiting for application to start on port 8080." -ForegroundColor Red
        exit 1
    }

    Write-Host "Application is healthy on http://localhost:8080 after ${elapsed}s." -ForegroundColor Green

    Write-Host "=========================================="
    Write-Host "PHASE 3: Running Smoke Test Suite"
    Write-Host "=========================================="

    & .\scripts\smoke.ps1 -BaseUrl "http://localhost:8080"
    $smokeExitCode = $LASTEXITCODE

    if ($smokeExitCode -ne 0) {
        Write-Host "Smoke tests failed with exit code $smokeExitCode" -ForegroundColor Red
        exit $smokeExitCode
    } else {
        Write-Host "All verification checks passed cleanly!" -ForegroundColor Green
    }
} finally {
    Write-Host "=========================================="
    Write-Host "Stopping background application process..."
    Write-Host "=========================================="
    if ($null -ne $appProcess -and -not $appProcess.HasExited) {
        Stop-Process -Id $appProcess.Id -Force -ErrorAction SilentlyContinue
        Write-Host "Stopped process ID $($appProcess.Id)"
    }
    # Double check port 8080 cleanup
    $conn = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
    if ($conn) {
        Stop-Process -Id $conn.OwningProcess -Force -ErrorAction SilentlyContinue
    }
}
