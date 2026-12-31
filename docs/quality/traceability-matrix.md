# Requirements Traceability Matrix (QA-09)

**Project:** Equipment Loan and Maintenance Tracker\
**Task:** QA-09 - Requirements Traceability Matrix and Final Evidence Refresh\
**Jira Issue:** KAN-41 (original matrix), KAN-72 (evidence refresh), KAN-83 (final traceability matrix and evidence index)\
**Owner:** Fatma Alsaghir — Integration and Quality Lead
**Status:** Week 4 evidence refresh — ready for peer review; release verification pending
**Last Updated:** 2026-12-31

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

## 2. Traceability Scope and Baseline

- Repository snapshot: `main` revision `8e5d642e20c22e89cbbbe83dc0ce821d58783180` (2026-12-31).
- Measured integrated backend baseline: `256994f`, Backend CI #163 (2026-12-29). The downloaded Maven XML reports contain 363 Surefire and 121 Failsafe passing tests (484 total), with no failures, errors or skipped tests. These detailed counts are from CI #163, not newly extracted reports for `8e5d642`.
- PR #65 (DOC-02), #67 (DEV-01–04) and #66 (QA-08) are merged into the inspected main snapshot. The supplied Git diff from `256994f` to `8e5d642` restricted to `backend` and `.github/workflows` shows no backend changes, only modified `ci.yml` and added `secret-scan.yml`. The earlier tests and coverage are therefore relevant to the unchanged backend. Successful post-merge main executions of Backend CI and Secret Scan are recorded in E-41; detailed metrics remain attributed to their original evidence. Final release-tag verification is separate.
- Authoritative requirement identifiers: the [SRS register](../requirements/SRS_Requirements_Register.md) (SR-17, SR-18, NFR-01–05, DEV-01–04); [system requirements](../requirements/system-requirements.md) (77 module SRs); [user requirements](../requirements/user-requirements.md) (27 module URs); [acceptance criteria](../requirements/acceptance-criteria.md) (67 module ACs); [use cases](../diagrams/use-case-diagram.md) (UC-01–16). The plan's unprefixed IDs are distinct from the detailed repository IDs.
- [Change log](../change-log.md) records CHG-01, CHG-02 and CHG-03. Proposed thresholds and requirements remain subject to formal validation.
- Status terminology: **Verified in stated scope** means matching executed test evidence exists; **Partial** means supporting evidence exists but the entire requirement is not established; **Pending** means required evidence or implementation has not been confirmed. A merged PR, documented test or Jira status alone is not a pass.
- All release mappings remain **Pending** until the actual release revision/tag is confirmed. The latest Jira statuses are not inferred from merge status.

## 3. System Requirement Traceability

| Requirement | Jira / work item | Design / implementation | Verification evidence | PR / evidence | Status |
|---|---|---|---|---|---|
| SR-17 — authorization matrix and clear errors | KAN-37, KAN-66, KAN-67 (QA-07), QA-08 | Spring Security, role rules, authenticated principal, exception handlers | 26 identified denied role-operation checks passed across loans, equipment, waiting requests, maintenance and overdue; 72 related tests passed. Selected persisted state checks; other denials use mocked no-service-interaction checks. | [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), [#50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); E-12, E-18, E-30, E-35 | Partial: full plan matrix (including unimplemented operations), consistent errors and comprehensive DB invariants pending. |
| SR-18 — authenticate seeded users, password hashes and consistent errors | QA-07 | HTTP Basic, BCrypt-encoded environment-configured demo accounts, CSRF, standardized security responses | LoanAuthorizationMatrixTest; LoanAuthorizationTest; controller/API validation and conflict tests. Invalid password, missing auth and CSRF; security-generated 401/403 JSON. | [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#61](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/61); E-12, E-18, E-30 | Partial: source supports BCrypt and env configuration; complete seeded-user/password-storage and all error-path reconciliation pending. |

## 4. Non-Functional Requirement Traceability

Results below supersede the earlier measurements only for the tested baseline and scope. Original measurements remain in [NFR measurements](nfr-measurements.md), Sections 1–8, and E-16–E-19.

| Requirement / acceptance target | Jira / work item | Design / verification | Observed result (CI #163) | PR / evidence | Status |
|---|---|---|---|---|---|
| NFR-01 — P95 loan creation ≤ 500 ms | KAN-68, KAN-81 (QA-08) | LoanPerformanceIT; MockMvc, 1,000 equipment, 200 existing loans, 20 concurrent simulated borrowers, 3 repetitions | 75.08 / 39.14 / 36.13 ms P95; 60 measured requests; 3 tests passed. | [#44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); E-19, E-30, E-35 | Verified within MockMvc API-layer scope; deployed HTTP/network load and automated numerical CI gate pending. |
| NFR-02 — one successful loan per 20 attempts, 10 rounds, zero duplicate active loans | QA-08 (KAN-68, KAN-81) | LoanConcurrencyIT; persistent JPA gateway, PostgreSQL unique index, loan transaction | 200 attempts, 10 successful, 190 rejected, zero duplicate active loans; 10/10 rounds and all 13 class tests passed. | [#27](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/27), [#44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44), [#45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); E-19, E-30, E-35 | Verified at service/DB level; simultaneous deployed HTTP requests pending. |
| NFR-03 — ≥80% successful tasks unassisted within 3 minutes | QA-08 (KAN-68, KAN-81) | At least four non-team participants, five tasks each; [procedure](nfr-measurements.md#7-nfr-03--usability-measurement) | No participant results collected. | [#44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); E-17, E-35 | Pending; no usability pass claimed. |
| NFR-04 — 100% denied matrix operations return 403 and preserve data | QA-07, QA-08 (KAN-37, KAN-66, KAN-67, KAN-68, KAN-81) | LoanAuthorizationMatrixTest, LoanAuthorizationTest, EquipmentControllerTest, WaitingRequestAuthorizationTest, MaintenanceApiIT, OverdueApiIT | 26 reviewed denied combinations passed; all 72 related tests passed. | [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), [#50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); E-30, E-35 | Partial: full matrix and direct DB-state verification pending; mock non-invocation is not DB evidence. |
| NFR-05 — zero invalid partial states in ≥20 controlled failure injections | QA-08 (KAN-68, KAN-81); LN-08 / MT-07 | DamagedReturnRollbackIT (D1 / SR-LN-10, SR-EQ-29); MaintenanceRollbackIT (D2 / SR-MT-11, SR-EQ-30) | D1: 20/20 (10 equipment-update + 10 maintenance-persistence failures); D2: 10/10 equipment-update failures; 0/30 invalid partial states. | [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); E-30, E-31, E-35 | Verified in controlled D1/D2 fault-injection scope; other failure modes and release rerun not established. |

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

- Perform fault injection between the steps of plan SR-09 and SR-11 (repository SR-LN-10 / SR-EQ-29 and SR-MT-11 / SR-EQ-30).
- Execute the tests in the test environment.
- Inject 20 failures.
- Verify the database state after each failure.
- The system must not:
  - Close a loan without creating its required maintenance record.
  - Complete a maintenance record without returning the equipment item to Available status.
- Acceptance threshold: zero invalid partial states across all 20 injected failures.

## 5. Development and Quality Requirement Traceability

| Requirement / target | Jira / work item | Process and evidence | PR / evidence | Status |
|---|---|---|---|---|
| DEV-01 — independent PR approval | KAN-42, KAN-82 (QA-10) | Protect main active since 2026-12-29: required PR, ≥1 approving review, required Build and Test Backend, no bypass, blocked force pushes/deletion; up-to-date-before-merge not enabled. PR #67 blocked pending approval; Zeynep approved before merge. | [#20](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/20), [#48](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/48), [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67); E-34, E-36 | Current enforcement confirmed; earlier direct pushes (including retroactive #7) acknowledged; exhaustive historical review reconciliation and pre-activation screenshot pending. |
| DEV-02 — automated build/test and required merge check | KAN-39 (CI-01), KAN-42, KAN-82 (QA-10) | CI #163: 484 passing tests and deployment smoke checks. Historical #84 failure/#87 recovery and #131 compilation failure with downstream steps skipped. PR #67 removed both path filters; PR #66 documentation branch had four successful checks after conflict resolution. | [#16](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/16), [#40](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/40), [#43](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/43), [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); E-15, E-30, E-34, E-35, E-36, E-41 | Required check and trigger correction integrated. Backend CI #172 and #175 succeeded on main after PRs #67 and #66 (E-41); final release verification pending. |
| DEV-03 — ≥80% core business-logic line coverage | KAN-42, KAN-82 (QA-10) | JaCoCo CI #163: original 7 classes 423/435 (97.24%); expanded 12 classes 597/625 (95.52%); overall 902/943 (95.65%). All 5 additional classes confirmed by module reviewers. | [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67); E-13, E-30, E-34 | PASS against 80% at measured baseline; final release coverage pending. |
| DEV-04 — secrets and synthetic test data | KAN-42, KAN-82 (QA-10) | Gitleaks workflow in main; initial Secret Scan #1 scanned 249 commits with 0 detected secrets. Digest-pinned image, read-only mount, no network, redacted logs; environment configuration and synthetic fixture controls. | [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#40](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/40), [#44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44), [#50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50), [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67); E-34, E-37, E-41 | Automated scanning integrated. Secret Scan #10 and #13 succeeded on main after PRs #67 and #66 (E-41). Detailed post-merge scan counters not inspected; comprehensive synthetic-data review pending. Scan is not a guarantee of no sensitive data. |


**Coverage scope:** the original seven classes (Equipment, EquipmentStatusTransitions, EquipmentService, Loan, LoanService, OverdueService, MaintenanceRecord) remain the comparison baseline. Added EquipmentDeletionService, EquipmentRetirementService (Zeynep); WaitingRequest, WaitingRequestService (Ali); MaintenanceService (Selin). See [development policies §6](development-and-quality-policies.md) for counters and confirmations. MaintenanceService 81/93 (87.10%); EquipmentService 76/76 (100%). Overall branch coverage 255/280 (91.07%) and instruction coverage 3616/3775 (95.79%). The 80% line-coverage criterion is DEV-03, not usability NFR-03.

Coverage exclusions follow plan §12 (configuration, DTOs, application main class and generated code). Do not change scope to inflate the percentage.

## 6. Functional Requirements and Supporting Documentation Evidence

The following historical Jira items provide supporting requirements, business-rule, workflow, and design documentation. They are included to preserve traceability across the project workstreams.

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

**Note:** Historical Jira statuses above reflect the board screenshots provided on 2026-12-08. They are not a substitute for checking the latest Jira status before a later update.

### Week 4 Jira evidence (2026-12-31)

Status captured in the supplied [Jira board](https://zeynepnur.atlassian.net/jira/software/projects/KAN/boards/2?filter=&groupBy=none) screenshots. These are scoped work-item statuses, not blanket requirements or release acceptance.

| Jira issue | Work item | Board status | Related PR / evidence |
|---|---|---|---|
| [KAN-80](https://zeynepnur.atlassian.net/browse/KAN-80) | DOC-02 Expanded Recovery and Rollback Verification | Done | [PR #65](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/65); E-38; independent setup remains pending |
| [KAN-81](https://zeynepnur.atlassian.net/browse/KAN-81) | QA-08 Integrated Non-Functional Requirements Re-verification | Done | [PR #66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); E-30, E-35; NFR verification limitations remain |
| [KAN-82](https://zeynepnur.atlassian.net/browse/KAN-82) | QA-10 Integrated Quality Policy Verification and Automated Secret Scanning | Done | [PR #67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67); E-34, E-36, E-37; remaining DEV verification limitations retained |
| [KAN-83](https://zeynepnur.atlassian.net/browse/KAN-83) | QA-09 Final Requirements Traceability Matrix and Evidence Index | In Progress | This document; PR and approval pending |
| [KAN-84](https://zeynepnur.atlassian.net/browse/KAN-84) | Final Integrated Release Verification | Backlog | Final selected release revision, CI, scan and deployment evidence pending |
| [KAN-30](https://zeynepnur.atlassian.net/browse/KAN-30) | LN-08 Damaged return creates maintenance record (D1) | Done | [PR #54](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/54), [PR #57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57); E-31 |

### 6.1 Functional Implementation Traceability — Current Detailed Requirements

The rows below group related IDs, explicitly map all documented module SR, UR and AC identifiers, and connect the use-case table to implementation, actual test report evidence and known work items/PRs. IDs in a grouped row do not imply each criterion has been independently passed. Each listed test class is present in the archived CI #163 reports; the current source was inspected separately. Work-item identifiers are retained only when supported by project records. Week 4 Jira-card mappings and the visible LN-08 card are confirmed above; other exact mappings and current statuses not visible in the screenshots remain unconfirmed. Historical links from the former matrix are retained in the evidence index and Section 6.2.

| User requirement(s) | System requirement(s) | Acceptance criteria | UC | Work item / Jira | Design / code | CI #163 test evidence | PR(s) | Verification status / gap |
|---|---|---|---|---|---|---|---|---|
| UR-EQ-04 | SR-EQ-01–06, SR-EQ-24, SR-EQ-26 | AC-EQ-01–04, AC-EQ-17 | UC-08 | KAN-47, KAN-48, KAN-73 / EQ-15, KAN-79 / EQ-17, KAN-78 / CHG-03 | Equipment, EquipmentService, EquipmentRepository, EquipmentController, V3 | EquipmentTest; EquipmentServiceTest; EquipmentRepositoryTest; EquipmentServiceFieldLengthTest; EquipmentApiValidationTest; EquipmentControllerTest | [#30](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/30), [#31](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/31), [#32](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/32), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#61](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/61), [#62](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/62) | Verified in tested API/service/persistence scope: required fields, defaults, uniqueness, trim/length/category rules; UI acceptance pending. |
| UR-EQ-01–03, UR-EQ-05, UR-EQ-09, UR-EQ-11–12 | SR-EQ-07–12 | AC-EQ-05–08 | UC-01, UC-08, UC-13 | KAN-49; KAN-73 / EQ-15 | EquipmentService queries; GET /api/equipment and /{id}; filters | EquipmentServiceQueryTest; EquipmentRepositoryTest; EquipmentControllerTest | [#33](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/33), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55) | Verified for backend views, search and filters. Role-specific UI presentation and end-user acceptance pending. |
| UR-EQ-06 | SR-EQ-13–16, SR-EQ-24, SR-EQ-26 | AC-EQ-09–10, AC-EQ-17 | UC-08 | KAN-51 / EQ-12, KAN-73 / EQ-15, KAN-79 / EQ-17 | EquipmentService.update; pessimistic lock; timestamps; PUT /api/equipment/{id} | EquipmentServiceUpdateTest; EquipmentRepositoryTest; EquipmentUpdateConcurrencyIT; EquipmentServiceFieldLengthTest; EquipmentApiValidationTest; EquipmentControllerTest | [#48](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/48), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#61](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/61), [#62](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/62) | Verified for editable fields, invalid updates, protected status and timestamp, role access; UI pending. |
| UR-EQ-03, UR-EQ-08, UR-EQ-12 | SR-EQ-19–20, SR-EQ-23; SR-LN-03; SR-MT-17, SR-MT-21 | AC-EQ-11–12, AC-EQ-20, AC-MT-22 | UC-02, UC-09, UC-14–16 | EQ-08 / KAN-54; LN-03; MT-03.4 | EquipmentStatusTransitions, EquipmentStatus, LoanService, JPA gateway; separate maintenance statuses | EquipmentStatusTransitionsTest; EquipmentTest; LoanServiceTest; JpaEquipmentGatewayTest; DamagedReturnMaintenanceIT; MaintenanceServiceIT | [#23](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/23), [#26](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/26), [#27](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/27), [#45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45), [#51](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/51), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57) | Verified status-transition and borrowing-guard cases in unit/service/DB scope; full API/UI workflow acceptance pending. |
| UR-EQ-07–08 | SR-EQ-17–18, SR-EQ-20, SR-EQ-27–28; SR-MT-14–16 | AC-EQ-13–14, AC-EQ-18–20; AC-MT-16–19 | UC-09 | KAN-52 / EQ-13; KAN-73 / EQ-15 | EquipmentRetirementService; MaintenanceRecord.closeAsRetired; transaction; REST retire | EquipmentRetirementServiceTest; EquipmentRetirementServiceIT; MaintenanceRecordRetirementTest; EquipmentControllerTest; MaintenanceLifecycleIT | [#51](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/51), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57) | Verified D3 status, history preservation and selected rollback/concurrency cases; API role/invalid status checks; final demo pending. |
| UR-EQ-04 (inventory correction context) | SR-EQ-25, SR-EQ-21 | AC-EQ-15–16 | No dedicated UC for deletion in table | KAN-52 / EQ-13; KAN-73 / EQ-15; CHG-02 | EquipmentDeletionService; DELETE /api/equipment/{id}; only Available without history by Manager | EquipmentDeletionServiceTest; EquipmentDeletionServiceIT; EquipmentControllerTest | [#51](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/51), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#58](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/58) | Verified in service/persistence/API test scopes; dedicated deletion UC/UR mapping pending. |
| UR-EQ-04, UR-EQ-06–08; UR-MT-02–05 | SR-EQ-21–22; SR-MT-19–20 | AC-EQ-16, AC-EQ-19, AC-EQ-24; AC-MT-21–22 | UC-08–09, UC-14–16 | QA-07; KAN-73 / EQ-15; MT-08 | SecurityConfig, authentication principal, API error handlers and maintenance role checks | EquipmentControllerTest; EquipmentApiValidationTest; MaintenanceApiIT; MaintenanceLifecycleIT; LoanAuthorizationMatrixTest | [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66) | Partial: tested forbidden actions and no direct status-change endpoint; full matrix, consistent error paths and comprehensive DB invariants pending (SR-17/18, NFR-04). |
| UR-LN-01, UR-LN-06 | SR-LN-01–03 | AC-LN-01–04 | UC-02 | LN-03; QA-08 | LoanService, LoanController, persistent gateway, PostgreSQL partial unique index | LoanServiceTest; LoanTest; LoanControllerTest; LoanAuthorizationMatrixTest; LoanConcurrencyIT; JpaEquipmentGatewayTest | [#27](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/27), [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44), [#45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45) | Verified creation, unavailable equipment rejection, role checks and concurrency in tested scopes; deployed HTTP concurrency pending. |
| UR-LN-02, UR-LN-06 | SR-LN-04–05 | AC-LN-05–07 | UC-04 | LN-04; FI-01 | LoanLimits / user-category rules, LoanService, due dates | LoanLimitsTest; LoanConcurrencyIT; LoanReturnIT | [#28](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/28), [#43](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/43), [#44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Verified category limits/date boundaries and active count; borrower-facing limit display not evidenced (UR-LN-02 partial). |
| UR-LN-03 | SR-LN-06 | No dedicated AC found | UC-03 | Exact Jira key pending | Loan entity/repository exists; no own-loan listing route in LoanController | No matching executed own-loan listing/ownership acceptance test identified | Pending | Pending: borrower-specific active/history listing not established by the inspected backend. |
| UR-LN-04 | SR-LN-07 | No dedicated AC found | UC-11 | Exact Jira key pending | Loan repository and overdue-only GET route; no all-active-loans listing route identified | Overdue tests cover a subset only; no all-active-loans listing test identified | Pending | Pending: manager all-active list not established; overdue list is not equivalent. |
| UR-LN-05; borrower request UR missing | SR-LN-08–09, SR-LN-11 | AC-LN-08–09, AC-LN-11 | UC-06, UC-10 | LN-05, LN-06, LN-07 | LoanService return operations, LoanController, optimistic locking, equipment availability | LoanReturnServiceTest; LoanReturnIT; LoanControllerTest; LoanTest; LoanAuthorizationMatrixTest | [#34](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/34), [#35](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/35), [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57) | Verified request/Good-return, invalid cases and selected concurrency; UC-06 explicit borrower UR and UI acceptance pending. |
| UR-LN-05 | SR-LN-10; SR-EQ-29; SR-MT-04 | AC-LN-10; AC-EQ-21–22; AC-MT-05, AC-MT-07 | UC-10 | LN-08 / KAN-30; QA-08 / KAN-81 | Damaged return D1: close loan, create Open maintenance, equipment Maintenance, one transaction | LoanReturnServiceTest; LoanReturnIT; DamagedReturnRollbackIT; MaintenanceRepositoryIT; DamagedReturnMaintenanceIT | [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66) | Verified integrated D1 and 20/20 controlled rollbacks, plus cross-module service scenario; UI/deployed acceptance pending. |
| No matching UR-LN yet (explicit gap in UC table) | SR-LN-12 | AC-LN-12 | UC-07 | LN-09 | WaitingRequest, WaitingRequestService, WaitingRequestController, unique Open-request index | WaitingRequestTest; WaitingRequestServiceTest; WaitingRequestControllerTest; WaitingRequestAuthorizationTest; WaitingRequestIT | [#41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), [#44](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/44) | Verified waiting eligibility, duplicates, own-loan denial and closure on loan creation; no cancel/TTL; explicit UR pending. |
| Plan UR-03; no matching detailed UR-LN yet | SR-LN-13 | AC-LN-13 | UC-05 | LN-10, LN-11 / CHG-01 | LoanService.renewLoan; WaitingRequestRepository; v1 and CHG-01 v2 | LoanRenewalServiceTest; LoanRenewalIT | [#42](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/42), [#53](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/53) | Verified one renewal, eligibility and CHG-01 block with unchanged due date; known concurrency window and simulated approval noted in change log; formal sign-off pending. |
| UR-LN-01, UR-LN-05–06 | SR-LN-14 | AC-LN-04, AC-LN-11–13 | UC-02, UC-05–07, UC-10 | QA-07; QA-08 | Loan/waiting-request authentication, route rules, authenticated identities and error handlers | LoanAuthorizationMatrixTest; LoanAuthorizationTest; WaitingRequestAuthorizationTest; LoanReturnServiceTest; LoanRenewalServiceTest | [#39](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/39), [#41](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/41), [#42](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/42), [#50](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/50), [#53](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/53), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66) | Partial: role/ownership/error cases tested; full direct persisted-state and complete authorization/error reconciliation pending. |
| UR-MT-02 | SR-MT-01–03, SR-MT-05, SR-MT-18, SR-MT-22 | AC-MT-01–04, AC-MT-06, AC-MT-20 | UC-14 | MT-03.4, MT-06 | MaintenanceRecord, MaintenanceService, MaintenanceRepository, MaintenanceController, persistent equipment gateway | MaintenanceRecordTest; MaintenanceRepositoryIT; MaintenanceServiceTest; MaintenanceServiceIT; MaintenanceApiIT | [#24](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/24), [#29](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/29), [#36](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/36), [#45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57) | Verified creation, unavailable/duplicate denial, concurrence and manual creation rollback, validation; UI pending. |
| UR-EQ-10–11; UR-MT-01, UR-MT-06–07 | SR-MT-06–08; SR-EQ-07–10 | AC-MT-08–10 | UC-13 | MT-04, MT-08; KAN-73 / EQ-15 | GET /api/maintenance (equipmentId filter), equipment GET status filter; MaintenanceResponse | MaintenanceRepositoryIT; MaintenanceApiIT; EquipmentControllerTest; EquipmentServiceQueryTest | [#45](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/45), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#64](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/64) | Backend record viewing and inventory filtering evidenced; complete technician assignment-specific view and UI workflow pending. |
| UR-MT-03–04 | SR-MT-09–10, SR-MT-12, SR-MT-18, SR-MT-21 | AC-MT-11–12, AC-MT-14, AC-MT-20 | UC-15 | MT-04, MT-06, MT-08 | MaintenanceRecord lifecycle; MaintenanceService start/update; POST start, PUT update | MaintenanceLifecycleTest; MaintenanceLifecycleServiceTest; MaintenanceLifecycleIT; MaintenanceApiIT | [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#64](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/64) | Verified selected transition, note/description and validation cases via domain/service/API/persistence tests; UI pending. |
| UR-MT-05 | SR-MT-11, SR-MT-13, SR-MT-22; SR-EQ-30 | AC-MT-13, AC-MT-15; AC-EQ-23–24 | UC-16 | MT-07, MT-08; QA-08 | D2 transactional readiness confirmation and equipment availability; completion timestamp | MaintenanceLifecycleTest; MaintenanceLifecycleServiceTest; MaintenanceLifecycleIT; MaintenanceRollbackIT; MaintenanceApiIT; DamagedReturnMaintenanceIT | [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66) | Verified tested D2, 10/10 controlled rollback injections and cross-module new loan; no independent manual status endpoint; end-user acceptance pending. |
| UR-OD-01–02 | SR-OD-01–11 | AC-OD-01–08 | UC-12 | MT-05.1, MT-05.2, MT-05; MT-06 | LoanRepository queries, OverdueService, OverdueController, Clock, derived status | OverdueRepositoryIT; OverdueServiceTest; OverdueDetailsTest; OverdueApiIT | [#37](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/37), [#38](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/38), [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57) | Verified due-date/status boundaries, manager-only API, removal after return and no mutation; borrower details limited to ID (SR-OD-07 partial); UI acceptance pending. |


**Explicit documentation and scope gaps:** UC-05/06/07 have no corresponding detailed UR-LN IDs; UC-16 maps only SR-EQ-30 in the use-case document but also relates to SR-MT-11/13/22. UR-EQ-09 is covered here through inventory viewing even though it is not explicitly listed in UC-01. No new requirement IDs are invented. The loan read endpoints, borrower-facing limit view and detailed borrower profile are not evidenced as complete; module owners must confirm scope before any final acceptance claim.

### 6.2 Historical Plan-ID Crosswalk

The following is the original Week 2/3 functional traceability table, retained for historical plan identifiers and earlier Jira/PR mappings. Its statuses describe the earlier evidence baseline, **not current statuses**; use Section 6.1 and E-30 onward for the latest inspected implementation and verification evidence.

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

This historical functional implementation table preserves the 2026-12-18 baseline and incorporates the verified Week 2 updates. PR #45 persistent JPA equipment and manual maintenance integration and PR #41 waiting requests were reverified through the QA-08 local full regression. PR #48 equipment details update was subsequently merged at a516d42 after concurrency-related review corrections. Complete workflow acceptance and release verification remain pending.


### 6.3 Cross-module acceptance, change and supporting delivery

| Scenario / work | Requirement / evidence links | Verification / remaining limitation |
|---|---|---|
| SC-01 / AT-01 integrated damaged-return lifecycle | SR-LN-10; SR-EQ-29/30; SR-MT-04/11/22; NFR-05; E-30, E-31; [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66) | DamagedReturnMaintenanceIT passed: original loan, damaged return, automatic maintenance, competing loan rejection, readiness and second loan. Service-layer only; deployed UI/demo pending. |
| CHG-01 / SC-04 renewal regression | SR-LN-13; AC-LN-13; plan SR-16; [change log](../change-log.md); E-26, E-27; [#42](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/42), [#53](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/53) | V1 and V2 tested; waiting-request block preserves due date; simulated approval, external/instructor sign-off pending; LN-11 not strict TDD. |
| CHG-02 deletion rule change | SR-EQ-21/25; AC-EQ-15; [change log](../change-log.md); E-28, E-32; [#51](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/51), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#58](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/58) | Verified role/Available/no-history restriction, red-green trail and persisted records. |
| CHG-03 ID and category decisions | SR-EQ-03/26; AC-EQ-17; [change log](../change-log.md); E-33; [#61](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/61), [#62](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/62) | Manager-entered trimmed ID ≤64; free-text nonblank category ≤100; boundary and API validation tests passed; documentation merged. |
| DOC-02 / KAN-80 setup, restore and rollback | [setup and recovery](setup-and-recovery.md); E-21, E-22, E-38; [#47](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/47), [#49](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/49), [#65](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/65) | Practical isolated V1–V6 restoration and five-table fingerprints verified; unexpected shutdown recovery, image rollback/redeployment verified. Independent setup, standalone smoke script and final release verification pending. |
| Test deployment / CI smoke | [test deployment](test-deployment.md); E-14, E-20, E-30, E-41; [#40](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/40), [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67) | Historical CI #163 health, five-table schema, smoke and image build passed. Post-merge main Backend CI #172 and #175 succeeded (E-41); final release verification pending. |
| TDD evidence | [equipment red/green evidence](tdd-evidence-equipment.md), [authentication TDD](authentication-and-authorization.md), [fault injection](fault-injection-fi-01.md); [maintenance and overdue TDD evidence](tdd-evidence-maintenance-overdue.md); E-12, E-15, E-32, E-42 | Historical red/green records identified; PR #68 documentation merged at `e1044f4`. Full team TDD index and tag audit remain pending. |

## 7. Pull Request and Evidence Index

E-01–E-29 are preserved historical evidence entries. Their status wording reflects the date of collection. New evidence entries below supersede outdated pending statements only within their verified scope.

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

### 7.1 Week 4 Integrated Evidence Index

| Evidence ID | Evidence / source | Related requirement / work | PR / revision | Evidence status |
|---|---|---|---|---|
| E-30 | [Backend CI #163](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52545452222); Maven test and JaCoCo artifact; [measurements](nfr-measurements.md) §9 | Integrated regression; QA-08; SR-17/18; NFR-01/02/04/05; DEV-02/03 | main `256994f`; [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66), [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67) | 484 passed (363 + 121), 0 failures/errors/skips; Docker/smoke passed as documented; coverage figures §5. Artifact retention 14 days; preserve downloaded evidence. |
| E-31 | [Maintenance and overdue implementation](../design/maintenance-overdue-implementation.md); DamagedReturnRollbackIT, MaintenanceRollbackIT, DamagedReturnMaintenanceIT | D1, D2, LN-08, MT-04–08, SC-01/AT-01; NFR-05 | [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57); merge `256994f`; [#54](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/54) merged at `fa386ed` | Integrated code at measured baseline; 30 controlled rollbacks and integrated lifecycle passed. PR #68 maintenance documentation update is merged at `e1044f4`; see E-42. Original regression measurements remain attributed to their measured baseline. |
| E-32 | [Equipment TDD evidence](tdd-evidence-equipment.md); [change log](../change-log.md) CHG-02 | EQ-13, EQ-15; SR-EQ-21/25; D3; CHG-02 | [#51](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/51), [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55), [#58](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/58), [#59](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/59); #59 merge `ce4e653` | Documented three Red–Green cases; CI #163 matching class tests passed; all six named equipment TDD tags exist in supplied local tag list; tag targets and run results not independently replayed. |
| E-33 | [Change log](../change-log.md) CHG-03; field-length and API validation tests; requirements updates | KAN-79, KAN-78, SR-EQ-03/26, AC-EQ-17 | [#61](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/61), [#62](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/62); #62 merge `b088788` | Implemented and documented; boundary tests in CI #163; free-text typo limitation. |
| E-34 | [Development and quality policies](development-and-quality-policies.md) §6; active ruleset screenshot and reviewer confirmations in PR #67 | DEV-01–04, KAN-42, KAN-82 / QA-10 | [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67); merge `bf6f242`; latest review commit `85d61e0` | Merged; branch protection effective 2026-12-29, expanded coverage confirmed; workflow path filters removed; historical gaps explicit. |
| E-35 | [NFR measurements](nfr-measurements.md) §9; PR #66 approval/check screenshot | QA-08 / KAN-81, NFR-01–05 | [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66); merge `8e5d642`; branch sync `45b14d2` | Merged; 2 approvals, 4 successful PR checks after AI-use log conflict resolution; NFR limitations retained. |
| E-36 | [CI #131](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/51358249626); PR #67 blocked until approval and PR #66 docs-only check execution | DEV-01/02 | [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66) | Historical failed build and required-check/approval enforcement recorded; docs-only check deadlock corrected. |
| E-37 | [Secret Scan #1](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52565966664); `.github/workflows/secret-scan.yml` | DEV-04 | [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67); scanner initial commit `c7067ae` | 249 commits scanned, zero detected secrets in initial run; workflow merged; post-merge Secret Scan #10 and #13 succeeded (E-41), but their detailed counters were not inspected. Full synthetic-data review pending. |
| E-38 | [Setup and recovery](setup-and-recovery.md) §§12–16 | DOC-02 / KAN-80 | [#65](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/65); merge `9c99a2b` | Verified isolated restoration of all five populated tables and V1–V6 fingerprints; rollback `baeb739` 9.08 s; redeploy `74efc9d` 8.95 s; health and DB integrity preserved. Independent setup and final release pending. |
| E-39 | [Use-case diagram](../diagrams/use-case-diagram.md); [SRS and module requirements](../requirements/system-requirements.md) | DOC-01, QA-09, UC-13/15, detailed UR/SR/AC | [#62](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/62), [#64](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/64); #64 merge `08ee6cf` | Current snapshot includes revised mappings; missing explicit URs and other gaps listed in §6.1. |
| E-40 | [AI-use log](../AI_USE_LOG.md) | Responsible AI assistance; QA-08, QA-10, DOC-02; QA-09 | [#65](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/65), [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66), [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67) | Integrated snapshot preserves prior log entries; QA-09 update must append its own entry without deleting previous entries. |
| E-41 | [GitHub Actions — main workflow history](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions?query=branch%3Amain) | DEV-02/04, QA-08 / KAN-81, QA-10 / KAN-82, QA-09 / KAN-83 | PR #67 merge `bf6f242`; PR #66 merge `8e5d642` | Four post-merge main runs passed on 2026-12-31: Backend CI #172 and Secret Scan #10 on `bf6f242`; Backend CI #175 and Secret Scan #13 on `8e5d642`. Screenshots and Secret Scan run summaries confirm statuses, revisions, dates and durations; detailed report counters were not inspected. |
| E-42 | [Maintenance entity design](../design/maintenance-entity-design.md); [Maintenance and overdue implementation](../design/maintenance-overdue-implementation.md); [Maintenance and overdue TDD evidence](tdd-evidence-maintenance-overdue.md) | Maintenance, Overdue, TDD, QA-09 | [PR #68](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/68); merge `e1044f4` | Documentation-only update merged on 2026-12-31; three local TDD cycles documented per PR description; branch Backend CI #178 and Secret Scan #16 passed. Historical regression and coverage figures retain their original measurement baseline. Final release verification remains pending. |

**Post-merge main workflow evidence (31 December 2026, supplied filtered Actions screenshot):**

| Main revision | Workflow | Run | Status | Duration |
|---|---|---:|---|---|
| `bf6f242` (PR #67) | Backend CI | #172 | Success | 1m 56s |
| `bf6f242` (PR #67) | Secret Scan | [#10](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52958393765) | Success | 27s |
| `8e5d642` (PR #66) | Backend CI | #175 | Success | 2m 21s |
| `8e5d642` (PR #66) | Secret Scan | [#13](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52959200704) | Success | 18s |

Source: [main-filtered Actions history](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions?query=branch%3Amain). The individual Secret Scan run summaries are linked above. Backend CI run numbers are retained as recorded in the supplied Actions history. This verifies the new CI trigger and secret-scanning workflow on main, including a documentation-only merge. It does not supply fresh detailed JaCoCo counters, scan counters or a final tagged release result.

### 7.2 Confirmed first-parent main merge history and TDD tag inventory

The supplied first-parent log confirms the following previously pending or newly integrated evidence. Historical entries remain in the earlier index.

| PR | Main merge revision | Work |
|---|---|---|
| [#54](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/54) | `fa386ed` | LN-08 damaged return |
| [#55](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/55) | `6d7e77f` | KAN-73 equipment REST API |
| [#56](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/56) | `baeb739` | QA-09 Week 3 evidence refresh |
| [#58](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/58) | `7662858` | CHG-02 change log |
| [#59](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/59) | `ce4e653` | Equipment TDD evidence |
| [#60](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/60) | `d6b0bdd` | KAN-73 AI-use log |
| [#61](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/61) | `c791409` | KAN-79 equipment field validation |
| [#63](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/63) | `74efc9d` | KAN-79 AI-use log |
| [#64](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/64) | `08ee6cf` | Maintenance use-case mapping |
| [#57](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/57) | `256994f` | Maintenance status lifecycle and integrated regression |
| [#62](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/62) | `b088788` | KAN-78 equipment documentation closure |
| [#65](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/65) | `9c99a2b` | DOC-02 final recovery verification |
| [#67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67) | `bf6f242` | DEV-01–04 policy evidence and secret scanning |
| [#66](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/66) | `8e5d642` | QA-08 final NFR verification |
| [#68](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/68) | `e1044f4` | Final Maintenance and Overdue documentation and TDD evidence |

Supplied local tag names (existence only, not a replay of their target commits/tests): `tdd/EQ-13-delete-auth-red`, `tdd/EQ-13-delete-auth-green`, `tdd/EQ-13-delete-available-red`, `tdd/EQ-13-delete-available-green`, `tdd/EQ-15-create-api-red`, `tdd/EQ-15-create-api-green`, `tdd/LN-04-red`, `tdd/LN-04-green`, `tdd/LN-04-refactor`. Nine listed tags are not nine TDD cycles. Other TDD evidence remains in the relevant documents; a complete team TDD audit is not yet claimed.

### 7.3 Release and final evidence checkpoint

| Evidence item | Current state |
|---|---|
| Inspected main revision | `8e5d642` — archive and supplied merge history |
| Latest measured detailed test/coverage report | Backend CI #163 at `256994f` (E-30); not attributed to later revisions |
| PR #66 checks | 4 successful, two approvals at branch merge `45b14d2`; observed GitHub screenshot |
| Recorded post-merge main Backend CI and Secret Scan for PRs #67 and #66 | PASS: #175 and #13 at `8e5d642`; previous main #172 and #10 at `bf6f242` also passed. See E-41. Detailed report counters remain attributed to their original runs. |
| Backend-source diff between measured and inspected baselines | Confirmed: no changes under `backend/`; modified `.github/workflows/ci.yml` and added `.github/workflows/secret-scan.yml` only within the queried paths. |
| Week 4 Jira board statuses and remaining mappings | KAN-80, KAN-81, KAN-82 Done; KAN-83 In Progress; KAN-84 Backlog; KAN-30 Done. Other card statuses/mappings not visible remain unconfirmed. |
| PR #68 and subsequent work | PR #68 merged at `e1044f4`; branch Backend CI #178 and Secret Scan #16 succeeded. Documentation evidence recorded in E-42. Final main release checks remain pending. |
| Final integrated release tag, revision and release link | Pending — supplied local tag listing contains only nine TDD tags, no release tag; remote release verification still needed |
| Final independent acceptance/demo and stakeholder approval | Pending actual results/sign-off |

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

| Item | Required action / limitation |
|---|---|
| SR-17 / NFR-04 | Complete authorization matrix reconciliation and DB-state checks across denied operations; distinguish unimplemented routes from allowed operations. |
| SR-18 | Complete seeded-user/password-storage and consistent validation/authorization/conflict error-path verification. |
| NFR-01 / NFR-02 | Retain measured passing scoped results; deployed HTTP performance and same-item concurrency remain unverified. |
| NFR-03 | Conduct independent usability evaluation (at least four non-team participants, five tasks, ≥80% unassisted within three minutes). |
| NFR-05 | Retain 30/30 passing D1/D2 controlled rollback experiments; no universal failure guarantee; release validation pending. |
| Functional and UI acceptance | Confirm SR-LN-06/07 listing scope, borrower limit display (UR-LN-02), borrower profile details (SR-OD-07), missing UC-05/06/07 UR mappings, and remaining UI acceptance. Obtain module-owner review. |
| DEV-01 | Preserve active ruleset evidence; attach the pre-activation screenshot if provided, audit historical PR-review compliance. |
| DEV-02 / DEV-04 | Post-merge main Backend CI #172/#175 and Secret Scan #10/#13 recorded (E-41); complete synthetic-data review and confirm final release checks. |
| DEV-03 | Retain confirmed expanded 12-class scope and report final release coverage without changing scope. |
| DOC-02 | Independent setup and standalone smoke-script verification; final integrated release verification. |
| QA-09 / Jira | Confirm remaining Jira statuses and exact mappings (Week 4 cards recorded above), reviewer approvals, and completion against project plan; do not infer Done from PR merge. |
| Release / acceptance | Confirm final revision/tag and release evidence, complete demo/acceptance and formal proposed-threshold validation. |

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

The original review notes below are historical snapshots. Later evidence supersedes earlier pending statements only for the explicitly verified scope.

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


### Week 4 Evidence Refresh — 2026-12-31

- Inspected archive at main `8e5d642` and the supplied main merge history; PR #65 (`9c99a2b`), #67 (`bf6f242`) and #66 (`8e5d642`) integrated.
- Preserved original E-01–E-29 and historical plan-ID mappings. Added E-30–E-42 and detailed UR/SR/AC-to-code/test/evidence mapping across all four modules.
- Reconciled archived CI #163 test counts, QA-08 scoped measurements, DEV-03 confirmed coverage and DOC-02 verified recovery; no new test execution is claimed.
- Identified explicit requirements/acceptance gaps, kept pending verification separate from implementation and review status.
- PR #66 merge-conflict resolution preserved all AI-use log entries and passed four checks; PR #67 required approval was satisfied before merge.
- Week 4 Jira board statuses confirmed for KAN-80–84, plus KAN-30. Post-merge main runs were green (Backend CI #172/#175; Secret Scan #10/#13); PR #68 branch checks were green and the PR merged at `e1044f4`. Selin approved the initial PR #69 revision with minor non-blocking notes. This follow-up addresses those notes; updated CI and approval status must be confirmed before merging. Final release/tag evidence remains pending. The inspected and measured revisions have identical backend trees according to the supplied Git diff; CI workflows changed. This draft must not be labelled final release acceptance until the relevant evidence is obtained.
