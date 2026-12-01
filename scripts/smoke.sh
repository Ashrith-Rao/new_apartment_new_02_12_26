#!/usr/bin/env bash
# scripts/smoke.sh - Smoke test script for Apartment Maintenance Management Portal
# Uses curl and python3 (no jq)

set -e

BASE_URL="${1:-http://localhost:8080}"
FAILED=0

assert_step() {
    local step_name="$1"
    local actual_code="$2"
    local expected_code="$3"
    local condition="$4"
    local detail="$5"

    if [ "$actual_code" -eq "$expected_code" ] && [ "$condition" -eq 1 ]; then
        echo -e "\033[0;32mPASS: $step_name (HTTP $actual_code)\033[0m"
    else
        echo -e "\033[0;31mFAIL: $step_name - Expected HTTP $expected_code, got $actual_code. $detail\033[0m"
        FAILED=1
    fi
}

echo "=========================================="
echo "Starting Smoke Test Suite against $BASE_URL"
echo "=========================================="

# 1. Resident raises a request
RES1_FILE=$(mktemp)
CODE1=$(curl -s -o "$RES1_FILE" -w "%{http_code}" -X POST "$BASE_URL/api/requests" \
    -H "Content-Type: application/json" \
    -d '{"title":"Tap leaking","description":"Kitchen tap","category":"PLUMBING","priority":"HIGH","residentId":1}')

REQ_ID=$(python3 -c "import sys, json; data=json.load(open('$RES1_FILE')); print(data.get('id', ''))" 2>/dev/null || grep -o '"id":[0-9]*' "$RES1_FILE" | head -1 | cut -d: -f2)
STATUS1=$(python3 -c "import sys, json; data=json.load(open('$RES1_FILE')); print(data.get('status', ''))" 2>/dev/null || grep -o '"status":"[^"]*"' "$RES1_FILE" | head -1 | cut -d'"' -f4)

COND1=0
if [ "$STATUS1" = "OPEN" ] && [ -n "$REQ_ID" ]; then
    COND1=1
fi
assert_step "1. Resident raises request" "$CODE1" 201 "$COND1" "ID=$REQ_ID Status=$STATUS1"
rm -f "$RES1_FILE"

# 2. Admin assigns plumber (staff 1)
RES2_FILE=$(mktemp)
CODE2=$(curl -s -o "$RES2_FILE" -w "%{http_code}" -X PUT "$BASE_URL/api/requests/$REQ_ID/assign/1")
STATUS2=$(python3 -c "import sys, json; data=json.load(open('$RES2_FILE')); print(data.get('status', ''))" 2>/dev/null || grep -o '"status":"[^"]*"' "$RES2_FILE" | head -1 | cut -d'"' -f4)
STAFF2=$(python3 -c "import sys, json; data=json.load(open('$RES2_FILE')); print(data.get('staffId', ''))" 2>/dev/null || grep -o '"staffId":[0-9]*' "$RES2_FILE" | head -1 | cut -d: -f2)

COND2=0
if [ "$STATUS2" = "ASSIGNED" ] && [ "$STAFF2" = "1" ]; then
    COND2=1
fi
assert_step "2. Admin assigns plumber (staff 1)" "$CODE2" 200 "$COND2" "Status=$STATUS2 StaffId=$STAFF2"
rm -f "$RES2_FILE"

# 3a. Staff moves to IN_PROGRESS
RES3A_FILE=$(mktemp)
CODE3A=$(curl -s -o "$RES3A_FILE" -w "%{http_code}" -X PUT "$BASE_URL/api/requests/$REQ_ID/status" \
    -H "Content-Type: application/json" \
    -d '{"status":"IN_PROGRESS","remark":"Started work"}')
STATUS3A=$(python3 -c "import sys, json; data=json.load(open('$RES3A_FILE')); print(data.get('status', ''))" 2>/dev/null || grep -o '"status":"[^"]*"' "$RES3A_FILE" | head -1 | cut -d'"' -f4)

COND3A=0
if [ "$STATUS3A" = "IN_PROGRESS" ]; then
    COND3A=1
fi
assert_step "3a. Staff moves to IN_PROGRESS" "$CODE3A" 200 "$COND3A" "Status=$STATUS3A"
rm -f "$RES3A_FILE"

# 3b. Staff moves to RESOLVED
RES3B_FILE=$(mktemp)
CODE3B=$(curl -s -o "$RES3B_FILE" -w "%{http_code}" -X PUT "$BASE_URL/api/requests/$REQ_ID/status" \
    -H "Content-Type: application/json" \
    -d '{"status":"RESOLVED","remark":"Washer replaced"}')
STATUS3B=$(python3 -c "import sys, json; data=json.load(open('$RES3B_FILE')); print(data.get('status', ''))" 2>/dev/null || grep -o '"status":"[^"]*"' "$RES3B_FILE" | head -1 | cut -d'"' -f4)

COND3B=0
if [ "$STATUS3B" = "RESOLVED" ]; then
    COND3B=1
fi
assert_step "3b. Staff moves to RESOLVED" "$CODE3B" 200 "$COND3B" "Status=$STATUS3B"
rm -f "$RES3B_FILE"

# 4. Resident gives feedback (closes request)
RES4_FILE=$(mktemp)
CODE4=$(curl -s -o "$RES4_FILE" -w "%{http_code}" -X POST "$BASE_URL/api/requests/$REQ_ID/feedback" \
    -H "Content-Type: application/json" \
    -d '{"rating":5,"feedback":"Quick fix"}')
STATUS4=$(python3 -c "import sys, json; data=json.load(open('$RES4_FILE')); print(data.get('status', ''))" 2>/dev/null || grep -o '"status":"[^"]*"' "$RES4_FILE" | head -1 | cut -d'"' -f4)

COND4=0
if [ "$STATUS4" = "CLOSED" ]; then
    COND4=1
fi
assert_step "4. Resident gives feedback (closes request)" "$CODE4" 200 "$COND4" "Status=$STATUS4"
rm -f "$RES4_FILE"

# 5a. Request status history
RES5A_FILE=$(mktemp)
CODE5A=$(curl -s -o "$RES5A_FILE" -w "%{http_code}" -X GET "$BASE_URL/api/requests/$REQ_ID/history")
COUNT5A=$(python3 -c "import sys, json; data=json.load(open('$RES5A_FILE')); print(len(data))" 2>/dev/null || grep -c '"status"' "$RES5A_FILE" || echo 0)

COND5A=0
if [ "$COUNT5A" -ge 5 ]; then
    COND5A=1
fi
assert_step "5a. Verify request history rows" "$CODE5A" 200 "$COND5A" "Row count=$COUNT5A"
rm -f "$RES5A_FILE"

# 5b. Summary report
RES5B_FILE=$(mktemp)
CODE5B=$(curl -s -o "$RES5B_FILE" -w "%{http_code}" -X GET "$BASE_URL/api/reports/summary")
TOTAL_REQ=$(python3 -c "import sys, json; data=json.load(open('$RES5B_FILE')); print(data.get('totalRequests', 0))" 2>/dev/null || grep -o '"totalRequests":[0-9]*' "$RES5B_FILE" | cut -d: -f2)

COND5B=0
if [ -n "$TOTAL_REQ" ] && [ "$TOTAL_REQ" -ge 1 ]; then
    COND5B=1
fi
assert_step "5b. Verify reports summary" "$CODE5B" 200 "$COND5B" "TotalRequests=$TOTAL_REQ"
rm -f "$RES5B_FILE"

# 6a. Billing generation
RES6A_FILE=$(mktemp)
CODE6A=$(curl -s -o "$RES6A_FILE" -w "%{http_code}" -X POST "$BASE_URL/api/bills/generate" \
    -H "Content-Type: application/json" \
    -d '{"billingMonth":"2026-10","amount":2500,"dueDate":"2026-10-31"}')

assert_step "6a. Generate monthly bills" "$CODE6A" 201 1 "Bills generated"
rm -f "$RES6A_FILE"

# 6b. Pay bill
RES6B_FILE=$(mktemp)
CODE6B=$(curl -s -o "$RES6B_FILE" -w "%{http_code}" -X POST "$BASE_URL/api/bills/1/pay")
assert_step "6b. Pay bill 1" "$CODE6B" 200 1 "Bill paid"
rm -f "$RES6B_FILE"

# Error cases verification
echo "--- Error Demos Verification ---"

# Error 1: Skip status OPEN -> RESOLVED
ERR1_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$BASE_URL/api/requests/$REQ_ID/status" \
    -H "Content-Type: application/json" \
    -d '{"status":"RESOLVED","remark":"invalid"}')
assert_step "Error Demo 1: Skip status returns 400" "$ERR1_CODE" 400 1 "Returned 400 as expected"

# Error 2: Assign electrician to plumbing
ERR2_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$BASE_URL/api/requests/$REQ_ID/assign/2")
assert_step "Error Demo 2: Skill mismatch returns 400" "$ERR2_CODE" 400 1 "Returned 400 as expected"

# Error 3: Unknown id
ERR3_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/api/apartments/9999")
assert_step "Error Demo 3: Unknown ID returns 404" "$ERR3_CODE" 404 1 "Returned 404 as expected"

echo "=========================================="
if [ "$FAILED" -ne 0 ]; then
    echo -e "\033[0;31mSMOKE TEST SUITE FAILED\033[0m"
    exit 1
else
    echo -e "\033[0;32mSMOKE TEST SUITE PASSED SUCCESSFULLY\033[0m"
    exit 0
fi
