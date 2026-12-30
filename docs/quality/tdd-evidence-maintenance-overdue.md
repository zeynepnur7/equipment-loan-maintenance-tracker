# TDD Evidence — Maintenance and Overdue (Member 3)

## 1. Scope

This document records representative local test-first development
cycles for the Maintenance and Overdue modules.

Red and Green stages were executed locally during development.
Separate Red commits and reproducible Red tags were not retained.
The implementation commits preserve the resulting tests and code.

## 2. Cycle 1 — Overdue Repository Query

| Item | Evidence |
|---|---|
| Work item | MT-05.1 / KAN-62 |
| Requirements | SR-OD-01 through SR-OD-05 |
| Test class | OverdueRepositoryIT |
| Red | Compilation failed because the required repository query was not implemented |
| Green | Implemented findByDueDateBeforeAndStatusIn |
| Verification | 26 targeted tests passed |
| Implementation commit | f7ea156 |
| Pull request | #37 |

The tests cover overdue ACTIVE and RETURN_REQUESTED loans,
due-date boundaries, and exclusion of RETURNED loans.

## 3. Cycle 2 — Overdue Tracking Service

| Item | Evidence |
|---|---|
| Work item | MT-05.2 / KAN-63 |
| Requirements | SR-OD-05, SR-OD-06, SR-OD-09, SR-OD-10, SR-OD-11 |
| Test class | OverdueServiceTest |
| Red | Compilation failed because OverdueService was not implemented |
| Green | Implemented read-only overdue tracking with role validation and Clock |
| Verification | 34 targeted tests passed |
| Implementation commit | f8f8b3e |
| Pull request | #37 |

The tests verify manager access, unauthorized role rejection,
empty results, date-based selection and unchanged loan state.

## 4. Cycle 3 — Maintenance Lifecycle

| Item | Evidence |
|---|---|
| Work item | MT-04 / KAN-74 |
| Requirements | SR-MT-09 through SR-MT-13 |
| Test class | MaintenanceLifecycleTest |
| Red | Compilation failed because lifecycle methods were missing |
| Green | Implemented start, updateDetails and complete |
| Verification | 27 targeted tests passed |
| Implementation commit | e5d1528 |
| Pull request | #57 |

The tests verify valid lifecycle transitions, invalid transitions,
required input validation and completion timestamps.

## 5. Additional Verification

The following evidence represents subsequent implementation
and regression verification rather than separate documented
Red-Green cycles.

| Test Evidence | Verified Behavior |
|---|---|
| MaintenanceServiceIT | Manual creation, rollback and concurrent requests |
| MaintenanceLifecycleIT | Lifecycle persistence and concurrent transitions |
| MaintenanceApiIT | Authorization and request validation |
| MaintenanceRollbackIT | 10/10 controlled D2 rollback experiments |
| DamagedReturnMaintenanceIT | Integrated D1-D2 service workflow |
| OverdueApiIT | Authorization, date boundaries and return confirmation |
| OverdueDetailsTest | Overdue response details and ordering |

## 6. Final Regression

Verification date: 2026-12-29.

| Metric | Result |
|---|---:|
| Surefire | 363 passed |
| Failsafe | 121 passed |
| Total integrated tests | 484 passed |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maintenance and Overdue line coverage | 95.02% |
| Maintenance and Overdue branch coverage | 85.90% |
| MaintenanceService line coverage | 87.10% |

Review follow-up commit: ef056c2.

PR #57 merge revision: 256994f.

CI evidence:
https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52545452222

## 7. Evidence Limitations

- The documented Red stages were compilation failures caused
  by missing implementation, not executed assertion failures.
- Historical Red output is summarized rather than reproduced.
- No separate Red tags are claimed.
- Targeted Green totals include existing regression tests.
- The final 484-test result represents the entire backend.
- Full UI acceptance testing is outside this evidence scope.
