# scripts/run_demo.ps1 - Runs the live README demo steps and displays real output
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

Write-Host "Starting Spring Boot application in background..."
$proc = Start-Process -FilePath "$env:JAVA_HOME\bin\java.exe" -ArgumentList "-jar", "target\apartment-maintenance-1.0.0.jar" -PassThru

try {
    Write-Host "Waiting for application on http://localhost:8080..."
    $ready = $false
    for ($i = 0; $i -lt 30; $i++) {
        Start-Sleep -Seconds 1
        try {
            $r = Invoke-WebRequest -Uri "http://localhost:8080/api/reports/summary" -Method Get -UseBasicParsing -TimeoutSec 1
            if ($r.StatusCode -eq 200) { $ready = $true; break }
        } catch {}
    }

    if (-not $ready) {
        Write-Host "Application failed to start on port 8080."
        exit 1
    }
    Write-Host "Application is healthy on http://localhost:8080!`n"

    Write-Host "========================================================"
    Write-Host "1. Resident raises a request"
    Write-Host "POST /api/requests"
    Write-Host "========================================================"
    $body1 = '{"title":"Tap leaking","description":"Kitchen tap","category":"PLUMBING","priority":"HIGH","residentId":1}'
    $res1 = Invoke-RestMethod -Uri "http://localhost:8080/api/requests" -Method Post -ContentType "application/json" -Body $body1
    $res1 | ConvertTo-Json -Depth 5
    Write-Host ""

    Write-Host "========================================================"
    Write-Host "2. Admin assigns plumber (staff 1)"
    Write-Host "PUT /api/requests/1/assign/1"
    Write-Host "========================================================"
    $res2 = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/1/assign/1" -Method Put
    $res2 | ConvertTo-Json -Depth 5
    Write-Host ""

    Write-Host "========================================================"
    Write-Host "3. Staff moves it forward (IN_PROGRESS -> RESOLVED)"
    Write-Host "PUT /api/requests/1/status"
    Write-Host "========================================================"
    $body3a = '{"status":"IN_PROGRESS","remark":"Started work"}'
    $res3a = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/1/status" -Method Put -ContentType "application/json" -Body $body3a
    $res3a | ConvertTo-Json -Depth 5
    Write-Host ""

    $body3b = '{"status":"RESOLVED","remark":"Washer replaced"}'
    $res3b = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/1/status" -Method Put -ContentType "application/json" -Body $body3b
    $res3b | ConvertTo-Json -Depth 5
    Write-Host ""

    Write-Host "========================================================"
    Write-Host "4. Resident gives feedback (closes it)"
    Write-Host "POST /api/requests/1/feedback"
    Write-Host "========================================================"
    $body4 = '{"rating":5,"feedback":"Quick fix"}'
    $res4 = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/1/feedback" -Method Post -ContentType "application/json" -Body $body4
    $res4 | ConvertTo-Json -Depth 5
    Write-Host ""

    Write-Host "========================================================"
    Write-Host "5. History and summary"
    Write-Host "GET /api/requests/1/history"
    Write-Host "========================================================"
    $res5a = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/1/history" -Method Get
    $res5a | ConvertTo-Json -Depth 5
    Write-Host ""

    Write-Host "GET /api/reports/summary"
    $res5b = Invoke-RestMethod -Uri "http://localhost:8080/api/reports/summary" -Method Get
    $res5b | ConvertTo-Json -Depth 5
    Write-Host ""

    Write-Host "========================================================"
    Write-Host "6. Billing"
    Write-Host "POST /api/bills/generate"
    Write-Host "========================================================"
    $body6 = '{"billingMonth":"2026-10","amount":2500,"dueDate":"2026-10-31"}'
    $res6a = Invoke-RestMethod -Uri "http://localhost:8080/api/bills/generate" -Method Post -ContentType "application/json" -Body $body6
    $res6a | ConvertTo-Json -Depth 5
    Write-Host ""

    Write-Host "POST /api/bills/1/pay"
    $res6b = Invoke-RestMethod -Uri "http://localhost:8080/api/bills/1/pay" -Method Post
    $res6b | ConvertTo-Json -Depth 5
    Write-Host ""

    Write-Host "========================================================"
    Write-Host "VIVA ERROR DEMOS"
    Write-Host "========================================================"

    Write-Host "`n-- Error 1: Skip a status (OPEN -> RESOLVED) --"
    Write-Host "PUT /api/requests/2/status (Expected: 400 InvalidOperationException)"
    try {
        $bodyErr1 = '{"status":"RESOLVED","remark":"Skipping straight to resolved"}'
        $null = Invoke-RestMethod -Uri "http://localhost:8080/api/requests" -Method Post -ContentType "application/json" -Body '{"title":"Test Error 1","category":"PLUMBING","priority":"LOW","residentId":1}'
        Invoke-RestMethod -Uri "http://localhost:8080/api/requests/2/status" -Method Put -ContentType "application/json" -Body $bodyErr1
    } catch {
        $stream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($stream)
        $reader.ReadToEnd()
    }

    Write-Host "`n-- Error 2: Skill mismatch (Electrician assigned to Plumbing) --"
    Write-Host "PUT /api/requests/2/assign/2 (Expected: 400 InvalidOperationException)"
    try {
        Invoke-RestMethod -Uri "http://localhost:8080/api/requests/2/assign/2" -Method Put
    } catch {
        $stream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($stream)
        $reader.ReadToEnd()
    }

    Write-Host "`n-- Error 3: Busy staff (Assigning already assigned staff) --"
    Write-Host "PUT /api/requests/3/assign/1 (Expected: 400 InvalidOperationException)"
    try {
        $null = Invoke-RestMethod -Uri "http://localhost:8080/api/requests" -Method Post -ContentType "application/json" -Body '{"title":"Test Error 3","category":"PLUMBING","priority":"LOW","residentId":1}'
        # Staff 1 was assigned to req 1 and req 1 is CLOSED, so assign staff 1 to req 2 first:
        $null = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/2/assign/1" -Method Put
        # Now staff 1 is busy with req 2. Try assigning staff 1 to req 3:
        Invoke-RestMethod -Uri "http://localhost:8080/api/requests/3/assign/1" -Method Put
    } catch {
        $stream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($stream)
        $reader.ReadToEnd()
    }

    Write-Host "`n-- Error 4: Validation failure (Missing required fields) --"
    Write-Host "POST /api/requests with {} (Expected: 400 with fieldErrors)"
    try {
        Invoke-RestMethod -Uri "http://localhost:8080/api/requests" -Method Post -ContentType "application/json" -Body '{}'
    } catch {
        $stream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($stream)
        $reader.ReadToEnd()
    }

    Write-Host "`n-- Error 5: Unknown ID (Non-existent apartment) --"
    Write-Host "GET /api/apartments/9999 (Expected: 404 ResourceNotFoundException)"
    try {
        Invoke-RestMethod -Uri "http://localhost:8080/api/apartments/9999" -Method Get
    } catch {
        $stream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($stream)
        $reader.ReadToEnd()
    }
    Write-Host ""
} finally {
    Write-Host "Stopping background application..."
    if ($proc -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force }
}
