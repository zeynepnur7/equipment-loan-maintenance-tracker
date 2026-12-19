
# QA-08 — Non-Functional Requirements Measurements

## 1. Purpose

This document records the measurements, verification methods,
results, evidence and limitations for NFR-01 through NFR-05,
as defined in Section 6.3 of the revised team Kanban plan.

- Project: Equipment Loan and Maintenance Tracker
- Responsible member: Fatma Alsaghir (M4)
- Initial measurement date: 2026-12-18
- Persistent JPA re-verification date: 2026-12-19
- Checkpoint: Week 2

## 2. Measurement Summary

| ID | Requirement | Target | Measured Result | Status |
|---|---|---|---|---|
| NFR-01 | Loan-creation responsiveness | P95 <= 500 ms | Latest P95: 339.65, 53.82, 45.21 ms | Persistent JPA API-layer measurement passed; deployed HTTP verification pending |
| NFR-02 | Concurrency integrity | Exactly 1 success, 0 duplicates | 10/10 rounds passed; 200 attempts; 0 duplicates | Reverified with persistent JPA equipment |
| NFR-03 | Usability | >= 80% task success within 3 minutes | Evaluation procedure prepared | Pending participants and integrated workflows |
| NFR-04 | Authorization correctness | 100% denied operations rejected, no data changes | 6/6 denied cases rejected | Initial verification passed |
| NFR-05 | Transaction atomicity | 0 partial states across 20 injected failures | Pending workflow integration | Blocked |

## 3. NFR-04 — Authorization Correctness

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
