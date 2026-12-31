
# QA-08 — Non-Functional Requirements Measurements

## 1. Purpose

This document records the measurements, verification methods,
results, evidence and limitations for NFR-01 through NFR-05,
as defined in Section 6.3 of the revised team Kanban plan.

- Project: Equipment Loan and Maintenance Tracker
- Responsible member: Fatma Alsaghir (M4)
- Initial measurement date: 2026-12-18
- Persistent JPA re-verification date: 2026-12-19
- Integrated re-verification date: 2026-12-29
- Checkpoint: Week 3

## 2. Measurement Summary

| ID | Requirement | Target | Measured Result | Status |
|---|---|---|---|---|
| NFR-01 | Loan-creation responsiveness | P95 <= 500 ms | CI P95: 75.08, 39.14, 36.13 ms | Passed in MockMvc scope; deployed HTTP verification pending |
| NFR-02 | Concurrency integrity | Exactly 1 success, 0 duplicates | 10/10 rounds passed; 200 attempts; 0 duplicates | Passed at service and PostgreSQL levels |
| NFR-03 | Usability | >= 80% task success within 3 minutes | Evaluation procedure prepared; no participant results | Pending participant testing |
| NFR-04 | Authorization correctness | 100% denied operations rejected, no data changes | 26 denied role-operation checks; 72 related tests passed | Partially verified; full matrix and database-state verification pending |
| NFR-05 | Transaction atomicity | 0 partial states across 20 injected failures | 0 invalid partial states across 30 injected failures | Passed within controlled fault-injection scope |

## 3. NFR-04 — Authorization Correctness

Historical measurement. See Section 9 for updated integrated verification.

### 3.1 Objective

Verify that authenticated users cannot perform operations
outside their assigned roles, and that unauthorized requests
do not reach the business service.

### 3.2 Measurement Method

- Spring Security and MockMvc
- JUnit 5 parameterized authorization tests
- Mockito service interaction verification
- Maven Surefire test reports
- Automated execution through GitHub Actions

Test class:

`backend/src/test/java/com/equipmenttracker/loan/LoanAuthorizationMatrixTest.java`

### 3.3 Authorization Matrix

| Operation | Borrower | Lab Manager | Technician |
|---|---|---|---|
| Create loan | 201 | 403 | 403 |
| Request return | 200 | 403 | 403 |
| Confirm return | 403 | 200 | 403 |

All nine matrix cases passed.

### 3.4 Additional Security Tests

- Invalid password rejection.
- Missing CSRF token rejection.
- Unauthenticated CSRF token retrieval rejection.
- Authenticated CSRF token usage and resistance to forged identity headers.

### 3.5 Measurement Results

| Metric | Result |
|---|---|
| Allowed matrix cases | 3/3 passed |
| Denied matrix cases | 6/6 passed |
| Additional security tests | 4/4 passed |
| Total tests | 13 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Execution time | 2.841 seconds |

Authorization correctness for tested denied operations:

(6 / 6) x 100 = 100%

### 3.6 Evidence

- Local Maven verification: BUILD SUCCESS.
- Verified source revision: `3f70c7e`.
- Surefire report:
  `backend/target/surefire-reports/com.equipmenttracker.loan.LoanAuthorizationMatrixTest.txt`
- [QA-07 Pull Request #39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39)
- [Backend CI #88](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50313678339)

### 3.7 Limitations

The initial measurement covers three implemented loan operations
across three user roles.

Mockito verification confirms that rejected requests do not
invoke the loan service. Direct database-state verification
is not performed by this test class.

The result does not yet establish authorization correctness
for every operation in the complete system. The matrix must
be extended as additional endpoints are integrated.

### 3.8 Conclusion

The initial authorization measurement achieved 100% correctness
for the six tested denied matrix cases.

The tested scope meets the rejection-rate target. Full system
coverage and direct database-state verification remain pending.

## 4. NFR-02 — Concurrency Integrity

This section preserves the initial measurement recorded on 2026-12-18. See Section 8 for the persistent JPA re-verification.

### 4.1 Objective

Verify that simultaneous loan requests for the same available
equipment cannot produce duplicate active loans.

### 4.2 Measurement Conditions

- PostgreSQL 16 test database running in Docker.
- Spring Boot integration testing.
- JUnit 5 repeated tests.
- 20 concurrent threads per round.
- CountDownLatch used to synchronize request initiation.
- 10 independent rounds.
- Test data reset before each round.
- Real loan service and PostgreSQL persistence.

Test class:

`backend/src/test/java/com/equipmenttracker/loan/LoanConcurrencyIT.java`

Test method:

`nfr02_twentyConcurrentRequests_createExactlyOneActiveLoan()`

### 4.3 Acceptance Criteria

Each round must produce:

- Exactly one successful loan.
- Exactly 19 rejected competing requests.
- Exactly one persisted active loan.
- Zero duplicate active loans.
- Equipment status changed to LOANED in the equipment gateway.

### 4.4 Measurement Results

| Metric | Target | Result |
|---|---|---|
| Concurrent requests per round | 20 | 20 |
| Repeated rounds | 10 | 10 |
| Total loan attempts | 200 | 200 |
| Successful loans per round | 1 | 1 |
| Total successful loans | 10 | 10 |
| Total rejected requests | 190 | 190 |
| Duplicate active loans | 0 | 0 |
| Successful rounds | 10/10 | 10/10 |

All acceptance assertions passed in every repetition.

### 4.5 Regression Verification

| Metric | Result |
|---|---|
| Original integration tests | 3 passed |
| New NFR-02 repetitions | 10 passed |
| Total integration tests | 13 passed |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Test class execution time | 8.845 seconds |
| Maven execution time | 36.206 seconds |
| Build result | BUILD SUCCESS |

### 4.6 Evidence

Verification command:

`mvn -f backend/pom.xml "-Dit.test=LoanConcurrencyIT" clean verify`

Test report:

`backend/target/failsafe-reports/com.equipmenttracker.loan.LoanConcurrencyIT.txt`

Measurement date: 2026-12-18.

The PostgreSQL unique constraint `uq_active_loan_per_equipment`
also rejected competing duplicate insertions during testing.

### 4.7 Limitations

The test uses concurrent service-level calls rather than
simultaneous HTTP API requests.

Loan persistence is verified against PostgreSQL, while equipment
status is verified through the current in-memory equipment gateway.

The measurement does not establish network-level concurrency
performance or production-environment scalability.

### 4.8 Conclusion

NFR-02 achieved the required concurrency integrity target at
the service and database levels. All ten rounds produced exactly
one active loan and zero duplicates.

## 5. NFR-05 — Transaction Atomicity

Historical baseline from 2026-12-18. The blocked status below is superseded by Section 9.

### 5.1 Objective

Verify that damaged-return processing and maintenance
completion are atomic and do not leave inconsistent states
when a failure occurs between dependent operations.

### 5.2 Acceptance Criteria

- 20 controlled failure injections.
- Zero closed damaged loans without maintenance records.
- Zero completed maintenance records with inconsistent
  equipment availability.

### 5.3 Current Implementation Status

Inspection of LoanService.java on 2026-12-18 confirmed
that damaged-return processing currently returns
HTTP 501 NOT_IMPLEMENTED with the error code
DAMAGED_RETURN_NOT_IMPLEMENTED.

The implementation explicitly identifies LN-08 (D1)
as the outstanding dependency in the inspected baseline.

### 5.4 Measurement Status

Status: BLOCKED — pending integrated workflow implementation.

The 20 failure-injection experiments have not been executed.
No atomicity pass rate is claimed.

The previously completed FI-01 loan-limit fault injection is
a separate diagnostic exercise and does not establish
transaction atomicity.

### 5.5 Follow-up Actions

- Confirm integration of damaged-return processing.
- Confirm integration of maintenance completion.
- Verify transaction boundaries and persistence behavior.
- Introduce controlled failures between dependent operations.
- Assert that database state remains consistent after rollback.
- Execute and record all 20 experiments.

## 6. NFR-01 — Loan-Creation Performance

This section preserves the initial measurement recorded on 2026-12-18. See Section 8 for the updated performance measurements using persistent equipment.

### 6.1 Objective

Measure loan-creation responsiveness under concurrent
requests and compare the 95th-percentile response time
against the proposed target of 500 milliseconds.

### 6.2 Measurement Conditions

- 1,000 synthetic equipment items registered in the gateway.
- 200 existing loans persisted in PostgreSQL.
- 20 concurrent simulated authenticated borrowers.
- Three independent measurement rounds.
- 60 measured loan-creation requests in total.
- Spring Boot, MockMvc and PostgreSQL 16.
- PostgreSQL running in Docker on the local machine.
- Synthetic test data reset between runs.

Test class:

`backend/src/test/java/com/equipmenttracker/loan/LoanPerformanceIT.java`

### 6.3 Measurement Method

Response times were measured using System.nanoTime()
around the MockMvc execution of POST /api/loans.

The 95th percentile was calculated using the nearest-rank
method for each set of 20 measured requests.

Every request was verified to return HTTP 201.
Database assertions confirmed 20 newly persisted loans
per round.

### 6.4 Measurement Results

| Run | Requests | Average (ms) | P95 (ms) | Maximum (ms) | Target Met |
|---|---|---|---|---|---|
| 1 | 20 | 307.10 | 309.36 | 309.91 | Yes |
| 2 | 20 | 20.83 | 27.21 | 27.24 | Yes |
| 3 | 20 | 19.51 | 25.71 | 26.34 | Yes |

Worst observed P95: 309.36 ms.

All three measured rounds were below the 500 ms target.

### 6.5 Verification Results

- Integration test repetitions: 3 passed.
- Total successful measured requests: 60.
- Failures: 0.
- Errors: 0.
- Skipped: 0.
- Integration test class execution time: 9.000 seconds.
- Maven execution time: 35.958 seconds.
- Build status: BUILD SUCCESS.

### 6.6 Evidence

Measurement date: 2026-12-18.

Command:

`mvn -f backend/pom.xml "-Dit.test=LoanPerformanceIT" clean verify`

Detailed report:

`backend/target/failsafe-reports/TEST-com.equipmenttracker.loan.LoanPerformanceIT.xml`

### 6.7 Observations and Limitations

The first run was slower than subsequent runs, potentially
because of JVM and application warm-up effects.

All three runs were retained for transparent reporting.

MockMvc measures API-layer processing without real HTTP
network transmission. Authentication and CSRF contexts
are simulated through Spring Security test utilities.

Equipment data uses the current in-memory gateway,
while loan persistence uses real PostgreSQL.

The Spring Boot application runs locally rather than
inside the complete Docker Compose deployment.

The workload contains 20 measured requests per round,
so the results represent an initial performance baseline,
not a sustained production load test.

The threshold is evaluated from recorded measurements
rather than enforced as an automated CI performance gate.

### 6.8 Conclusion

The initial API-layer performance measurement met
the 500 ms P95 response-time target in all three rounds.

Full deployment-level HTTP performance verification
remains pending.

## 7. NFR-03 — Usability Measurement

### 7.1 Objective

Evaluate whether users can complete the main equipment
loan and maintenance workflows independently and within
the specified time limit.

### 7.2 Acceptance Criteria

- At least four participants outside the development team.
- Five tasks per participant.
- Maximum three minutes per task.
- No assistance during measured task execution.
- At least 80% successful task completion.

### 7.3 Evaluation Tasks

| ID | Task | Expected Outcome |
|---|---|---|
| T1 | Find an available equipment item | Correct available item identified |
| T2 | Borrow an equipment item | Loan successfully created |
| T3 | Confirm an equipment return | Return successfully confirmed |
| T4 | Start and complete maintenance | Maintenance workflow completed |
| T5 | View overdue loans | Overdue information correctly located |

### 7.4 Evaluation Procedure

1. Prepare the integrated application and synthetic test data.
2. Recruit at least four non-team participants.
3. Provide the necessary test accounts and task descriptions.
4. Reset the test environment between participants.
5. Record completion time and success for each task.
6. Avoid providing assistance during measured execution.
7. Collect brief feedback after the evaluation.
8. Calculate the overall task completion rate.

Use anonymous participant identifiers rather than collecting
unnecessary personal information.

A task is successful only when completed correctly,
without assistance, within 180 seconds.

### 7.5 Results Recording Template

| Participant | T1 | T2 | T3 | T4 | T5 | Successful Tasks |
|---|---|---|---|---|---|---|
| P1 | Pending | Pending | Pending | Pending | Pending | Pending |
| P2 | Pending | Pending | Pending | Pending | Pending | Pending |
| P3 | Pending | Pending | Pending | Pending | Pending | Pending |
| P4 | Pending | Pending | Pending | Pending | Pending | Pending |

Record success or failure and elapsed time for each task.

### 7.6 Measurement Formula

Task success rate (%) =
(Successful task attempts / Total task attempts) x 100

For four participants completing five tasks each,
at least 16 of 20 attempts must succeed.

### 7.7 Current Status

PENDING — participant recruitment and availability
of the complete integrated application.

The evaluation procedure has been prepared, but no
participant results have been collected.

No usability success rate or participant feedback
is claimed.

### 7.8 Follow-up Actions

- Confirm availability of the five end-to-end workflows.
- Recruit non-team participants.
- Execute the usability evaluation.
- Record timings, outcomes and feedback.
- Identify usability problems and proposed improvements.
- Compare measured success rate against the target.

## 8. Persistent JPA Re-verification — 2026-12-19

### 8.1 Integration Context

Following the integration of the persistent JPA Equipment Gateway
from MT-03.4, the QA-08 branch was updated with the latest main
branch and the affected NFR integration tests were adapted.

The original measurements in Sections 4 and 6 are retained as
historical evidence and are not presented as the current
persistent-equipment results.

### 8.2 Implementation Updates

- Replaced in-memory equipment registration with persisted
  equipment records in PostgreSQL.
- Removed hardcoded datasource settings from LoanPerformanceIT.
- Used environment-based datasource configuration consistent
  with GitHub Actions.
- Generated unique equipment and borrower identifiers.
- Restricted performance test cleanup and database assertions
  to records created by the relevant test repetition.
- Adapted concurrency assertions to the specific equipment item
  under test rather than relying on global loan counts.
- Preserved the original NFR workload and acceptance targets.

### 8.3 Test Adaptation Issues

Two test fixture issues were identified during local verification:

1. Equipment status was null when a status transition was requested
   before initial persistence. The fixture was corrected to persist
   and retrieve equipment before changing its status to LOANED.
2. Generated existing-borrower identifiers exceeded the database
   VARCHAR(64) limit. The synthetic identifiers were shortened
   while preserving uniqueness.

Both issues were corrected in the test setup. No production
implementation or database schema changes were required for
these corrections.

### 8.4 NFR-01 Updated Measurement Conditions

- 1,000 persistent synthetic equipment records.
- 200 existing loans persisted in PostgreSQL.
- 20 concurrent borrowers per repetition.
- Three repetitions per verification session.
- 60 successful loan-creation requests per session.
- Spring Boot, MockMvc and PostgreSQL 16.16 running in Docker.
- Unique synthetic fixtures and scoped cleanup.
- P95 calculated using the nearest-rank method.
- Acceptance target: P95 <= 500 ms.

### 8.5 NFR-01 Targeted Verification Results

| Run | Requests | Average (ms) | P95 (ms) | Maximum (ms) | Target Met |
|---|---|---|---|---|---|
| 1 | 20 | 300.29 | 307.08 | 307.30 | Yes |
| 2 | 20 | 33.32 | 44.38 | 44.40 | Yes |
| 3 | 20 | 30.05 | 38.78 | 38.81 | Yes |

Targeted verification completed at 19:05 local time.

- Surefire tests: 211 passed.
- Selected integration tests: 16 passed.
- Total: 227 passed.
- Failures, errors and skipped tests: 0.
- Build duration: 42.266 seconds.
- Build result: SUCCESS.

### 8.6 NFR-01 Full Regression Measurement Results

| Run | Requests | Average (ms) | P95 (ms) | Maximum (ms) | Target Met |
|---|---|---|---|---|---|
| 1 | 20 | 333.66 | 339.65 | 339.81 | Yes |
| 2 | 20 | 38.65 | 53.82 | 53.91 | Yes |
| 3 | 20 | 36.09 | 45.21 | 46.09 | Yes |

Worst observed P95 during full regression: 339.65 ms.

All six repetitions across the targeted and full regression
verification sessions remained below the 500 ms target.
All 120 measured loan-creation requests succeeded.

### 8.7 NFR-02 Concurrency Re-verification

The concurrency test was re-executed using actual persisted
equipment and the integrated JPA Equipment Gateway.

| Metric | Target | Result per verification session |
|---|---|---|
| Concurrent requests per round | 20 | 20 |
| Repetitions | 10 | 10 |
| Total loan attempts | 200 | 200 |
| Successful loans | 10 | 10 |
| Rejected competing requests | 190 | 190 |
| Duplicate active loans | 0 | 0 |
| Successful rounds | 10/10 | 10/10 |

All 13 tests in LoanConcurrencyIT passed during both successful
verification sessions, including the 10 NFR-02 repetitions.

The result verifies concurrency integrity with persistent
equipment and PostgreSQL loan storage at the service level.

### 8.8 Full Regression Verification

Verification command:

`mvn -f backend/pom.xml clean verify`

| Metric | Result |
|---|---|
| Surefire tests | 211 passed |
| Failsafe integration tests | 45 passed |
| Total tests | 256 passed |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build duration | 41.385 seconds |
| Build result | SUCCESS |
| Completion time | 2026-12-19 19:06:58 +03:00 |

The full regression suite was executed without test exclusions.

### 8.9 Evidence

- Targeted verification:
  `mvn -f backend/pom.xml "-Dit.test=LoanConcurrencyIT,LoanPerformanceIT" clean verify`
- Full regression:
  `mvn -f backend/pom.xml clean verify`
- Performance report:
  `backend/target/failsafe-reports/TEST-com.equipmenttracker.loan.LoanPerformanceIT.xml`
- Concurrency report:
  `backend/target/failsafe-reports/TEST-com.equipmenttracker.loan.LoanConcurrencyIT.xml`
- Local terminal measurement and build outputs.
- Integration database: isolated local PostgreSQL test database.
- [QA-08 Pull Request #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44)
- Follow-up GitHub Actions verification: pending.

### 8.10 Remaining Limitations and Follow-up

NFR-01 meets the numerical response-time target in the local
MockMvc environment with persistent equipment. Real network
transmission, actual credential authentication and complete
Docker Compose deployment performance remain unverified.

The performance threshold is evaluated from recorded results
rather than enforced as an automated CI performance gate.

NFR-02 meets the concurrency integrity target at the service
and database levels. Simultaneous deployed HTTP requests
have not been measured.

The 13 existing loan authorization tests also passed in the
full regression suite. This does not expand NFR-04 coverage
to every application operation or establish direct
database-state verification for denied requests.

NFR-03 usability evaluation remains pending.

NFR-05 remains unverified. Existing maintenance transaction
tests do not replace the required 20 controlled failure
injections for the specified dependent operations.

## 9. Integrated System Re-verification - 2026-12-29

### 9.1 Verification Context

- Branch: `main`
- Verified commit: `256994f`
- Backend CI run: #163
- Environment: GitHub Actions, Java 17 and PostgreSQL 16 service container.
- Verification command: `mvn --batch-mode clean verify`
- Integrated dependencies include damaged-return processing, persistent equipment,
  maintenance lifecycle and overdue tracking.

Previous measurements remain available as historical evidence.
The results in this section supersede earlier measurement statuses
for the tested integrated baseline.

### 9.2 NFR-01 - Performance Re-verification

The workload retained 1,000 equipment records, 200 existing
loans, 20 concurrent simulated borrowers and three repetitions.

| Run | Requests | Average (ms) | P95 (ms) | Maximum (ms) | Target met |
|---|---:|---:|---:|---:|---|
| 1 | 20 | 64.04 | 75.08 | 77.31 | Yes |
| 2 | 20 | 27.23 | 39.14 | 42.95 | Yes |
| 3 | 20 | 23.54 | 36.13 | 39.15 | Yes |

- Total measured requests: 60.
- LoanPerformanceIT: 3 passed, 0 failures, 0 errors, 0 skipped.
- Test class execution time: 1.745 seconds.
- Worst observed P95: 75.08 ms.
- Proposed acceptance threshold: P95 <= 500 ms.

Result: PASS within the MockMvc API-layer measurement scope.

The measurement excludes real network transmission and full
deployed HTTP load testing. The numerical threshold is evaluated
from recorded measurements rather than enforced as a CI gate.

### 9.3 NFR-02 - Concurrency Integrity Re-verification

| Metric | Required | Observed |
|---|---:|---:|
| Concurrent requests per round | 20 | 20 |
| Repetitions | 10 | 10 |
| Total attempts | 200 | 200 |
| Successful requests | 10 | 10 |
| Rejected competing requests | 190 | 190 |
| Duplicate active loans | 0 | 0 |
| Successful rounds | 10 | 10 |

LoanConcurrencyIT passed all 13 tests, including the 10
NFR-02 repetitions, with zero failures, errors or skips.

The test verifies one successful request, 19 conflicting requests
and exactly one persisted active loan for the target equipment
in each repeated round.

The PostgreSQL uniqueness constraint also rejected a duplicate
active-loan insertion during the test suite.

Result: PASS at the service and PostgreSQL integration levels.
Simultaneous deployed HTTP requests remain unverified.

### 9.4 NFR-03 - Usability

The evaluation procedure and recording template remain available
in Section 7.

At least four non-team participants must independently perform
five tasks each, with a minimum 80% success rate within the
three-minute time limit per task.

No participant results have been collected.

Result: PENDING participant-based usability evaluation.

### 9.5 NFR-04 - Expanded Authorization Verification

| Module | Denied role-operation checks identified |
|---|---:|
| Loans | 8 |
| Equipment | 8 |
| Waiting requests | 2 |
| Maintenance | 6 |
| Overdue tracking | 2 |
| Total | 26 |

| Test class | Tests passed |
|---|---:|
| LoanAuthorizationMatrixTest | 16 |
| LoanAuthorizationTest | 3 |
| EquipmentControllerTest | 27 |
| WaitingRequestAuthorizationTest | 5 |
| MaintenanceApiIT | 12 |
| OverdueApiIT | 9 |
| Total | 72 |

All six test suites completed with zero failures, errors or skips.
All 26 identified denied role-operation checks passed.

The loan, equipment and waiting-request controller tests verify
that denied requests do not invoke the relevant business services.

The maintenance integration tests additionally verify selected
persisted-state invariants, including the absence of maintenance
records after denied borrower creation and preservation of
maintenance status and description after denied manager operations.

The overdue API tests verify that prohibited roles receive HTTP 403.

The 26 checks represent the reviewed role-operation cases,
not the entire system authorization matrix. Additional security
tests cover authentication, CSRF and forged identity headers.

Result: PARTIALLY VERIFIED.

Complete authorization-matrix reconciliation and comprehensive
database-state verification after denied operations remain pending.
Mocked service-interaction checks are not equivalent to direct
database-state verification.

### 9.6 NFR-05 - Transaction Atomicity

Controlled failure injection was verified for both D1 / SR-09
and D2 / SR-11 using real persisted records and Mockito spies
to trigger exceptions at selected dependent operations.

| Workflow | Injected failure | Repetitions passed | Invalid partial states |
|---|---|---:|---:|
| D1 / SR-09 | Equipment update to MAINTENANCE fails | 10 | 0 |
| D1 / SR-09 | Maintenance record persistence fails | 10 | 0 |
| D2 / SR-11 | Equipment update to AVAILABLE fails | 10 | 0 |
| Total | | 30 | 0 |

Tests:

- `DamagedReturnRollbackIT`: 20 passed.
- `MaintenanceRollbackIT`: 10 passed.

D1 rollback assertions confirm:

- Loan remains ACTIVE.
- Return date and return condition remain unset.
- No maintenance record remains for the affected equipment.
- Equipment remains LOANED.

D2 rollback assertions confirm:

- Maintenance remains IN_PROGRESS.
- Completion date remains unset.
- Start date remains recorded.
- Equipment remains MAINTENANCE.

Observed invalid partial states: 0 of 30 controlled experiments.

Result: PASS within the tested fault-injection scope.
The 30 experiments exceed the proposed minimum of 20.
These results do not establish recovery from every possible
failure mode or infrastructure interruption.

### 9.7 Cross-Module Lifecycle Verification

DamagedReturnMaintenanceIT passed its integrated service-layer
scenario with zero failures.

The verified sequence includes:

1. Create the original loan.
2. Confirm a damaged return.
3. Create the linked maintenance record automatically.
4. Reject a competing loan while equipment is under maintenance.
5. Start, update and complete maintenance.
6. Restore equipment availability.
7. Permit a second borrower to create a new loan.

The test provides service-layer evidence for the SC-01 / AT-01
workflow. Separate deployed UI acceptance verification is not claimed.

### 9.8 Full Regression and CI Deployment

| Metric | Result |
|---|---:|
| Surefire tests passed | 363 |
| Failsafe integration tests passed | 121 |
| Total tests passed | 484 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven build duration | 42.643 seconds |

Build result: SUCCESS.

The CI deployment also successfully built the Docker image,
started the PostgreSQL and backend containers, confirmed
application health and the existence of all five required
database tables, passed the deployment smoke tests and cleaned
up the isolated test environment.

These smoke tests establish deployment readiness within the
observed CI configuration, not complete functional acceptance.

### 9.9 Evidence

- [Backend CI #163](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52545452222)
- [Build and Test Backend job](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52545452222/job/162573859307)
- CI test and coverage artifact: `backend-test-and-coverage-reports`
- Verified revision: `256994f`
- Integrated maintenance implementation: PR #57.
- Original persistent JPA re-verification: PR #44.

### 9.10 Remaining Verification

- NFR-01: deployed HTTP performance measurements.
- NFR-02: simultaneous deployed HTTP concurrency measurements.
- NFR-03: independent participant usability evaluation.
- NFR-04: complete authorization matrix and comprehensive
  database-state verification for denied operations.
- Final integrated release verification against the selected
  release revision.
- Formal review and confirmation of proposed SRS thresholds.

No unexecuted tests or unmeasured results are presented as passed.
