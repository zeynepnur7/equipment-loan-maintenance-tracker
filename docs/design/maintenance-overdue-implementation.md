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
- PR #57 was merged into main at revision `256994f`.
- PR #64 completed the UC-13 and UC-15 requirement mappings
  and was merged at revision `08ee6cf`.
- Backend CI #163 verified the integrated revision `256994f`.

## 9. Final Delivery Status

All Member 3 implementation tasks (MT-01 through MT-08)
and their Jira subtasks have been completed.

| Delivery Evidence | Result |
|---|---|
| Assigned Jira issues | 25/25 Done |
| Maintenance and Overdue PR #57 | Merged |
| Use case mapping PR #64 | Merged |
| Integrated regression | 484/484 passed |
| D2 controlled rollback experiments | 10/10 passed |
| MaintenanceService line coverage | 87.10% |
| DEV-03 line coverage target | Satisfied for MaintenanceService |

The integrated regression result represents the entire backend,
not exclusively Member 3 contributions.

The D2 rollback experiments were implemented by Member 3.
The D1 rollback experiments were implemented by Member 2.

CI evidence:
https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52545452222

TDD evidence:
[Maintenance and Overdue TDD Evidence](../quality/tdd-evidence-maintenance-overdue.md)
