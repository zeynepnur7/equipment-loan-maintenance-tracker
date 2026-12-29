# Maintenance and Overdue Implementation

## 1. Implemented Tasks

| Task | Implementation |
|---|---|
| MT-04 | Maintenance lifecycle and status updates |
| MT-05 | Overdue tracking service and REST API |
| MT-06 | Unit, integration, authorization and concurrency tests |
| MT-07 | Maintenance readiness confirmation (D2) |
| MT-08 | Role-based maintenance permissions |

## 2. Maintenance Lifecycle

- OPEN -> IN_PROGRESS: Technician starts maintenance.
- IN_PROGRESS -> COMPLETED: Technician confirms readiness.
- OPEN / IN_PROGRESS -> CLOSED_RETIRED: Laboratory Manager retires equipment.
- Invalid transitions are rejected.
- Maintenance completion and equipment availability updates are atomic.
- Pessimistic equipment locking protects concurrent operations.

## 3. REST API

| Method | Endpoint | Authorized Role |
|---|---|---|
| GET | /api/maintenance | Technician, Laboratory Manager |
| POST | /api/maintenance | Technician |
| POST | /api/maintenance/{id}/start | Technician |
| PUT | /api/maintenance/{id} | Technician |
| POST | /api/maintenance/{id}/complete | Technician |
| GET | /api/loans/overdue | Laboratory Manager |

Maintenance records can be filtered using the equipmentId query parameter.

Unauthorized authenticated requests return HTTP 403.
Unauthenticated requests return HTTP 401.

## 4. Overdue Tracking

Overdue loans are derived dynamically from the current date.

- ACTIVE and RETURN_REQUESTED loans are included when their due date is before today.
- Loans due today or later are excluded.
- RETURNED loans are excluded.
- Overdue tracking does not modify loan or equipment status.
- Results include loan ID, equipment ID, equipment name,
  borrower ID, loan date, due date, loan status and days overdue.

## 5. Verification Results

Verification date: 2026-12-29

| Metric | Result |
|---|---:|
| Surefire tests | 363 passed |
| Failsafe tests | 121 passed |
| Total tests | 484 passed |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

Final JaCoCo coverage after review follow-ups:

| Scope | Line Coverage | Branch Coverage |
|---|---:|---:|
| Maintenance and Overdue | 95.02% | 85.90% |
| Entire Backend | 95.65% | 91.07% |

The 80% line coverage target was satisfied.

## 6. Test Evidence

- MaintenanceLifecycleTest
- MaintenanceLifecycleServiceTest
- MaintenanceLifecycleIT
- MaintenanceApiIT
- MaintenanceRollbackIT
- DamagedReturnMaintenanceIT
- MaintenanceRecordTest
- MaintenanceRepositoryIT
- MaintenanceServiceTest
- MaintenanceServiceIT
- OverdueRepositoryIT
- OverdueServiceTest
- OverdueDetailsTest
- OverdueApiIT

Verified scenarios include lifecycle transitions, authorization,
overdue date boundaries, return confirmation, transaction rollback,
concurrent maintenance requests, concurrent loan and maintenance
requests, concurrent completion, and completion versus retirement.

## 7. Review Follow-ups

- Resolved the merge conflict while preserving all AI-use log entries.
- Moved lifecycle DTO mapping inside transactional service methods.
- Verified damaged-return DTO mapping with open-in-view disabled.
- Verified D2 rollback through 10 direct gateway failure injections.
- Verified the SC-01 / AT-01 workflow at service integration level:
  damaged return, maintenance, borrowing rejection, readiness confirmation,
  and successful subsequent borrowing.
- Reused the shared Clock bean and added deterministic timestamp assertions.
- Added API validation limits: equipment ID (64 characters),
  description (1000 characters), and optional notes (1000 characters).
- Completed full Maven clean verify with 484 passing tests.

## 8. Limitations and Pending Verification

- Borrower information is limited to borrower ID because a persistent
  user profile entity is not currently available.
- LN-08 integration and direct D2 rollback verification are complete.
- Full UI-level acceptance verification remains outside this test scope.
- Final CI verification and merge of PR #57 remain pending.
