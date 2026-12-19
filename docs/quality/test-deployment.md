# Test Deployment and Verification

## 1. Purpose

Provide a reproducible test deployment of the Equipment Loan
and Maintenance Tracker backend using Docker Compose.

## 2. Deployment Environment

- Java 17
- Spring Boot
- PostgreSQL 16
- Docker and Docker Compose
- Maven
- GitHub Actions

The backend is exposed locally on port 8080. PostgreSQL runs
within the Docker Compose network and uses a persistent volume
for local test data.

## 3. Local Deployment

Run the following commands from the repository root.

### Configure the environment

Create a local `.env` file with a generated test database password:

```powershell
if (-not (Test-Path .env)) {
    "TRACKER_DB_PASSWORD=$([guid]::NewGuid().ToString('N'))" |
        Set-Content -Encoding ascii .env
}
```

The `.env` file is excluded from Git. Preserve the same password
when reusing an existing PostgreSQL volume.

### Build and verify the backend

Start a separate disposable database for integration testing:

```powershell
docker run -d --rm --name equipment-tracker-verification-db -p 127.0.0.1:5432:5432 -e POSTGRES_DB=equipment_tracker_test -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres postgres:16-alpine

docker exec equipment-tracker-verification-db pg_isready -U postgres -d equipment_tracker_test

mvn -f backend/pom.xml clean verify
```

Wait until the verification database is ready before running
Maven. Stop the disposable database after testing:

```powershell
docker stop equipment-tracker-verification-db
```

### Start the deployment

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

### Verify the deployment

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```

Expected result:

```text
PASS: Backend health status is UP
PASS: All five required database tables exist
SMOKE TESTS PASSED
```

### Stop the deployment

```powershell
docker compose down
```

Local database data is preserved in the named volume.

### Linux and macOS Deployment

Run the following commands from the repository root using Bash
or a compatible shell. Java 17, Maven, Docker Compose,
OpenSSL and curl are required.

Create the local environment file only if it does not exist:

```bash
if [ ! -f .env ]; then
  (umask 077; printf 'TRACKER_DB_PASSWORD=%s\n' "$(openssl rand -hex 16)" > .env)
fi

docker compose config --quiet
```

Build and start the test deployment:

```bash
mvn -f backend/pom.xml -DskipTests package
docker compose up -d --build
docker compose ps
```

Check the backend health endpoint after startup:

```bash
curl --fail --silent --show-error http://127.0.0.1:8080/actuator/health
```

The expected response is `{"status":"UP"}`.

If PowerShell 7 is installed, run the existing automated smoke
test:

```bash
pwsh -NoProfile -File scripts/smoke-test.ps1
```

The smoke test verifies backend health and the presence of the
five required database tables.

Stop the deployment while preserving database data:

```bash
docker compose down
```

These commands are documented for cross-platform use.
Independent execution on Linux and macOS remains pending.


## 4. Automated CI Deployment

The Backend CI workflow performs:

1. Repository checkout and Java setup.
2. Maven build, unit tests and integration tests.
3. Upload of test and JaCoCo coverage reports.
4. Generation of temporary deployment credentials.
5. Packaging of the JAR and Docker image using the commit SHA.
6. Upload of deployment artifacts.
7. Docker Compose test deployment.
8. Automated smoke testing.
9. Cleanup of the temporary test environment.

Packaging and deployment proceed only after successful tests.

## 5. Verification Evidence

Verification date: 2026-12-18

| Verification | Result |
|---|---|
| Local Maven verification | BUILD SUCCESS |
| Local integration tests | 25 passed |
| Docker image build | Passed |
| PostgreSQL connection | Passed |
| Database schema verification | Passed |
| Health endpoint | HTTP 200, status UP |
| Local deployment smoke tests | Passed |
| Automated CI packaging | Passed |
| Automated CI deployment | Passed |
| CI smoke tests | Passed |
| CI environment cleanup | Passed |

CI evidence:
[Backend CI #78](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50291014422)

Verified commit: `071c1a6`

## 6. Security and Data Handling

- Local credentials are not committed to Git.
- CI generates temporary database credentials and masks them.
- Only synthetic test data should be used.
- The local backend is bound to the loopback interface.
- Detailed actuator health information is not exposed.
- CI test containers and their temporary volumes are removed
  after verification.

## 7. Limitations and Remaining Work

The current smoke tests verify application health and database
schema availability.

Full business-flow smoke testing, including equipment creation,
borrowing and loan listing, remains pending API integration.

QA-07 authentication and authorization have been integrated
into the deployment branch. The GET /actuator/health endpoint
is accessible without authentication for deployment monitoring.
Protected business endpoints remain subject to explicit
authorization rules and CSRF protection.

The initial authentication integration passed Backend CI #88.
Regression and deployment verification against the latest main
branch are required following JPA Equipment Gateway and LN-09
integration.

The smoke-test script now checks five required database tables,
including waiting_requests. Earlier CI runs verified the four
tables available at that time.

Authenticated end-to-end business-flow smoke testing remains
pending. Demo account passwords must be configured securely
and passed to the application environment when required.

Versioned deployment artifacts are available for rollback
preparation. Database backup and rollback procedures still
require implementation and verification.

The CI deployment is temporary and is not a permanent public
hosting environment.