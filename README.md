# Equipment Loan and Maintenance Tracker

Software Engineering Semester Project · Fall 2026 · Topic 2

A Java/Spring Boot REST backend for managing the lifecycle of university laboratory equipment: inventory, borrowing, returns, maintenance and overdue loans. The project uses Kanban, a PostgreSQL database, and an automated build, test and deployment pipeline.

**Delivery scope:** API-first academic MVP. A standalone end-user graphical interface and production deployment are not part of the verified delivery.

[Requirements](docs/requirements/SRS_Requirements_Register.md) · [Quick start and recovery](docs/quality/setup-and-recovery.md) · [Traceability and evidence](docs/quality/traceability-matrix.md) · [Jira board](https://zeynepnur.atlassian.net/jira/software/projects/KAN/boards/2)

## Features

| Module | Implemented backend capabilities |
| --- | --- |
| Equipment and inventory | Create, search, view, update, retire and conditionally delete equipment; validate fields and enforce equipment status transitions. |
| Loans and returns | Create loans with borrowing-limit and availability checks; request and confirm returns; renew eligible loans. Prevent duplicate active loans for the same equipment. |
| Waiting requests | Create waiting requests for equipment and prevent renewal when an applicable waiting request exists. |
| Maintenance | Create and manage maintenance records, start maintenance, update records, and confirm completion. A damaged return automatically creates a maintenance record; equipment readiness restores availability. |
| Overdue tracking | Query currently active overdue loans. Historical overdue tracking is outside the MVP scope. |
| Security | HTTP Basic authentication, BCrypt password hashing, role-based endpoint authorization, CSRF protection and structured security errors. Demo identities are synthetic in-memory accounts. |

The [business rules](docs/requirements/business-rules.md) and [acceptance criteria](docs/requirements/acceptance-criteria.md) define the detailed scope.

## Technology stack and architecture

| Layer | Technology |
| --- | --- |
| Backend | Java 17, Spring Boot 3.5.7, Spring MVC/REST, Bean Validation |
| Security | Spring Security, BCrypt, CSRF |
| Persistence | Spring Data JPA, PostgreSQL 16 |
| Database migrations | Flyway |
| Build and verification | Maven, JUnit/Spring Boot Test, Surefire, Failsafe, JaCoCo 0.8.14 |
| Test deployment | Docker, Docker Compose, Spring Boot Actuator |
| Development process | Git, GitHub pull requests, GitHub Actions, Jira Kanban, Gitleaks secret scanning |

~~~text
REST client
    |
Spring Security and REST controllers
    |
Domain and application services
    |---- Equipment
    |---- Loans and waiting requests
    |---- Maintenance and overdue tracking
    |
JPA repositories / PostgreSQL (Flyway migrations)
~~~

The backend follows a layered design with transactional domain workflows. Database constraints and concurrency controls support the integrity of equipment loans.

- [Technology stack decision](OD-03-technology-stack-decision.md)
- [Use-case diagram and mappings](docs/diagrams/use-case-diagram.md)
- [Maintenance entity design](docs/design/maintenance-entity-design.md)
- [Maintenance and overdue implementation](docs/design/maintenance-overdue-implementation.md)

## Repository structure

~~~text
.
├── .github/workflows/        # Backend CI and secret scanning
├── backend/
│   ├── pom.xml               # Maven configuration
│   └── src/
│       ├── main/java/        # Application code
│       ├── main/resources/   # Configuration and Flyway migrations
│       └── test/java/        # Automated tests
├── docs/
│   ├── requirements/        # Requirements, business rules, acceptance criteria
│   ├── design/              # Design and implementation documentation
│   ├── diagrams/            # Use-case documentation
│   ├── quality/             # Traceability, testing, verification and recovery
│   ├── change-log.md
│   └── AI_USE_LOG.md
├── scripts/                # Deployment smoke-test script
├── compose.yaml            # Local backend and database test deployment
└── README.md
~~~

## Quick start

The following commands use PowerShell and the documented Docker Compose test-deployment workflow. See [setup and recovery](docs/quality/setup-and-recovery.md) for detailed instructions and [test deployment](docs/quality/test-deployment.md) for cross-platform guidance.

### Prerequisites

- Git
- Java Development Kit (JDK) 17
- Maven
- Docker Desktop or Docker Engine with Docker Compose
- PowerShell for the verification script

Ensure Docker is running and port 8080 is available.

### 1. Clone the repository

~~~powershell
git clone https://github.com/zeynepnur7/equipment-loan-maintenance-tracker.git
cd equipment-loan-maintenance-tracker
git switch main
~~~

For a reproducible final delivery, check out the verified release tag or commit once it is recorded.

### 2. Configure the local database

From the repository root, create a local environment file only if it does not already exist:

~~~powershell
if (-not (Test-Path .env)) {
    "TRACKER_DB_PASSWORD=$([guid]::NewGuid().ToString('N'))" |
        Set-Content -Path .env -Encoding ascii
}
docker compose config --quiet
~~~

Keep the same password when reusing an existing database volume. Do not commit or share the contents of `.env`.

### 3. Build and start

~~~powershell
mvn -f backend/pom.xml clean package "-DskipTests"
$env:TRACKER_IMAGE_TAG = (git rev-parse HEAD).Trim()
docker compose build backend
docker compose up -d
docker compose ps
~~~

The Dockerfile uses the prebuilt JAR, so clean packaging must precede image creation. Packaging with skipped tests is not a replacement for full regression verification or the CI release gate. Prefer a verified CI artifact for a versioned deployment.

### 4. Check health and database schema

The local backend is available at **http://localhost:8080**.

~~~powershell
Invoke-RestMethod http://localhost:8080/actuator/health
./scripts/smoke-test.ps1
~~~

Expected health response:

~~~json
{"status":"UP"}
~~~

The smoke script checks backend health and the five required database tables. It does not exercise every authenticated business workflow.

### 5. Stop the local deployment

~~~powershell
docker compose down
~~~

This preserves the database volume. Do not add `--volumes` if you need to retain data.

## API overview

Base URL: `http://localhost:8080`. These routes are implemented in the backend controllers; authorization and business-rule checks still apply.

| Method | Endpoint | Authorized role |
| --- | --- | --- |
| GET | `/actuator/health` | Public health check |
| GET | `/api/equipment`, `/api/equipment/{equipmentId}` | Authenticated users |
| POST | `/api/equipment` | Laboratory Manager |
| PUT | `/api/equipment/{equipmentId}` | Laboratory Manager |
| POST | `/api/equipment/{equipmentId}/retire` | Laboratory Manager |
| DELETE | `/api/equipment/{equipmentId}` | Laboratory Manager |
| POST | `/api/loans` | Borrower |
| POST | `/api/loans/{loanId}/return-request` | Borrower |
| POST | `/api/loans/{loanId}/return-confirm` | Laboratory Manager |
| POST | `/api/loans/{loanId}/renew` | Borrower |
| POST | `/api/waiting-requests` | Borrower |
| GET | `/api/maintenance` | Laboratory Manager, Technician |
| POST | `/api/maintenance` | Technician |
| POST | `/api/maintenance/{id}/start` | Technician |
| PUT | `/api/maintenance/{id}` | Technician |
| POST | `/api/maintenance/{id}/complete` | Technician |
| GET | `/api/loans/overdue` | Laboratory Manager |
| GET | `/api/csrf` | Authenticated users |

### Authentication for demonstration accounts

Configure the following environment variables in the backend process before startup when authenticated demonstration access is needed:

| Demo username | Role | Password environment variable |
| --- | --- | --- |
| `BORROWER-1` | BORROWER | `TRACKER_BORROWER_PASSWORD` |
| `MANAGER-1` | LAB_MANAGER | `TRACKER_MANAGER_PASSWORD` |
| `TECHNICIAN-1` | TECHNICIAN | `TRACKER_TECHNICIAN_PASSWORD` |

If deploying through Docker, ensure the variables are passed into the backend container; merely placing them in a local file does not guarantee they reach the process. Accounts without configured passwords are not created. Use unique synthetic passwords, never real personal credentials.

Protected requests use HTTP Basic authentication. For state-changing requests, retrieve the CSRF token from `GET /api/csrf`, retain its associated session cookie and send the token in the indicated header along with authentication. See [authentication and authorization](docs/quality/authentication-and-authorization.md) for the security design and evidence.

## Run the automated tests

Integration tests require a disposable PostgreSQL database. The documented verification environment uses port 5432 and synthetic credentials; do not point the tests at a real or production database.

From the repository root, with port 5432 free:

~~~powershell
docker run -d --rm --name equipment-tracker-verification-db -p 127.0.0.1:5432:5432 -e POSTGRES_DB=equipment_tracker_test -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres postgres:16-alpine
docker exec equipment-tracker-verification-db pg_isready -U postgres -d equipment_tracker_test
~~~

Wait until PostgreSQL reports that it is accepting connections, then run:

~~~powershell
mvn -f backend/pom.xml clean verify
~~~

The Maven verification generates Surefire, Failsafe and JaCoCo reports under `backend/target/`. Stop only the disposable test container when finished:

~~~powershell
docker stop equipment-tracker-verification-db
~~~

See [test deployment and verification](docs/quality/test-deployment.md) for the full procedure.

## Quality assurance and measured results

The detailed integrated regression baseline is [Backend CI run 163](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52545452222), revision `256994f` (29 December 2026). The figures below are historical measured evidence, not new measurements of the final tagged release.

| Measurement | Verified result |
| --- | --- |
| Automated regression | 484 passing tests: 363 Surefire + 121 Failsafe; 0 failures, errors or skips |
| Core business-logic line coverage | 95.52% (597/625 lines, expanded 12-class scope; threshold 80%) |
| Overall line / branch coverage | 95.65% / 91.07% (JaCoCo report) |
| NFR-01 performance | Three measured P95 response times: 75.08 ms, 39.14 ms and 36.13 ms (MockMvc API-layer scope; proposed 500 ms threshold) |
| NFR-02 concurrency | 10 rounds, 200 loan attempts, 10 successful loans, 190 rejected competing requests, no duplicate active loans |
| NFR-05 transaction atomicity | 30/30 controlled rollback experiments passed across D1 and D2; no invalid partial state observed in those experiments |

The [NFR measurements](docs/quality/nfr-measurements.md) document conditions, results and limitations. The [requirements traceability matrix](docs/quality/traceability-matrix.md) maps 27 user requirements, 77 detailed module system requirements and 67 acceptance criteria to available implementation and verification evidence. The Week 4 evidence index includes 42 entries following [PR 69](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/69). These counts describe mappings, not blanket acceptance of all requirements.

### Continuous integration and security checks

- [Backend CI](.github/workflows/ci.yml) runs Maven verification, creates test and coverage artifacts, packages a Docker image, deploys a temporary test environment and runs smoke checks. Packaging and deployment depend on successful tests.
- [Secret Scan](.github/workflows/secret-scan.yml) automatically scans the repository with Gitleaks.
- The active main-branch ruleset requires at least one independent approving review and the required backend check; enforcement is documented in the quality policies.
- Post-merge verification of the new workflows on main includes [Secret Scan run 10](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52958393765) and [Secret Scan run 13](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52959200704), both successful.
- [GitHub Actions history](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions?query=branch%3Amain) provides run details and downloadable artifacts while retained.

## Project documentation

| Artifact | Link |
| --- | --- |
| Requirements register | [SRS](docs/requirements/SRS_Requirements_Register.md) |
| Detailed requirements | [User](docs/requirements/user-requirements.md), [system](docs/requirements/system-requirements.md), [non-functional](docs/requirements/NFRs.md) |
| Domain rules and acceptance | [Business rules](docs/requirements/business-rules.md), [acceptance criteria](docs/requirements/acceptance-criteria.md) |
| Design | [Use cases](docs/diagrams/use-case-diagram.md), [maintenance design](docs/design/maintenance-entity-design.md), [technology decision](OD-03-technology-stack-decision.md) |
| Requirements verification | [Traceability matrix and evidence index](docs/quality/traceability-matrix.md) |
| TDD and defect learning | [Equipment TDD](docs/quality/tdd-evidence-equipment.md), [Maintenance and overdue TDD](docs/quality/tdd-evidence-maintenance-overdue.md), [controlled fault injection](docs/quality/fault-injection-fi-01.md) |
| Verification | [NFR measurements](docs/quality/nfr-measurements.md), [quality policies](docs/quality/development-and-quality-policies.md) |
| Deployment and recovery | [Test deployment](docs/quality/test-deployment.md), [setup, backup and rollback](docs/quality/setup-and-recovery.md) |
| Project process | [Jira board](https://zeynepnur.atlassian.net/jira/software/projects/KAN/boards/2), [pull requests](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pulls?q=is%3Apr), [change log](docs/change-log.md), [AI-use log](docs/AI_USE_LOG.md) |

## Team and responsibilities

| Member | Primary responsibility |
| --- | --- |
| [Zeynep](https://github.com/zeynepnur7) | Equipment and Inventory Lead |
| [Ali Badalov](https://github.com/alibedelov) | Loan and Return Lead |
| [Ayşe Selin Kargı](https://github.com/SelinKrg06) | Maintenance and Overdue Lead |
| [Fatma Alsaghir](https://github.com/FatmaAlsaghir) | Integration and Quality Lead |

All team members contribute to requirements, implementation, testing, documentation and independent review within the shared Kanban workflow.

## Release status and known limitations

The Week 4 traceability refresh was merged through PR 69 at `4a00a8e` on 31 December 2026. Final integrated release verification, including the verified release revision/tag and final main-branch checks, is tracked in [KAN-84](https://zeynepnur.atlassian.net/browse/KAN-84). This README does not claim the final release has already been accepted.

Outstanding verification or scope limitations include:

- Independent usability evaluation and final stakeholder acceptance/demonstration.
- Full authorization-matrix reconciliation and database-state verification of denied operations.
- Deployed HTTP performance/concurrency verification beyond the measured test scope.
- Independent setup and full business-flow smoke verification.
- Borrower loan-list/history and borrower-profile/limit-display requirements not evidenced as complete.
- Production identity management, historical overdue reporting and a standalone user interface are outside the verified backend delivery.

Consult the [traceability matrix](docs/quality/traceability-matrix.md) for the complete requirement-level status and evidence.

**Data handling:** use synthetic test data; never commit credentials, environment files, private datasets or database backups.
