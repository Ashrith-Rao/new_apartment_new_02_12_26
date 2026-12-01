#!/usr/bin/env bash
# scripts/verify.sh - Verification script for Linux/macOS
set -e

cleanup() {
    if [ -n "$APP_PID" ] && kill -0 "$APP_PID" 2>/dev/null; then
        echo "Stopping application PID $APP_PID..."
        kill "$APP_PID" 2>/dev/null || true
        wait "$APP_PID" 2>/dev/null || true
    fi
}
trap cleanup EXIT INT TERM

echo "=========================================="
echo "PHASE 1: Building and Running Tests"
echo "=========================================="

./mvnw -q clean verify

echo "=========================================="
echo "PHASE 2: Starting Application"
echo "=========================================="

JAR_FILE="target/apartment-maintenance-1.0.0.jar"
if [ ! -f "$JAR_FILE" ]; then
    ./mvnw -q package -DskipTests
fi

java -jar "$JAR_FILE" &
APP_PID=$!

echo "Application started with PID $APP_PID. Waiting for readiness (up to 60s)..."

READY=0
for i in {1..30}; do
    sleep 2
    if curl -s -o /dev/null -w "%{http_code}" "http://localhost:8080/api/reports/summary" | grep -q "200"; then
        READY=1
        echo "Application is ready!"
        break
    fi
done

if [ "$READY" -ne 1 ]; then
    echo "Timed out waiting for application to become ready."
    exit 1
fi

echo "=========================================="
echo "PHASE 3: Running Smoke Test Suite"
echo "=========================================="

./scripts/smoke.sh "http://localhost:8080"
echo "Verification complete!"
