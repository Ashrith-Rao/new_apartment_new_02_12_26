# Verification Log (VERIFY_LOG.md)

## Summary of Verification Loop
- **Target Exit Condition**: One complete iteration where Maven compile/test and the automated verification harness pass with zero failures and no code changes made during that iteration, followed by a confirmed clean run from untouched code.
- **Docker Verification Status**: Docker daemon not available in environment (marked "not available" in `ENV_REPORT.md` due to missing WSL subsystem and reboot requirement); skipped per Step 3 instructions.

---

### Iteration 1
- **Date/Time**: 2026-10-27T22:43:00+05:30
- **Commands Run**:
  `$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot'; .\mvnw.cmd test`
- **Pass/Fail Counts**:
  - Tests run: 11
  - Passed: 2
  - Failed: 9
- **What Failed**:
  1. H2 `GenerationType.IDENTITY` column counters did not reset across `@BeforeEach` `deleteAll()` calls, resulting in entity IDs incrementing beyond 1-3 (e.g. 4, 5, 6) in subsequent tests and triggering `ResourceNotFoundException (404)` on expected IDs 1-3.
  2. String assertion in `test8_billGenerationAndPayment` checked for substring `"already paid"`, whereas `BillService.java` produced `"has already been paid on ..."`.
- **What Changed**:
  1. Replaced `deleteAll()` in `ApartmentMaintenanceIntegrationTests.java` with `JdbcTemplate` executing `SET REFERENTIAL_INTEGRITY FALSE; TRUNCATE TABLE ... RESTART IDENTITY; SET REFERENTIAL_INTEGRITY TRUE;` before each test, guaranteeing clean, isolated entity IDs (1-3) on each test run.
  2. Updated `BillService.java` error message to `"Bill with id " + id + " is already paid on " + bill.getPaidDate()`.

---

### Iteration 2
- **Date/Time**: 2026-10-27T22:44:21+05:30
- **Commands Run**:
  1. `$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot'; .\mvnw.cmd test`
  2. `powershell -ExecutionPolicy Bypass -File .\scripts\verify.ps1`
- **Pass/Fail Counts**:
  - `.\mvnw.cmd test`: 11 passed, 0 failed, 0 errors, 0 skipped.
  - `.\scripts\verify.ps1`: Failed at Maven compile step (`invalid flag: --release`).
- **What Failed**:
  - `verify.ps1` checked if `$env:JAVA_HOME` was non-empty; the terminal session initially had a stale reference to Java 8, causing Maven to invoke javac 1.8 which does not support `--release 17`.
- **What Changed**:
  - Updated `scripts/verify.ps1` to detect and assign JDK 17 (`C:\Program Files\Eclipse Adoptium\jdk-17*`) to `$env:JAVA_HOME` and `$env:Path` unconditionally, and use the resolved java binary when launching the background process.

---

### Iteration 3 (Clean Pass on Untouched Code)
- **Date/Time**: 2026-10-27T22:51:52+05:30
- **Commands Run**:
  `powershell -ExecutionPolicy Bypass -File .\scripts\verify.ps1`
- **Pass/Fail Counts**:
  - Phase 1 (Maven clean verify): 11 tests passed, 0 failures, 0 errors.
  - Phase 2 (Application background launch & readiness): Healthy on http://localhost:8080 after 10s.
  - Phase 3 (Smoke test suite): 9 demo steps passed, 5 error demo cases passed. Total 14/14 checks passed.
  - Teardown: Process stopped cleanly.
- **What Failed**: None. Zero failures.
- **What Changed**: None. Untouched code.

---

### Iteration 4 (Final Confirmation Clean Run)
- **Date/Time**: 2026-10-27T22:53:21+05:30
- **Commands Run**:
  1. `Get-NetTCPConnection -LocalPort 8080, 8081` (Confirmed clean ports)
  2. `.\mvnw.cmd clean` (Purged all build targets)
  3. `powershell -ExecutionPolicy Bypass -File .\scripts\verify.ps1`
- **Pass/Fail Counts**:
  - Phase 1 (Maven clean verify): 11/11 tests passed.
  - Phase 2 (Application startup): Booted & healthy after 8s.
  - Phase 3 (Smoke test suite): 14/14 steps passed (100% PASS).
  - Teardown: Process ID 19540 stopped cleanly; port 8080 released.
- **Exit Condition**: **FULLY MET**. Zero failures from a completely clean state on untouched code.
