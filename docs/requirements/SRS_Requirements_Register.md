# SRS Requirements Register
**Project:** Equipment Loan and Maintenance Tracker  
**Document:** SRS Requirements Register  
**Version:** 0.1  
**Status:** Draft – Not yet validated  
**Owner:** Fatma Alsaghir – Integration and Quality Lead  
**Baseline:** Project Plan v2.0 DRAFT

## 1. Purpose

This register documents the system, non-functional and organizational development requirements assigned to Member 4. It records each requirement's source, rationale, priority, dependencies, status, version and verification method.

Requirements remain in Draft status until reviewed and validated by the team and relevant stakeholder.

## 2. System requirements

### SR-17 — Authorization matrix enforcement

| Field | Description |
|---|---|
| Requirement ID | SR-17 |
| Statement | The system shall enforce the authorization matrix defined in §4 on every operation and return a clear error code and message when an operation is rejected. |
| Classification | System / Functional (S/F) |
| Source | BR-07; Project Plan §4 |
| Rationale | To ensure that Borrowers, Managers and Technicians can perform only the operations permitted by their roles. |
| Priority | To be confirmed; not specified in the baseline table. |
| Dependencies | Authentication and user-role identification; implementation of the relevant module operations; authorization matrix. |
| Status | Draft – Not yet validated |
| Version | 0.1 |
| Verification method | Automated authorization matrix test suite (QA-07); verify HTTP 403 and no data changes for denied operations. |

**Assumptions**
- Each authenticated user has an identifiable role: Borrower, Manager or Technician.
- Authorization is checked for every protected operation, not only through the user interface.

**Exceptions**
- An operation explicitly permitted to a role is not rejected by authorization checks.
- A denied operation must not modify existing data.

**Boundary conditions**
- Test every denied role-operation combination in §4.
- Test both permitted and denied operations for all three roles.
- Include operations involving equipment, loans, returns and maintenance.

**Expected error outcome**
- HTTP 403 for an authenticated user attempting an operation denied by the matrix.
- A clear error code and message.
- No data changes after rejection.

### SR-18 — Authentication of seeded users and consistent error responses

| Field | Description |
|---|---|
| Requirement ID | SR-18 |
| Statement | The system shall authenticate seeded users, store only password hashes, and return consistent error responses for validation, authorization and conflict errors. |
| Classification | System / Non-functional (S/NF), as classified in the plan. |
| Source | Professor's Guide |
| Rationale | To provide secure user authentication, avoid storing plain-text passwords and make application errors consistent and understandable. |
| Priority | To be confirmed; not specified in the baseline table. |
| Dependencies | User model, seeded user accounts, password-hashing mechanism, authentication mechanism and common error-handling approach. |
| Status | Draft – Not yet validated |
| Version | 0.1 |
| Verification method | Integration tests for seeded-user authentication, password-storage checks and consistent validation, authorization and conflict error responses. |

**Assumptions**
- The application provides seeded accounts for the project roles.
- Passwords are stored as hashes rather than plain-text values.

**Exceptions**
- Authentication must not succeed for invalid credentials.
- Passwords must not be stored or exposed in plain text.

**Boundary conditions**
- Valid seeded-user credentials.
- Incorrect password.
- Unknown user.
- Validation error.
- Authorization error.
- Conflict error.

**Expected error outcome**
- Authentication failure must be handled without granting access.
- Validation, authorization and conflict errors must follow a consistent response structure.
- Exact error codes and response fields must be agreed during implementation; they are not specified in the baseline requirement.

## 3. Non-functional requirements

### NFR-01 — Loan-creation responsiveness

| Field | Description |
|---|---|
| Requirement ID | NFR-01 |
| Statement | Loan creation shall achieve a 95th-percentile API response time of no more than 500 ms under the specified test conditions. |
| Classification | System / Non-functional (S/NF) |
| Source | Project Plan §6.3 |
| Rationale | To ensure that loan creation remains responsive under the defined workload. |
| Priority | To be confirmed. |
| Dependencies | Loan-creation API, database, test environment and load-testing script. |
| Status | Draft – Proposed threshold; not yet validated. |
| Version | 0.1 |
| Verification method | Performance/load test; record the 95th-percentile API response time. |

**Measure and threshold**
- Measure: 95th-percentile API response time.
- Threshold: ≤ 500 ms.

**Test conditions**
- 1,000 equipment records.
- 200 loans.
- 20 concurrent users.
- CI/Docker test environment.
- Load script executed three times.

**Assumptions and boundaries**
- Use the specified test data and environment.
- Record all three runs.
- Report the measured result and any limitations.

**Expected outcome**
- The 95th-percentile response time must not exceed 500 ms.

### NFR-02 — Concurrency integrity

| Field | Description |
|---|---|
| Requirement ID | NFR-02 |
| Statement | When simultaneous loan requests are made for one equipment item, the system shall allow exactly one successful loan and create zero duplicate active loans. |
| Classification | System / Non-functional (S/NF) |
| Source | Project Plan §6.3; BR-04; SR-05 |
| Rationale | To preserve data integrity when multiple users attempt to borrow the same equipment simultaneously. |
| Priority | To be confirmed. |
| Dependencies | Loan-creation operation, database-level concurrency protection and integration-test environment. |
| Status | Draft – Proposed threshold; not yet validated. |
| Version | 0.1 |
| Verification method | Concurrent integration test; inspect the resulting active-loan records. |

**Measure and threshold**
- Measure: Number of active loans for one equipment item after simultaneous requests.
- Threshold: Exactly one successful request and zero duplicate active loans.

**Test conditions**
- 20 simultaneous loan requests for one Available equipment item.
- Repeat the test 10 times.

**Assumptions and boundaries**
- The equipment item starts in Available status.
- All requests target the same equipment item.
- The test checks both successful responses and database records.

**Expected outcome**
- Exactly one request succeeds.
- All competing requests are rejected appropriately.
- No duplicate active loans are created.

### NFR-03 — Usability

| Field | Description |
|---|---|
| Requirement ID | NFR-03 |
| Statement | At least 80% of usability tasks shall be completed without help within three minutes. |
| Classification | System / Non-functional (S/NF) |
| Source | Project Plan §6.3 |
| Rationale | To evaluate whether users can complete the main system workflows independently and within a reasonable time. |
| Priority | To be confirmed. |
| Dependencies | Working application interface, five defined usability tasks and non-team participants. |
| Status | Draft – Proposed threshold; participants still to be identified. |
| Version | 0.1 |
| Verification method | Usability test with recorded task-completion rates and completion times. |

**Measure and threshold**
- Measure: Percentage of tasks completed without help.
- Threshold: ≥ 80% of tasks completed within three minutes.

**Test conditions**
- At least four participants who are not members of the project team.
- Five tasks:
  1. Find an equipment item.
  2. Borrow equipment.
  3. Confirm a return.
  4. Start and complete maintenance.
  5. View overdue loans.
- Participant identities/availability: TBD.

**Assumptions and boundaries**
- Participants should not receive help while completing the tasks.
- Record task completion and time.
- Do not count assistance as independent task completion.

**Expected outcome**
- At least 80% of the tasks meet the stated completion condition.

### NFR-04 — Authorization correctness

| Field | Description |
|---|---|
| Requirement ID | NFR-04 |
| Statement | 100% of operations denied by the authorization matrix shall return HTTP 403 and make no data changes. |
| Classification | System / Non-functional (S/NF) |
| Source | Project Plan §6.3; §4 authorization matrix; SR-17 |
| Rationale | To ensure that unauthorized actions are consistently blocked and cannot change system data. |
| Priority | To be confirmed. |
| Dependencies | Authentication, role identification, authorization implementation and QA-07 test suite. |
| Status | Draft – Proposed threshold; not yet validated. |
| Version | 0.1 |
| Verification method | Automated authorization matrix tests executed on every CI build. |

**Measure and threshold**
- Measure: Percentage of matrix-denied operations correctly rejected.
- Threshold: 100% return HTTP 403 and make no data changes.

**Test conditions**
- Automated authorization matrix test suite.
- Run on every CI build.

**Assumptions and boundaries**
- Use the complete authorization matrix in §4.
- Check all denied operations for Borrower, Manager and Technician.
- Verify the database state before and after rejected operations.

**Expected outcome**
- Every denied operation returns HTTP 403.
- No data is changed by a denied operation.

### NFR-05 — Atomicity of automatic transitions

| Field | Description |
|---|---|
| Requirement ID | NFR-05 |
| Statement | Injected failures during automatic transitions shall not leave partial states, such as a closed loan without a maintenance record or a completed maintenance record without Available equipment. |
| Classification | System / Non-functional (S/NF) |
| Source | Project Plan §6.3; D1; D2; SR-09; SR-11 |
| Rationale | To maintain consistent records when an automatic multi-step transition fails. |
| Priority | To be confirmed. |
| Dependencies | Damaged-return workflow, maintenance-readiness workflow, database transactions and fault-injection test setup. |
| Status | Draft – Proposed threshold; not yet validated. |
| Version | 0.1 |
| Verification method | Controlled fault-injection tests in the test environment. |

**Measure and threshold**
- Measure: Number of injected failures that leave an invalid partial state.
- Threshold: 0 of 20 injected failures may leave an invalid partial state.

**Test conditions**
- Inject failures between steps of SR-09 and SR-11.
- Execute in the test environment.
- Perform 20 injected-failure tests.

**Assumptions and boundaries**
- SR-09: damaged return must close the loan, create the maintenance record and set equipment to Maintenance atomically.
- SR-11: maintenance completion must complete the maintenance record and set equipment to Available atomically.
- A failed operation must not leave only part of the transition committed.

**Expected outcome**
- Zero of the 20 injected failures may leave:
  - A closed loan without a maintenance record.
  - A completed maintenance record without equipment in Available status.

## 4. Organizational development requirements

These requirements describe development and quality processes, not product functionality.

### DEV-01 — Pull-request review

| Field | Description |
|---|---|
| Requirement ID | DEV-01 |
| Statement | Every normal change shall go through a pull request approved by a member other than its author before merge. |
| Classification | Organizational / Process requirement (not product functionality) |
| Source | Project Plan §6.4; GitHub workflow |
| Rationale | To ensure independent review of changes before they are merged. |
| Priority | To be confirmed. |
| Dependencies | Shared repository, branch and pull-request workflow, assigned reviewers. |
| Status | Draft – Not yet validated. |
| Version | 0.1 |
| Verification method | Repository settings and pull-request history. |

**Assumptions and boundaries**
- Applies to every normal change.
- The author cannot approve their own pull request.
- Emergency exceptions must be recorded according to the project workflow.

**Expected outcome**
- Every normal merged change has an approved pull request from a non-author reviewer.

### DEV-02 — Continuous integration

| Field | Description |
|---|---|
| Requirement ID | DEV-02 |
| Statement | CI shall build the project and run all automated tests on every push and pull request. Failing checks shall block merge, packaging and deployment. |
| Classification | Organizational / Process requirement (not product functionality) |
| Source | Project Plan §6.4; CI/CD workflow |
| Rationale | To detect integration and testing failures early and prevent unsuccessful changes from progressing. |
| Priority | To be confirmed. |
| Dependencies | Repository, selected CI tool, build configuration, automated tests and pipeline configuration. |
| Status | Draft – Not yet validated. |
| Version | 0.1 |
| Verification method | Pipeline configuration and CI run history. |

**Assumptions and boundaries**
- CI runs on every push and pull request.
- All automated tests are included.
- A failed check must stop the dependent merge, packaging and deployment steps.

**Expected outcome**
- Successful checks allow the workflow to proceed.
- Failed checks block merge, packaging and deployment.

### DEV-03 — Core business-logic test coverage

| Field | Description |
|---|---|
| Requirement ID | DEV-03 |
| Statement | Core business-logic line coverage shall be at least 80%, with the measurement scope and exclusions stated. |
| Classification | Organizational / Process requirement (not product functionality) |
| Source | Project Plan §6.4; testing and coverage policy |
| Rationale | To ensure meaningful automated test coverage of the application's core business logic. |
| Priority | To be confirmed. |
| Dependencies | Automated unit tests, coverage tool and defined core business-logic scope. |
| Status | Draft – Not yet validated. |
| Version | 0.1 |
| Verification method | Generated coverage report. |

**Assumptions and boundaries**
- Coverage applies to core business logic.
- Scope and exclusions must be stated.
- The plan does not permit changing exclusions simply to increase the reported percentage.

**Expected outcome**
- At least 80% line coverage for the defined core business-logic scope.

### DEV-04 — Protection of credentials and personal data

| Field | Description |
|---|---|
| Requirement ID | DEV-04 |
| Statement | No credentials or personal data shall be committed; only synthetic data and example configuration shall be used. |
| Classification | Organizational / Process requirement (not product functionality) |
| Source | Project Plan §6.4; GitHub workflow and security policy |
| Rationale | To prevent sensitive information from being exposed through the project repository. |
| Priority | To be confirmed. |
| Dependencies | Repository practices, synthetic test data, example configuration and secret-scanning CI check. |
| Status | Draft – Not yet validated. |
| Version | 0.1 |
| Verification method | Secret scan in CI. |

**Assumptions and boundaries**
- Test and demonstration data must be synthetic.
- Configuration examples must not contain real credentials.
- Credentials and personal data must not be committed to the repository.

**Expected outcome**
- No credentials or personal data are committed.
- Only synthetic data and example configuration are used.

## 5. Open points requiring confirmation

The following details are not fully defined in the baseline and must not be treated as approved decisions:

1. Priorities for SR-17, SR-18, NFR-01 to NFR-05 and DEV-01 to DEV-04.
2. Exact error codes and response-body structure for SR-18.
3. The authentication implementation and seeded-user setup.
4. The final participants for the NFR-03 usability test.
5. The exact measurement tools and reporting format for the NFR tests.
6. The selected CI tool and final pipeline configuration.
7. The precise scope of core business logic and any justified DEV-03 coverage exclusions.

These points should be resolved during requirements review and implementation planning.

## 6. Traceability and change control

Each requirement must be linked to its relevant Jira card, design element, test case and pull request.

| Requirement | Planned verification / related work |
|---|---|
| SR-17 | QA-07 – Authorization matrix test suite |
| SR-18 | Authentication and error-handling integration tests |
| NFR-01 | QA-08 – NFR measurements |
| NFR-02 | Concurrency integration tests; SR-05 |
| NFR-03 | QA-08 – Usability measurements |
| NFR-04 | QA-07 – Authorization matrix test suite |
| NFR-05 | Fault-injection and atomicity tests; SR-09 and SR-11 |
| DEV-01 | Repository and PR history |
| DEV-02 | CI configuration and run history |
| DEV-03 | Coverage report |
| DEV-04 | Secret-scan CI results |

Any approved change to a requirement must be recorded with its reason, affected requirements, impact, approval and implementation status.

**Document status:** Draft v0.1 – pending team review and stakeholder validation.
