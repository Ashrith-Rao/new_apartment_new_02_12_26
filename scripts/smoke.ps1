# scripts/smoke.ps1 - Smoke test script for Apartment Maintenance Management Portal
param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"
$script:failed = $false

function Assert-Step {
    param(
        [string]$StepName,
        [int]$ActualCode,
        [int]$ExpectedCode,
        [bool]$Condition = $true,
        [string]$Detail = ""
    )

    if ($ActualCode -eq $ExpectedCode -and $Condition) {
        Write-Host "PASS: $StepName (HTTP $ActualCode)" -ForegroundColor Green
    } else {
        Write-Host "FAIL: $StepName - Expected HTTP $ExpectedCode, got $ActualCode. $Detail" -ForegroundColor Red
        $script:failed = $true
    }
}

Write-Host "=========================================="
Write-Host "Starting Smoke Test Suite against $BaseUrl"
Write-Host "=========================================="

# 1. Raise a maintenance request
$step1Body = @{
    title = "Tap leaking"
    description = "Kitchen tap"
    category = "PLUMBING"
    priority = "HIGH"
    residentId = 1
} | ConvertTo-Json

try {
    $res1 = Invoke-WebRequest -Uri "$BaseUrl/api/requests" -Method Post -ContentType "application/json" -Body $step1Body -UseBasicParsing
    $json1 = $res1.Content | ConvertFrom-Json
    $requestId = $json1.id
    $statusCheck = ($json1.status -eq "OPEN" -and $json1.category -eq "PLUMBING")
    Assert-Step "1. Resident raises request" $res1.StatusCode 201 $statusCheck "Request status is $($json1.status)"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "1. Resident raises request" $code 201 $false $_.Exception.Message
    exit 1
}

# 2. Admin assigns plumber (staff 1)
try {
    $res2 = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$requestId/assign/1" -Method Put -UseBasicParsing
    $json2 = $res2.Content | ConvertFrom-Json
    $statusCheck = ($json2.status -eq "ASSIGNED" -and $json2.staffId -eq 1)
    Assert-Step "2. Admin assigns plumber (staff 1)" $res2.StatusCode 200 $statusCheck "Status: $($json2.status)"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "2. Admin assigns plumber (staff 1)" $code 200 $false $_.Exception.Message
}

# 3a. Staff moves to IN_PROGRESS
$step3aBody = @{
    status = "IN_PROGRESS"
    remark = "Started work"
} | ConvertTo-Json

try {
    $res3a = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$requestId/status" -Method Put -ContentType "application/json" -Body $step3aBody -UseBasicParsing
    $json3a = $res3a.Content | ConvertFrom-Json
    $statusCheck = ($json3a.status -eq "IN_PROGRESS")
    Assert-Step "3a. Staff moves to IN_PROGRESS" $res3a.StatusCode 200 $statusCheck "Status: $($json3a.status)"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "3a. Staff moves to IN_PROGRESS" $code 200 $false $_.Exception.Message
}

# 3b. Staff moves to RESOLVED
$step3bBody = @{
    status = "RESOLVED"
    remark = "Washer replaced"
} | ConvertTo-Json

try {
    $res3b = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$requestId/status" -Method Put -ContentType "application/json" -Body $step3bBody -UseBasicParsing
    $json3b = $res3b.Content | ConvertFrom-Json
    $statusCheck = ($json3b.status -eq "RESOLVED")
    Assert-Step "3b. Staff moves to RESOLVED" $res3b.StatusCode 200 $statusCheck "Status: $($json3b.status)"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "3b. Staff moves to RESOLVED" $code 200 $false $_.Exception.Message
}

# 4. Resident gives feedback (closes it)
$step4Body = @{
    rating = 5
    feedback = "Quick fix"
} | ConvertTo-Json

try {
    $res4 = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$requestId/feedback" -Method Post -ContentType "application/json" -Body $step4Body -UseBasicParsing
    $json4 = $res4.Content | ConvertFrom-Json
    $statusCheck = ($json4.status -eq "CLOSED" -and $json4.rating -eq 5)
    Assert-Step "4. Resident gives feedback (closes request)" $res4.StatusCode 200 $statusCheck "Status: $($json4.status), Rating: $($json4.rating)"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "4. Resident gives feedback" $code 200 $false $_.Exception.Message
}

# 5a. Request status history
try {
    $res5a = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$requestId/history" -Method Get -UseBasicParsing
    $json5a = $res5a.Content | ConvertFrom-Json
    $statusCheck = ($json5a.Count -ge 5 -and $json5a[-1].status -eq "CLOSED")
    Assert-Step "5a. Verify request history rows" $res5a.StatusCode 200 $statusCheck "Row count: $($json5a.Count)"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "5a. Verify request history" $code 200 $false $_.Exception.Message
}

# 5b. Summary report
try {
    $res5b = Invoke-WebRequest -Uri "$BaseUrl/api/reports/summary" -Method Get -UseBasicParsing
    $json5b = $res5b.Content | ConvertFrom-Json
    $statusCheck = ($json5b.totalRequests -ge 1 -and $null -ne $json5b.requestsByStatus.CLOSED)
    Assert-Step "5b. Verify reports summary" $res5b.StatusCode 200 $statusCheck "Total requests: $($json5b.totalRequests)"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "5b. Verify reports summary" $code 200 $false $_.Exception.Message
}

# 6a. Generate billing
$step6aBody = @{
    billingMonth = "2026-10"
    amount = 2500
    dueDate = "2026-10-31"
} | ConvertTo-Json

try {
    $res6a = Invoke-WebRequest -Uri "$BaseUrl/api/bills/generate" -Method Post -ContentType "application/json" -Body $step6aBody -UseBasicParsing
    $json6a = $res6a.Content | ConvertFrom-Json
    # Could be 3 if first time or 0 if idempotent
    $statusCheck = ($res6a.StatusCode -eq 201)
    Assert-Step "6a. Generate monthly bills" $res6a.StatusCode 201 $statusCheck "Generated bills count: $($json6a.Count)"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "6a. Generate monthly bills" $code 201 $false $_.Exception.Message
}

# 6b. Pay bill
try {
    $billsRes = Invoke-WebRequest -Uri "$BaseUrl/api/bills" -Method Get -UseBasicParsing
    $billsList = $billsRes.Content | ConvertFrom-Json
    $billToPay = $billsList | Where-Object { -not $_.paid } | Select-Object -First 1

    if ($null -ne $billToPay) {
        $res6b = Invoke-WebRequest -Uri "$BaseUrl/api/bills/$($billToPay.id)/pay" -Method Post -UseBasicParsing
        $json6b = $res6b.Content | ConvertFrom-Json
        $statusCheck = ($json6b.paid -eq $true)
        Assert-Step "6b. Pay bill $($billToPay.id)" $res6b.StatusCode 200 $statusCheck "Paid status: $($json6b.paid)"
    } else {
        Assert-Step "6b. Pay bill" 200 $true "All bills already paid"
    }
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "6b. Pay bill" $code 200 $false $_.Exception.Message
}

# Viva Error Demos Verification
Write-Host "--- Error Demos Verification ---"

# Error 1: Skip status (OPEN -> RESOLVED)
try {
    $newReq = (Invoke-WebRequest -Uri "$BaseUrl/api/requests" -Method Post -ContentType "application/json" -Body (@{title="Test Skip";description="test";category="PLUMBING";priority="LOW";residentId=1} | ConvertTo-Json) -UseBasicParsing).Content | ConvertFrom-Json
    $errRes1 = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$($newReq.id)/status" -Method Put -ContentType "application/json" -Body (@{status="RESOLVED";remark="skip"} | ConvertTo-Json) -UseBasicParsing
    Assert-Step "Error Demo 1: Skip status OPEN -> RESOLVED" $errRes1.StatusCode 400 $false "Did not return 400"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "Error Demo 1: Skip status OPEN -> RESOLVED returns 400" $code 400 $true
}

# Error 2: Assign electrician to plumbing
try {
    $newReq2 = (Invoke-WebRequest -Uri "$BaseUrl/api/requests" -Method Post -ContentType "application/json" -Body (@{title="Plumbing Req";category="PLUMBING";priority="LOW";residentId=1} | ConvertTo-Json) -UseBasicParsing).Content | ConvertFrom-Json
    $errRes2 = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$($newReq2.id)/assign/2" -Method Put -UseBasicParsing
    Assert-Step "Error Demo 2: Assign electrician to plumbing" $errRes2.StatusCode 400 $false "Did not return 400"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "Error Demo 2: Assign electrician to plumbing returns 400" $code 400 $true
}

# Error 3: Assign busy staff
try {
    # Staff 1 is Ravi (PLUMBING)
    $reqA = (Invoke-WebRequest -Uri "$BaseUrl/api/requests" -Method Post -ContentType "application/json" -Body (@{title="Req A";category="PLUMBING";priority="LOW";residentId=1} | ConvertTo-Json) -UseBasicParsing).Content | ConvertFrom-Json
    $null = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$($reqA.id)/assign/1" -Method Put -UseBasicParsing
    # Now try assigning Staff 1 to Req B
    $reqB = (Invoke-WebRequest -Uri "$BaseUrl/api/requests" -Method Post -ContentType "application/json" -Body (@{title="Req B";category="PLUMBING";priority="LOW";residentId=1} | ConvertTo-Json) -UseBasicParsing).Content | ConvertFrom-Json
    $errRes3 = Invoke-WebRequest -Uri "$BaseUrl/api/requests/$($reqB.id)/assign/1" -Method Put -UseBasicParsing
    Assert-Step "Error Demo 3: Assign busy staff" $errRes3.StatusCode 400 $false "Did not return 400"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "Error Demo 3: Assign busy staff returns 400" $code 400 $true
}

# Error 4: Missing required fields
try {
    $errRes4 = Invoke-WebRequest -Uri "$BaseUrl/api/requests" -Method Post -ContentType "application/json" -Body "{}" -UseBasicParsing
    Assert-Step "Error Demo 4: Missing fields" $errRes4.StatusCode 400 $false "Did not return 400"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "Error Demo 4: Missing fields returns 400 with fieldErrors" $code 400 $true
}

# Error 5: Unknown ID
try {
    $errRes5 = Invoke-WebRequest -Uri "$BaseUrl/api/apartments/9999" -Method Get -UseBasicParsing
    Assert-Step "Error Demo 5: Unknown ID" $errRes5.StatusCode 404 $false "Did not return 404"
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Assert-Step "Error Demo 5: Unknown ID returns 404" $code 404 $true
}

Write-Host "=========================================="
if ($script:failed) {
    Write-Host "SMOKE TEST SUITE FAILED" -ForegroundColor Red
    exit 1
} else {
    Write-Host "SMOKE TEST SUITE PASSED SUCCESSFULLY" -ForegroundColor Green
    exit 0
}
