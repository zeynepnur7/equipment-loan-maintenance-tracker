# Requirements Traceability Matrix (QA-09)

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** QA-09 - Requirements Traceability Matrix and Week 3 Evidence Refresh\
**Jira Issue:** KAN-41 (original matrix), KAN-72 (evidence refresh)\
**Owner:** Fatma Alsaghir — Integration and Quality Lead
**Status:** Draft — Week 3 review pending
**Last Updated:** 2026-12-25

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
| SR-17 | Authorization and role-based access control | KAN-37, KAN-66, KAN-67 (QA-07) | Spring Security filter chain and role-based authorization | LoanAuthorizationMatrixTest and WaitingRequestAuthorizationTest; waiting-request results: 201, 403, 403, 401 and CSRF 403; QA-07 follow-up JSON assertions verified | [PR #39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [PR #41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), [PR #50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50) | Pending | Initial implementation and waiting-request authorization merged; QA-07 follow-up merged at ad8bad1; remaining workflows and database-state verification pending |
| SR-18 | Authentication and secure password handling | QA-07 | HTTP Basic authentication, BCrypt, environment-based demo credentials and standardized security error responses | Authentication, CSRF protection and JSON code/message response verification; 243 regression tests passed locally | PR #39, [PR #50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50) | Pending | Initial authentication merged; security-generated 401/403 improvements verified; system-wide consistent error handling remains pending |

## 4. Non-Functional Requirement Traceability

The following table records the original acceptance targets and latest verification evidence collected through 2026-12-19. Partial results are distinguished from complete requirement verification.

| Requirement ID | Requirement | Jira Issue | Design Element | Verification Method / Test | Pull Request | Release | Status |
|---|---|---|---|---|---|---|---|
| NFR-01 | P95 loan creation API response time must not exceed 500 ms | KAN-68 (QA-08) | Loan creation API, persistent JPA equipment gateway and PostgreSQL | LoanPerformanceIT: 1000 equipment records, 200 existing loans, 20 concurrent users; local targeted P95: 307.08, 44.38, 38.78 ms; local full regression P95: 339.65, 53.82, 45.21 ms | [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Pending | All six local MockMvc repetitions passed the numerical target; CI checks passed separately; first-run warm-up effects are suspected, with 339.65 ms retained as the highest observation; deployed HTTP verification pending |
| NFR-02 | Concurrent borrowing of the same available equipment must result in exactly one successful loan and zero duplicate active loans | QA-08 | Persistent JPA equipment gateway, loan transactions and database uniqueness constraints | LoanConcurrencyIT: 10 rounds of 20 attempts per session; 10 successes, 190 conflicts and zero duplicates; all 13 integration tests passed | [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Pending | Reverified with persistent PostgreSQL equipment at service and database levels; follow-up CI passed; PR #44 merged at f8fb1a7 |
| NFR-03 | At least 80% of usability tasks must be completed without assistance within three minutes | QA-08 | User interface and integrated workflows | Prepared evaluation procedure for at least four non-team participants completing five tasks each | [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Pending | Participant evaluation pending |
| NFR-04 | All denied authorization matrix operations must return HTTP 403 and leave system data unchanged | KAN-37, KAN-66, KAN-67 (QA-07) | Spring Security and role-based access control | All 13 existing loan authorization tests passed; six denied combinations returned HTTP 403 without invoking the loan service. WaitingRequestAuthorizationTest adds five cases covering authorized 201, two role-denial 403 responses, unauthenticated 401 and CSRF 403; follow-up JSON assertions verified | [PR #39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [PR #41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44), [PR #50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50) | Pending | Existing loan and waiting-request authorization tests passed; complete workflow coverage and direct database-state verification remain pending |
| NFR-05 | Zero invalid partial states across 20 injected failures during automatic transitions | QA-08 | Damaged-return processing, maintenance completion and persistent equipment status | Planned rollback experiments covering SR-09 and SR-11; existing maintenance transaction tests provide supporting evidence | PR #44, PR #45 | Pending | Persistent JPA gateway integration completed; dependent workflow readiness and 20 controlled failure injections remain unverified |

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
| DEV-01 | Changes must follow independent pull-request review policy | Jira issue to be confirmed | Feature branches and independent PR review | Rotation-review histories, reviewer comments, requested changes and approval records; PR #48 provides a documented example of changes requested, corrective commits and subsequent merge | [PR #27](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/27), [PR #28](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/28), [PR #34](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/34), [PR #35](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/35), [PR #41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), [PR #42](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/42), [PR #48](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/48) | Pending | Independent review evidence recorded; PR #42 merged at 0c048d1; final approval evidence to be checked; not all open PRs have approval |
| DEV-02 | Automated CI pipeline must build and test changes | KAN-39 (CI-01) | GitHub Actions, Maven, PostgreSQL and test reports | CI #84 expected failure and #87 recovery; [CI #105](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50492922942), [CI #106](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50492925510), [CI #107](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50496177964), [CI #108](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50496515095), [CI #109](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50510103576), [CI #110](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50510107426) passed | [PR #16](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/16), [PR #40](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/40), [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44), [PR #50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50) | Pending | CI operational; Docker test deployment merged; final release verification remains pending |
| DEV-03 | Core business logic must achieve at least 80% line coverage | Coverage work - Jira issue to be confirmed | JaCoCo and core domain/service tests | Initial seven-class scope: Loan, LoanService, OverdueService, Equipment, EquipmentStatusTransitions, EquipmentService and MaintenanceRecord; 265 of 280 lines covered (94.64%); overall coverage 406 of 425 lines (95.53%) | [PR #39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39) | Pending | Initial selected core scope exceeds 80%; complete integrated domain/service scope and final release measurement pending |
| DEV-04 | Secrets must be handled securely and synthetic data used for testing | Jira issue to be confirmed | Environment variables, ignored local configuration and synthetic test fixtures | Demo password environment documentation improved; hardcoded NFR datasource settings removed; unique synthetic fixtures and scoped cleanup verified | PR #39, PR #40, PR #44, PR #50 | Pending | Initial controls and follow-up improvements verified; repository-wide review pending |

**Important:** The 80% core business logic line coverage target belongs to DEV-03. It is not the NFR-03 usability target.

Coverage exclusions defined in plan Section 12: configuration classes, DTOs, the application main class and generated code. These exclusions must be justified and must not be changed to inflate coverage. The historical seven-class measurement is an initial selected scope, not proof of final integrated coverage.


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

### 6.1 Functional Implementation Traceability

Baseline: main commit 3c4905a reviewed on 2026-12-18, updated with evidence available on 2026-12-19 through main commit a516d42. Implementation, partial verification and complete acceptance are distinguished.

| Requirement | Work Item / Card | Design / Implementation | Test Evidence | Pull Request / Commit | Release | Status |
|---|---|---|---|---|---|---|
| UR-04 / SR-01 | KAN-47, KAN-48 | Equipment entity, repository and creation service | EquipmentTest, EquipmentServiceTest, EquipmentRepositoryTest | PRs #30, #31, #32 | Pending | Entity and creation implemented; full management workflow pending |
| SR-02 | EQ-08 / KAN-54 | EquipmentStatusTransitions | EquipmentStatusTransitionsTest | PRs #23, #26 | Pending | Transition validation implemented; integrated persistence verification pending |
| UR-01 | KAN-49 | Equipment search and availability queries | EquipmentServiceQueryTest, EquipmentRepositoryTest | PR #33 | Pending | Service-level queries implemented; UI acceptance pending |
| UR-02 / SR-03 | LN-03 | LoanService, equipment availability validation and persistent JPA gateway | LoanServiceTest, LoanLimitsTest, LoanConcurrencyIT, JpaEquipmentGatewayTest | [PR #27](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/27), [PR #45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45), [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Pending | Baseline implementation merged; persistent JPA gateway reverified locally during QA-08 regression; final workflow acceptance pending |
| SR-04 | LN-04 | Borrowing limits and maximum duration rules | LoanLimitsTest | PR #28; FI-01 evidence in PR #43 | Pending | Boundary tests verified |
| SR-05 | LN-03 / QA-08 | Database unique index and concurrent loan creation | LoanConcurrencyIT | [PR #27](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/27), [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Pending | Persistent PostgreSQL concurrency reverified: 10 successful loans, 190 conflicts and zero duplicate active loans |
| SR-06 | LN-03 | Loan creation and equipment status changes | LoanServiceTest, LoanConcurrencyIT, JpaEquipmentGatewayTest | [PR #27](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/27), [PR #45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45), [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Pending | Loan creation and persistent gateway integration tested; complete system-level atomicity verification pending |
| UR-05 / SR-07 | LN-05, LN-06, LN-07 | Loan return request and confirmation workflows | LoanReturnServiceTest, LoanReturnIT, LoanAuthorizationMatrixTest | PRs #34, #35, #39 | Pending | Existing return workflow verified; damaged return pending integration |
| SR-08 | LN-07 | Good-return confirmation | LoanReturnServiceTest, LoanReturnIT, JpaEquipmentGatewayTest | [PR #34](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/34), [PR #35](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/35), [PR #45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45), [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Pending | Good-return behavior and persistent JPA gateway integration reverified during QA-08 full regression; release acceptance pending |
| SR-09 | LN-08 | Damaged return and automatic maintenance creation | MaintenanceRecordTest, MaintenanceRepositoryIT; future NFR-05 tests | PRs #29, #36 provide maintenance persistence components | Pending | Maintenance persistence available; full atomic workflow not yet verified |
| SR-10 | MT-08 | Technician-only maintenance permissions | Maintenance authorization tests required | Pending | Pending | Full authorization verification pending |
| UR-06 / SR-11 | MT-07 | Maintenance completion and equipment readiness | MaintenanceRecordTest, MaintenanceRepositoryIT; future rollback tests | PRs #24, #29, #36 provide supporting components | Pending | Atomic completion workflow requires independent verification |
| UR-08 / SR-12 (D3; SR-EQ-17/18/20/27/28, SR-MT-14/15/16) | KAN-52 | EquipmentRetirementService; maintenance closure | EquipmentRetirementServiceTest, EquipmentRetirementServiceIT, MaintenanceRecordRetirementTest | [PR #51](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/51) / 55e1258 | Pending | Service implementation and tests present; final execution and REST authorization pending |
| SR-EQ-25 (deletion) | KAN-52 | EquipmentDeletionService | EquipmentDeletionServiceTest, EquipmentDeletionServiceIT | [PR #51](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/51) / 55e1258 | Pending | Service implementation and tests present; final execution and REST authorization pending |
| SR-13 | MT-05.1, MT-05.2 | LoanRepository overdue queries and OverdueService logic | OverdueRepositoryIT, OverdueServiceTest | PRs #37, #38 | Pending | Overdue query logic and boundary cases tested |
| UR-07 / SR-14 | Overdue tracking | Manager overdue list | OverdueServiceTest; future UI acceptance tests | PRs #37, #38 | Pending | Service-level evidence available; full manager-facing acceptance pending |
| SR-15 | LN-09 | Waiting request persistence and uniqueness | WaitingRequestTest, WaitingRequestServiceTest, WaitingRequestControllerTest, WaitingRequestAuthorizationTest, WaitingRequestIT | [PR #41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), merge commit 4b2e97a; QA-08 regression in [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Pending | Implementation merged; domain, service, controller, authorization and integration tests passed during QA-08 local full regression; final acceptance pending |
| UR-03 / SR-16 (repository SR-LN-13) | LN-10, LN-11 / CHG-01 | LoanService.renewLoan; WaitingRequestRepository | LoanRenewalServiceTest, LoanRenewalIT; v1 and CHG-01 regression trail in [change log](../change-log.md) | [PR #42](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/42) / 0c048d1; [PR #53](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/53) / 4fa7dfa | Pending | Both merged; local and CI verification reported in change log; instructor/demo approval and final acceptance pending |
| SR-17, SR-18 | QA-07 | Authentication and authorization | LoanAuthorizationMatrixTest, LoanAuthorizationTest, WaitingRequestAuthorizationTest | [PR #39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [PR #41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), [PR #50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50) | Pending | See Sections 3 and 4 for verified scope and outstanding limitations |

The functional implementation table preserves the 2026-12-18 baseline and incorporates the verified Week 2 updates. PR #45 persistent JPA equipment and manual maintenance integration and PR #41 waiting requests were reverified through the QA-08 local full regression. PR #48 equipment details update was subsequently merged at a516d42 after concurrency-related review corrections. Complete workflow acceptance and release verification remain pending.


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
| E-10 | Requirements Traceability Matrix | QA-09 | PR #19, [PR #46](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/46) | Original matrix and Week 2 refresh merged at 955591e; Week 3 refresh pending review |
| E-11 | Development and Quality Policies | QA-10 | [PR #20](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/20) | Initial policies merged; final review pending |
| E-12 | Spring Security implementation, authentication, BCrypt and authorization tests | SR-17, SR-18, NFR-04, QA-07 | [PR #39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39) | Merged; 13 authorization matrix tests passed within the existing loan endpoint scope |
| E-13 | JaCoCo coverage report | DEV-03 | [PR #39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39) | Initial seven-class scope: 265/280 lines (94.64%); overall 406/425 (95.53%); scope and exclusions documented in Section 5; final integrated coverage pending |
| E-14 | Docker packaging, automated test deployment and smoke tests | DEV-02, test deployment | [PR #40](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/40) | [CI #88](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50313678339) passed; backend health UP and four required database tables verified |
| E-15 | Controlled loan-limit fault injection and defect recovery | DEV-02, FI-01 | [PR #43](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/43) | 13 baseline tests passed; 3 failures detected after injection; [CI #84](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50307365151) failed as expected; [CI #87](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50308124578) passed after revert |
| E-16 | Initial NFR performance, concurrency and authorization measurements | NFR-01, NFR-02, NFR-04, QA-08 | [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | 37 local integration tests passed; [CI #89](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50323988189) passed; measurement limitations documented |
| E-17 | Usability evaluation procedure and transaction atomicity experiment plan | NFR-03, NFR-05, QA-08 | [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Procedures documented; measured results pending |
| E-18 | QA-07 review feedback and standardized security-generated JSON error responses | SR-17, SR-18, NFR-04, QA-07 | [PR #50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50) | Commit 1b5d580; 211 Surefire and 32 Failsafe tests passed locally; [CI #107](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50496177964) and [CI #108](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50496515095) passed; merged at ad8bad1 |
| E-19 | Persistent JPA performance and concurrency reverification | NFR-01, NFR-02, QA-08 | [PR #44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Commit fde4a32; 256 local tests passed; targeted local P95: 307.08, 44.38, 38.78 ms; full local regression P95: 339.65, 53.82, 45.21 ms; zero duplicate active loans; [CI #109](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50510103576) and [CI #110](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50510107426) passed; merged at f8fb1a7 |
| E-20 | Updated Docker deployment and integrated schema verification | DEV-02, test deployment | [PR #40](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/40) | Commit 1ac7d68; 244 local tests passed; [CI #105](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50492922942) and [CI #106](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50492925510) passed; integrated smoke checks updated; merged at 888ba4a |
| E-21 | Setup and recovery procedures | DOC-02 | [PR #47](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/47) | Merged setup, database backup, restoration and application rollback procedures |
| E-22 | Actual PostgreSQL backup and restoration verification | DOC-02 | [PR #49](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/49) | Isolated restoration verified on 2026-12-19; original four-table schema and synthetic data verified; expanded schema recovery, application rollback and independent setup execution pending |
| E-23 | Persistent JPA Equipment Gateway and manual maintenance integration | MT-03.4, equipment persistence, QA-08 | [PR #45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45) | Merged at 5bf8e80; JPA gateway, maintenance and loan regression tests passed in QA-08 local full verification; complete NFR-05 experiments pending |
| E-24 | Waiting-request implementation and authorization | SR-15, SR-17, NFR-04, LN-09 | [PR #41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41) | Merged at 4b2e97a; five domain, service, controller, authorization and integration test classes passed during QA-08 full regression |
| E-25 | Equipment update validation and concurrent status protection | EQ-12, KAN-51 | [PR #48](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/48) | Independent review requested corrections; concurrency regression test added, transactional pessimistic locking implemented, unique violations handled on flush and repository tests strengthened; author reported 228 passing tests, both CI checks passed, merged at a516d42; SR-EQ-13 controller authorization remains pending |
| E-26 | Loan renewal v1 | UR-03, SR-16, LN-10 | [PR #42](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/42) | Merged at 0c048d1; historical v1 regression trail in change log |
| E-27 | CHG-01 renewal restriction | SR-16 / SR-LN-13, LN-11 | [PR #53](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/53) | Merged at 4fa7dfa; local and CI verification reported in change log; external approval pending |
| E-28 | Equipment retirement and deletion | D3, SR-EQ-17/18/25/27/28, KAN-52 | [PR #51](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/51) | Merged at 55e1258; service and integration test source present; final execution pending |
| E-29 | AI-use log | Responsible assistance evidence | [PR #52](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/52) | Merged at 2049ecd; see docs/AI_USE_LOG.md |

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

| Item | Required Action |
|---|---|
| SR-17 | Extend authorization verification to newly integrated endpoints and verify database state after rejected operations |
| SR-18 | Security-generated JSON error responses verified in PR #50; system-wide error-path verification remains pending |
| NFR-01 | Persistent equipment MockMvc measurements completed; deployed HTTP verification remains pending |
| NFR-02 | Persistent JPA concurrency integrity reverified; retain evidence; PR #44 merged at f8fb1a7; final baseline regression pending |
| NFR-03 | Conduct usability evaluation with at least four non-team participants and record actual results |
| NFR-04 | Extend the authorization matrix to all implemented protected workflows and verify unchanged database state |
| NFR-05 | Confirm damaged-return and maintenance-completion integration, then execute 20 rollback experiments |
| QA-08 | KAN-68: complete remaining NFR measurements and record their actual evidence |
| DEV-01 | Record independent review and approval evidence for applicable pull requests |
| DEV-02 | Confirm final CI trigger coverage, deployment integration and release verification |
| DEV-03 | Confirm the complete integrated domain/service coverage scope against plan Section 12 and measure final release coverage |
| DEV-04 | Complete repository-wide secrets and synthetic-data review |
| QA-09 | Extend functional implementation traceability and complete review of this update |
| QA-10 | Review and finalize development and quality policies |
| Release | Record release identifiers after the verified release is created |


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

- Initial traceability baseline established on 2026-12-08 and updated on 2026-12-18.
- Authentication and authorization implementation evidence is recorded in PR #39.
- Docker-based test deployment and smoke-test evidence is recorded in PR #40 and CI #88.
- Controlled fault injection and recovery evidence is recorded in PR #43 and CI runs #84 and #87.
- Initial NFR measurements are recorded in PR #44 and CI #89.
- Initial MockMvc performance and service-level concurrency tests do not establish full deployment-level verification.
- Usability and transaction atomicity measurements remain pending.
- Persistent equipment gateway integration has since been reverified in QA-08; newly implemented workflows still require appropriate independent acceptance verification.
- Jira mappings, review approvals and release identifiers must not be invented.
- Completion of the traceability structure does not imply that every requirement has passed verification.

### Week 2 Evidence Refresh — 2026-12-19

- QA-07: review corrections recorded in PR #50; [CI #107](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50496177964) and [CI #108](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50496515095) passed.
- QA-08: persistent JPA re-verification recorded in PR #44;
  [CI #109](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50510103576) and [CI #110](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50510107426) passed.
- Docker deployment: PR #40 merged at 888ba4a; five-table integrated schema verification documented.
  [CI #105](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50492922942) and [CI #106](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50492925510) passed.
- DOC-02: setup and recovery procedures merged through PR #47;
  actual recovery evidence recorded in PR #49.
- QA-09: evidence updated through the existing PR #46.
- Latest main baseline reviewed: a516d42.
- PR #48 equipment update merged at a516d42 following concurrency and persistence review corrections.
- PR #41 waiting requests merged at 4b2e97a.
- PR #45 persistent equipment and manual maintenance merged at 5bf8e80.
- Direct CI evidence links are recorded in Section 7.
- Successful local and CI verification is distinguished from PR merge,
  release and complete system acceptance.
- Historical measurements and evidence remain preserved.
- Unexecuted Week 3 verification activities remain pending.

### Week 3 Evidence Refresh — 2026-12-25

- Reviewed baseline: `55e1258b153d2c1b2e6177a1fd8147b30f98d98f` (local HEAD and origin/main at inspection).
- Merge history confirms PR #46 (955591e), #44 (f8fb1a7), #50 (ad8bad1), #49 (ed4fdf7), #42 (0c048d1), #53 (4fa7dfa), #51 (55e1258) and #52 (2049ecd).
- CHG-01 mapping: plan UR-03, BR-17 v2, SR-16 v2, FS-03 v2 and SC-04; repository BR-09, BR-21, SR-LN-13 and AC-LN-13. See change log for original and revised tests, simulated approval and limitations. LN-11 is not counted as a strict TDD cycle.
- PR #54 and #55 are not included in the reviewed baseline; their final merge and verification remain pending.
- Existing FI-01, CI and recovery evidence is historical and retained. No new test execution or CI verification is claimed by this refresh.
- Final integrated regression, deployed performance, usability, full authorization/database-state checks, NFR-05, independent setup, acceptance, coverage and release evidence remain pending.
- Week 3 Jira follow-up key and peer review remain pending.
