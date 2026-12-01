# Apartment Maintenance Management Portal

Spring Boot + REST + JPA + Relationships. No UI, no extra frameworks.

## Prerequisites
- JDK 17+ (e.g. Eclipse Adoptium Temurin 17)
- Maven 3.9+ (included via Maven Wrapper `./mvnw` / `.\mvnw.cmd`)
- PowerShell 5.1+ (Windows) or Bash / curl / Python 3 (Linux/macOS)

---

## How to Run

### 1. Default In-Memory H2 Database (Zero Setup)
Starts on `http://localhost:8080` with H2 in-memory DB and seed data (3 apartments, 3 residents, 4 staff).

Using Maven Wrapper:
```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Or run the packaged JAR directly:
```bash
# Package
.\mvnw.cmd clean package -DskipTests

# Run
java -jar target\apartment-maintenance-1.0.0.jar
```

H2 console is available at:
- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:aptdb`
- **User**: `sa`
- **Password**: *(leave empty)*

---

## Automated Tests & Verification

### Run Unit and Integration Tests
To execute all `@SpringBootTest` + `MockMvc` integration tests:
```bash
# Windows
.\mvnw.cmd clean verify

# Linux / macOS
./mvnw clean verify
```

### Run End-to-End Verification Harness
The verification script builds the project, runs tests, launches the background service, polls for readiness, executes the smoke test suite, and tears down the process:
```powershell
# Windows
.\scripts\verify.ps1
```
```bash
# Linux / macOS
./scripts/verify.sh
```

### Standalone Smoke Test
```powershell
# Windows
.\scripts\smoke.ps1 -BaseUrl "http://localhost:8080"
```
```bash
# Linux / macOS
./scripts/smoke.sh "http://localhost:8080"
```

---

## Docker & Docker Compose

### Build and Run with Docker
```bash
# Build multi-stage Docker image
docker build -t apartment-portal .

# Run container on port 8080
docker run -d -p 8080:8080 --name apartment-portal-app apartment-portal

# View logs
docker logs -f apartment-portal-app

# Stop and remove container
docker stop apartment-portal-app && docker rm apartment-portal-app
```

### Docker Compose
Run the app service:
```bash
docker-compose up -d app
```

Run with MySQL service activated via the `mysql` profile:
```bash
docker-compose --profile mysql up -d
```

---

## MySQL Configuration

To use MySQL instead of H2:
1. Start MySQL (e.g. on `localhost:3306`) with database `apartment_db`.
2. Activate the `mysql` profile:
   ```bash
   .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql
   ```
3. Alternatively, edit `src/main/resources/application.properties` and uncomment the MySQL section while commenting out the H2 lines.

---

## Postman Collection

A complete Postman collection is available at `postman/ApartmentPortal.postman_collection.json`:
- Covers every REST endpoint.
- Includes the full ordered demo workflow.
- Contains the 5 viva error cases with automated status assertion scripts (`pm.response.to.have.status(...)`).

To import:
1. Open Postman.
2. Click **Import** and select `postman/ApartmentPortal.postman_collection.json`.
3. Set the `baseUrl` collection variable to `http://localhost:8080`.
4. Run individual requests or use the **Collection Runner** to execute the complete workflow.

---

## Relationships
- Apartment 1—* Resident
- Resident 1—* MaintenanceRequest
- Staff 1—* MaintenanceRequest
- MaintenanceRequest 1—* RequestUpdate (status history)
- Apartment 1—* Bill

---

## Status Flow
`OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED` (invalid jumps return 400)

---

## Endpoints
| Method | URL | Purpose |
|---|---|---|
| GET/POST | /api/apartments | list / create |
| GET/PUT/DELETE | /api/apartments/{id} | read / update / delete |
| GET/POST | /api/residents (?apartmentId=) | list / create |
| GET/PUT/DELETE | /api/residents/{id} | read / update / delete |
| GET/POST | /api/staff (?available=&skill=) | list / create |
| GET/PUT/DELETE | /api/staff/{id} | read / update / delete |
| POST | /api/requests | resident raises request |
| GET | /api/requests (?status=&category=&residentId=) | filtered list |
| GET | /api/requests/{id}, /api/requests/{id}/history | detail / status history |
| PUT | /api/requests/{id}/assign/{staffId} | admin assigns staff |
| PUT | /api/requests/{id}/status | staff updates status |
| POST | /api/requests/{id}/feedback | resident rates, request closes |
| POST | /api/bills/generate | generate monthly bills for all apartments |
| GET | /api/bills (?apartmentId=), /api/bills/overdue | list / overdue |
| POST | /api/bills/{id}/pay | record payment |
| GET | /api/reports/summary | dashboard numbers |

---

## Demo Script (curl)

```bash
# 1. Resident raises a request
curl -X POST localhost:8080/api/requests -H "Content-Type: application/json" \
  -d '{"title":"Tap leaking","description":"Kitchen tap","category":"PLUMBING","priority":"HIGH","residentId":1}'

# 2. Admin assigns plumber (staff 1)
curl -X PUT localhost:8080/api/requests/1/assign/1

# 3. Staff moves it forward
curl -X PUT localhost:8080/api/requests/1/status -H "Content-Type: application/json" \
  -d '{"status":"IN_PROGRESS","remark":"Started work"}'
curl -X PUT localhost:8080/api/requests/1/status -H "Content-Type: application/json" \
  -d '{"status":"RESOLVED","remark":"Washer replaced"}'

# 4. Resident gives feedback (closes it)
curl -X POST localhost:8080/api/requests/1/feedback -H "Content-Type: application/json" \
  -d '{"rating":5,"feedback":"Quick fix"}'

# 5. History and summary
curl localhost:8080/api/requests/1/history
curl localhost:8080/api/reports/summary

# 6. Billing
curl -X POST localhost:8080/api/bills/generate -H "Content-Type: application/json" \
  -d '{"billingMonth":"2026-10","amount":2500,"dueDate":"2026-10-31"}'
curl -X POST localhost:8080/api/bills/1/pay
```

---

## Error Demos (for viva)
- **Skip a status**: `OPEN -> RESOLVED` returns 400
- **Skill mismatch**: Assign electrician (staff 2) to plumbing request returns 400
- **Busy staff**: Assign busy staff returns 400
- **Validation**: Missing required fields return 400 with field-wise messages (`fieldErrors`)
- **Unknown ID**: Non-existent resource ID returns 404
