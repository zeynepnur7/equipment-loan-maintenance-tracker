# Requirements Traceability Matrix (QA-09)

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** QA-09 — Create Requirements Traceability Matrix  
**Jira Issue:** KAN-41  
**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Status:** In Review  
**Last Updated:** 2026-12-08

---

## 1. Purpose

This document maintains traceability between the project's requirements, Jira work items, design elements, verification activities, pull requests, and releases.

It provides a structured way to verify that:

- Every identified requirement has a corresponding design or process element.
- Requirements are linked to the relevant Jira work items.
- Each requirement has an appropriate verification method or test.
- Implementation and documentation evidence can be traced through pull requests.
- Release information is recorded only when the relevant work is included in a release.

This matrix is a living document and must be updated as requirements, implementation tasks, tests, and evidence are completed.

## 2. Traceability Scope

The current requirements baseline includes:

| Requirement Group | Description |
|---|---|
| SR-17, SR-18 | Security and authentication-related system requirements |
| NFR-01 | Performance |
| NFR-02 | Concurrency integrity |
| NFR-03 | Usability |
| NFR-04 | Authorization correctness |
| NFR-05 | Atomicity of automatic transitions |
| DEV-01 | Independent pull-request review |
| DEV-02 | Continuous Integration (CI) |
| DEV-03 | Core business logic test coverage |
| DEV-04 | Secrets and synthetic test data |

The matrix also records relevant functional documentation and design work from the equipment, loan, maintenance, and architecture workstreams.

## 3. System Requirement Traceability

| Requirement ID | Requirement / Description | Jira Issue | Design Element | Test / Verification | Pull Request | Release | Status |
|---|---|---|---|---|---|---|---|
| SR-17 | Authorization and role-based access control | KAN-37 (QA-07) | Authorization filter and role-based authorization | Authorization matrix test suite; verify denied operations return HTTP 403 and do not modify data | Pending confirmation | Pending | Test plan completed; execution evidence pending |
| SR-18 | Authentication and secure password handling | Authentication work — Jira issue to be confirmed | Authentication service and password-hash handling | Authentication tests — exact test identifiers to be confirmed | Pending | Pending | Pending verification |

## 4. Non-Functional Requirement Traceability

The following requirements and measurement conditions are taken from the project's NFR document. They are targets and verification plans, not measured results.

| Requirement ID | Requirement | Jira Issue | Design Element | Verification Method / Test | Pull Request | Release | Status |
|---|---|---|---|---|---|---|---|
| NFR-01 | 95th-percentile API response time for loan creation must be no more than 500 ms | QA-08 — NFR measurement planning (Jira key to be confirmed: KAN-??) | Loan creation API, service layer, and database interaction | Performance test with 1,000 equipment records, 200 loan records, and 20 concurrent users. Run the load-test script three times in the CI/Docker environment and record p95 response time | Pending | Pending | Measurement pending |
| NFR-02 | Simultaneous attempts to borrow the same available equipment must result in exactly one successful loan creation and no duplicate active loans | QA-08 — NFR measurement planning (Jira key to be confirmed: KAN-??) | Loan creation transaction, concurrency control, and database constraints | Automated concurrency test: 20 simultaneous requests for one available item, repeated 10 times. Verify exactly one successful loan and no duplicate active loans | Pending | Pending | Measurement pending |
| NFR-03 | At least 80% of usability tasks must be completed without assistance within three minutes | QA-08 — NFR measurement planning (Jira key to be confirmed: KAN-??) | User interface and equipment, loan, and maintenance workflows | Usability test with at least four non-team participants completing five tasks: find equipment, borrow equipment, confirm a return, start and complete maintenance, and view the overdue list. Record completion rates and times | Pending | Pending | Participants and measurements pending |
| NFR-04 | 100% of operations denied by the authorization matrix must return HTTP 403 and make no changes to system data | KAN-37 (QA-07) | Authorization filter, role-based access control, and protected operations | Automated authorization matrix test suite on every CI build. Verify HTTP 403 responses and unchanged system data for rejected operations | Pending | Pending | Test plan completed; execution evidence pending |
| NFR-05 | Zero out of 20 injected failures may leave the system in an invalid partial state during automatic transitions | QA-08 — NFR measurement planning (Jira key to be confirmed: KAN-??) | Loan closure, maintenance creation, maintenance completion, and equipment status transition logic | Fault-injection testing between the steps of SR-09 and SR-11. Inject 20 failures in the test environment and verify database state after each failure | Pending | Pending | Measurement pending |

### 4.1 NFR Measurement Conditions

The following conditions must be preserved when carrying out the tests.

#### NFR-01 — Performance

- 1,000 equipment records.
- 200 loan records.
- 20 concurrent users.
- CI/Docker test environment.
- Load-test script executed three times.
- Record the 95th-percentile response time for loan creation.
- Acceptance threshold: p95 response time ≤ 500 ms.

#### NFR-02 — Concurrency Integrity

- 20 simultaneous requests for one available equipment item.
- Repeat the test 10 times.
- Exactly one request must successfully create a loan in each test.
- No duplicate active loans may exist.

#### NFR-03 — Usability

- At least four participants who are not team members.
- Each participant attempts the following five tasks:
  1. Find an equipment item.
  2. Borrow an equipment item.
  3. Confirm a return.
  4. Start and complete maintenance.
  5. View the overdue list.
- Each task must be completed without assistance within three minutes to count as successful.
- Acceptance threshold: at least 80% of tasks completed successfully.

#### NFR-04 — Authorization Correctness

- Execute the automated authorization matrix test suite.
- Run the tests on every CI build.
- Every operation denied by the authorization matrix must return HTTP 403.
- Rejected operations must not modify system data.
- Acceptance threshold: 100% correct denial behavior.

#### NFR-05 — Atomicity of Automatic Transitions

- Perform fault injection between the steps of SR-09 and SR-11.
- Execute the tests in the test environment.
- Inject 20 failures.
- Verify the database state after each failure.
- The system must not:
  - Close a loan without creating its required maintenance record.
  - Complete a maintenance record without returning the equipment item to Available status.
- Acceptance threshold: zero invalid partial states across all 20 injected failures.

## 5. Development and Quality Requirement Traceability

| Requirement ID | Requirement / Description | Jira Issue | Design / Process Element | Verification / Evidence | Pull Request | Release | Status |
|---|---|---|---|---|---|---|---|
| DEV-01 | Changes must follow the independent pull-request review policy | Jira issue to be confirmed | Git branching strategy and pull-request review policy | Verify that each applicable PR is reviewed and approved by a team member other than its author | PR history — individual PRs to be linked | Pending | Process evidence to be maintained |
| DEV-02 | The project must use an automated CI pipeline to build and test changes | KAN-39 — Set Up Continuous Integration (CI) Pipeline Using GitHub Actions | GitHub Actions workflow, Maven build, automated tests, and CI configuration | Successful GitHub Actions build and test runs on the pull request and main branch | PR #16 — CI-01: Set Up GitHub Actions Backend Pipeline | Pending | Completed; successful CI runs observed |
| DEV-03 | Core business logic must achieve at least 80% line coverage | Coverage work — Jira issue to be confirmed | JaCoCo coverage configuration and core business logic test suite | Generate and inspect the JaCoCo coverage report; verify core business logic line coverage is at least 80% | Pending | Pending | Coverage evidence pending |
| DEV-04 | Secrets must be handled securely and synthetic data must be used for testing | Jira issue to be confirmed | Configuration and secrets management policy; synthetic test-data policy | Review repository, configuration, and test data to verify that secrets are not committed and test data is synthetic | Pending | Pending | Review pending |

**Important:** The 80% core business logic line coverage target belongs to DEV-03. It is not the NFR-03 usability target.

## 6. Functional Requirements and Supporting Documentation Evidence

The following Jira items provide supporting requirements, business-rule, workflow, and design documentation. They are included to preserve traceability across the project workstreams.

| Jira Issue | Work Item | Related Area | Design / Documentation Evidence | Pull Request / Evidence | Jira Status in Screenshot |
|---|---|---|---|---|---|
| KAN-35 | Complete SRS Requirements Register (SR-17, SR-18, NFRs and DEVs) | System requirements and quality requirements | SRS Requirements Register | Requirements register documentation | Done |
| KAN-36 | [ARCH-01] Create System Architecture Diagram | System architecture | System architecture diagram | Architecture documentation | Done |
| KAN-10 | [EQ-01] Identify Equipment Attributes | Equipment | Equipment attributes documentation | Equipment requirements documentation | Done |
| KAN-11 | [EQ-02] Define Equipment Status Values | Equipment | Equipment status values and transitions | Equipment requirements documentation | Done |
| KAN-12 | [EQ-03] Write Equipment User Requirements | Equipment | Equipment user requirements | Equipment requirements documentation | Done |
| KAN-13 | [EQ-04] Write Equipment System Requirements | Equipment | Equipment system requirements | Equipment requirements documentation | Done |
| KAN-14 | [EQ-05] Define Equipment Business Rules | Equipment | Equipment business rules | Equipment requirements documentation | Done |
| KAN-15 | [EQ-06] Write Equipment Acceptance Criteria | Equipment | Equipment acceptance criteria | Equipment requirements documentation | Done |
| KAN-16 | [MT-01] Define Maintenance Requirements | Maintenance and overdue handling | Maintenance requirements | Maintenance requirements documentation | Done |
| KAN-23 | [LN-01] Define Loan Business Rules and User Borrowing Limits | Loan | Loan business rules and borrowing limits | Loan requirements documentation | Done |
| KAN-24 | [LN-02] Design Loan Entity and Lifecycle State Diagram | Loan | Loan entity and lifecycle state diagram | Loan design documentation | Done |
| KAN-37 | [QA-07] Create Authorization Matrix Test Plan | Security and authorization | Authorization matrix and role-based access rules | Authorization test plan | Done |
| KAN-38 | [DOC-01] Create Use Case Diagram | System behavior | Use case diagram | Use case documentation | Done |
| KAN-39 | Set Up Continuous Integration (CI) Pipeline Using GitHub Actions | Development and quality | CI workflow | PR #16 and successful CI runs | Done |
| KAN-40 | [DOC-01] Update Class Diagram with Equipment and Maintenance Attributes | Equipment and maintenance design | Updated class diagram | Class diagram documentation | Done |
| KAN-41 | [QA-09] Create Requirements Traceability Matrix | Quality assurance | This document | Current QA-09 pull request | Review |
| KAN-42 | [QA-10] Prepare Development and Quality Policies | Development and quality policies | Development and quality policy documentation | Pending | In Progress |

**Note:** Jira statuses above reflect the board screenshots provided on 2026-12-08. They are not a substitute for checking the latest Jira status before a later update.

## 7. Pull Request and Evidence Index

This section records implementation and documentation evidence that can be linked to requirements.

| Evidence ID | Evidence | Related Requirement / Work | Pull Request | Evidence Status |
|---|---|---|---|---|
| E-01 | SRS Requirements Register | SR-17, SR-18, NFR-01 to NFR-05, DEV-01 to DEV-04 | Requirements documentation PR — exact PR number to be confirmed | Documented |
| E-02 | Authorization Matrix Test Plan | SR-17, NFR-04 | Authorization test-plan PR — exact PR number to be confirmed | Documented |
| E-03 | GitHub Actions CI workflow | DEV-02 | PR #16 | Merged; successful CI runs observed |
| E-04 | System Architecture Diagram | Supporting system design | PR #9 | Merged |
| E-05 | Equipment requirements and documentation | Equipment workstream | PR #7 | Merged |
| E-06 | Loan entity and lifecycle documentation | Loan workstream | PR #4 and PR #1 — exact scope to be confirmed | PR #4 merged; PR #1 to be verified |
| E-07 | Maintenance workflow and requirements documentation | Maintenance workstream | PRs #5, #8, #10, #11, #12, #14, and #15 | Merged |
| E-08 | Use Case Diagram | System behavior and functional documentation | PR #13 | Merged |
| E-09 | Updated Equipment and Maintenance Class Diagram | Equipment and maintenance design | PR #18 | Merged |
| E-10 | Requirements Traceability Matrix | QA-09 | Current QA-09 PR — number pending | In Review |
| E-11 | Development and Quality Policies | QA-10 | Pending | In Progress |

## 8. Verification and Evidence Rules

The following rules apply when updating this matrix:

1. A requirement must not be marked verified until its verification activity has been performed and its evidence has been recorded.
2. A planned test is not equivalent to a passed test.
3. A pull request being merged does not automatically mean that the associated requirement has passed verification.
4. A successful CI run is evidence of the checks executed by that workflow, not proof that every NFR has been satisfied.
5. Performance, concurrency, usability, authorization, and atomicity results must be recorded with their actual test conditions.
6. A release identifier must remain Pending until the relevant work is included in a release.
7. If a Jira issue, test identifier, or pull request mapping cannot be confirmed, it must remain marked as Pending rather than being guessed.
8. The matrix must be updated whenever a team member completes relevant work or new evidence becomes available.

## 9. Outstanding Traceability Items

The following items still require evidence or confirmation:

| Item | Required Action |
|---|---|
| SR-17 | Link the authorization requirement to the completed test plan and later test execution evidence |
| SR-18 | Confirm the relevant authentication Jira issue, tests, and implementation PR |
| NFR-01 | Execute the performance test and record p95 response times |
| NFR-02 | Execute concurrency tests and record successful and rejected requests |
| NFR-03 | Confirm participants and record usability task completion results |
| NFR-04 | Execute the authorization matrix tests and verify HTTP 403 responses and unchanged data |
| NFR-05 | Execute the 20 fault-injection tests and record database-state results |
| NFR-01, NFR-02, NFR-03, NFR-05 | Confirm the QA-08 Jira key and replace the KAN-?? placeholder in Section 4 |
| DEV-01 | Record independent PR review evidence |
| DEV-02 | Retain successful CI workflow evidence and link it to the relevant PR |
| DEV-03 | Confirm JaCoCo configuration and record the actual coverage percentage |
| DEV-04 | Complete secrets and synthetic-data review |
| QA-09 | Complete review and merge the traceability matrix PR |
| QA-10 | Complete development and quality policies |

## 10. Update Policy

- Add every newly approved requirement to the appropriate section.
- Link each requirement to its relevant Jira issue.
- Record its design element and verification method.
- Add test identifiers when they are assigned or confirmed.
- Add pull request numbers when the corresponding work is submitted.
- Update evidence status only when evidence exists.
- Record release identifiers only after release.
- Keep all unconfirmed information marked as Pending.
- Review this matrix whenever the SRS Requirements Register, NFRs, development policies, or project implementation changes.

## 11. Review Notes

- This matrix is based on the current project documentation and Jira board evidence available on 2026-12-08.
- The NFRs are based on Project Plan v2.0 DRAFT and have not yet been validated.
- NFR-03 usability participants are still to be confirmed.
- NFR measurement results must be recorded with their test conditions and limitations.
- The 80% core business logic line coverage target is specified separately under DEV-03.
- NFR-01, NFR-02, NFR-03, and NFR-05 were previously linked to KAN-42 (QA-10) in error. They now point to QA-08 (NFR measurement planning), and its Jira key still needs to be confirmed.
- Some Jira and pull-request mappings remain pending confirmation; these have deliberately not been invented.
- Completion of QA-09 means the traceability structure and links are documented. It does not mean that all requirements have already passed verification.
