# Requirements Traceability Matrix (QA-09)

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** QA-09 — Traceability Matrix and Evidence Index  
**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Status:** In Progress  
**Last Updated:** 2026-12-08  
**Source:** Consolidated System Requirements, User Requirements, NFRs, and Project Plan v2.0 DRAFT

## 1. Purpose

This document maintains traceability between project requirements, Jira work items, design elements, tests, pull requests, and releases.

It provides evidence that requirements are addressed through design, implementation, and verification activities. It also identifies missing traceability links and evidence that must be added as the project progresses.

This is a living document and must be updated whenever a team member delivers relevant work.

## 2. Traceability Status Definitions

| Status | Meaning |
|---|---|
| Confirmed | Supported by an existing project document or verified GitHub record |
| Pending | Information or evidence has not yet been confirmed |
| In Progress | Work has started but is not yet complete |
| Not Applicable | The field does not apply to the requirement |

**Important:** A merged documentation PR confirms that the documentation was incorporated into the repository. It does not prove that the corresponding functionality has been implemented or tested.

## 3. Equipment Management — System Requirements

**Source:** `docs/requirements/system-requirements.md`  
**Related user requirements:** UR-EQ-01 to UR-EQ-12

| Requirement ID | Related User Requirement | Jira Card | Design Element | Test / Verification | Pull Request | Release |
|---|---|---|---|---|---|---|
| SR-EQ-01 | UR-EQ-04 | Pending | Equipment creation and authorization | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-02 | UR-EQ-04 | Pending | Equipment required-field validation | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-03 | UR-EQ-04 | Pending | Equipment ID generation and uniqueness | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-04 | UR-EQ-04 | Pending | Equipment creation and default status | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-05 | UR-EQ-04 | Pending | Equipment ID uniqueness validation | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-06 | UR-EQ-04 | Pending | Equipment input validation | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-07 | UR-EQ-05 | Pending | Equipment listing and access control | Pending | Pending | Pending |
| SR-EQ-08 | UR-EQ-02, UR-EQ-05 | Pending | Equipment details view | Pending | Pending | Pending |
| SR-EQ-09 | UR-EQ-01 | Pending | Equipment search | Pending | Pending | Pending |
| SR-EQ-10 | UR-EQ-03, UR-EQ-09 | Pending | Equipment status filtering | Pending | Pending | Pending |
| SR-EQ-11 | UR-EQ-01, UR-EQ-09 | Pending | Equipment category filtering | Pending | Pending | Pending |
| SR-EQ-12 | UR-EQ-01, UR-EQ-02, UR-EQ-03 | Pending | Borrower equipment view | Pending | Pending | Pending |
| SR-EQ-13 | UR-EQ-06 | Pending | Equipment update operations | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-14 | UR-EQ-06 | Pending | Equipment update validation | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-15 | UR-EQ-06 | Pending | Equipment update validation | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-16 | UR-EQ-06 | Pending | Equipment modification timestamp | Pending | Pending | Pending |
| SR-EQ-17 | UR-EQ-07, UR-EQ-08 | Pending | Equipment retirement authorization and status rules | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-18 | UR-EQ-07, UR-EQ-08 | Pending | Equipment retirement validation | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-19 | UR-EQ-08 | Pending | Equipment borrowing eligibility | Pending | Pending | Pending |
| SR-EQ-20 | UR-EQ-07, UR-EQ-08 | Pending | Equipment status transition rules | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-21 | UR-EQ-04, UR-EQ-06, UR-EQ-07, UR-EQ-08, UR-MT-02, UR-MT-05 | QA-07 — authorization work | Authorization matrix and access control | Authorization matrix tests — test ID pending confirmation | Pending | Pending |
| SR-EQ-22 | Relevant equipment operations | Pending | Validation and authorization error handling | Pending | Pending | Pending |
| SR-EQ-23 | UR-EQ-03, UR-EQ-09 | Pending | Equipment status model | Pending | PR #7 — equipment documentation alignment | Pending |
| SR-EQ-24 | UR-EQ-04, UR-EQ-06 | Pending | Serial number uniqueness validation | Pending | Pending | Pending |
| SR-EQ-25 | UR-EQ-05, UR-EQ-08 | Pending | Equipment deletion and history protection | Pending | Pending | Pending |
| SR-EQ-26 | UR-EQ-04, UR-EQ-06 | Pending | Equipment category validation | Pending | Pending | Pending |
| SR-EQ-27 | UR-EQ-07, UR-MT-06 | KAN-21 / KAN-22 — maintenance and overdue rules/criteria; exact mapping pending | Equipment retirement and maintenance record closure | Pending | Pending | Pending |
| SR-EQ-28 | UR-EQ-05, UR-EQ-08 | Pending | Equipment record retention | Pending | Pending | Pending |
| SR-EQ-29 | UR-LN-05, UR-MT-02 | Pending | Damaged return, loan closure, and automatic maintenance creation | Pending | Pending | Pending |
| SR-EQ-30 | UR-MT-05 | KAN-18 — maintenance workflow; exact implementation mapping pending | Maintenance completion and equipment availability transition | Pending | PR #14 — maintenance workflow traceability (documentation) | Pending |

## 4. Loan & Return Management — System Requirements

**Source:** `docs/requirements/system-requirements.md`  
**Related user requirements:** UR-LN-01 to UR-LN-06

| Requirement ID | Related User Requirement | Jira Card | Design Element | Test / Verification | Pull Request | Release |
|---|---|---|---|---|---|---|
| SR-LN-01 | UR-LN-01 | LN-01 — exact Jira mapping pending | Loan creation and role authorization | Pending | PR #1 — LN-01 (details to confirm) | Pending |
| SR-LN-02 | UR-LN-01 | LN-01 — exact Jira mapping pending | Loan creation and equipment status transaction | Pending | PR #1 — LN-01 (details to confirm) | Pending |
| SR-LN-03 | UR-LN-01, UR-LN-06 | Pending | Equipment availability and concurrent loan validation | Concurrency test — NFR-02 | Pending | Pending |
| SR-LN-04 | UR-LN-02, UR-LN-06 | Pending | Borrower loan-limit validation | Pending | Pending | Pending |
| SR-LN-05 | UR-LN-02 | Pending | Loan due-date validation | Pending | Pending | Pending |
| SR-LN-06 | UR-LN-03 | Pending | Borrower loan history and access control | Pending | Pending | Pending |
| SR-LN-07 | UR-LN-04 | Pending | Laboratory Manager loan listing | Pending | Pending | Pending |
| SR-LN-08 | UR-LN-05 | LN-02 — exact Jira mapping pending | Return request and confirmation workflow | Pending | PR #4 — LN-02 (details to confirm) | Pending |
| SR-LN-09 | UR-LN-05 | LN-02 — exact Jira mapping pending | Good return and equipment availability transition | Pending | PR #4 — LN-02 (details to confirm) | Pending |
| SR-LN-10 | UR-LN-05 | Pending | Damaged return and atomic maintenance creation | NFR-05 atomicity verification | Pending | Pending |
| SR-LN-11 | UR-LN-05 | Pending | Return validation and error handling | Pending | Pending | Pending |
| SR-LN-12 | UR-LN-06 | Pending | Waiting request creation and duplicate prevention | Pending | Pending | Pending |
| SR-LN-13 | UR-LN-02, UR-LN-06 | Pending | Loan renewal and waiting request rules | Pending | Pending | Pending |
| SR-LN-14 | UR-LN-01, UR-LN-03, UR-LN-04, UR-LN-05, UR-LN-06 | QA-07 — authorization work; exact mapping pending | Loan and return authorization matrix | Authorization matrix tests — test ID pending confirmation | Pending | Pending |

## 5. Maintenance Management — System Requirements

**Source:** `docs/requirements/system-requirements.md`  
**Related user requirements:** UR-MT-01 to UR-MT-07

| Requirement ID | Related User Requirement | Jira Card | Design Element | Test / Verification | Pull Request | Release |
|---|---|---|---|---|---|---|
| SR-MT-01 | UR-MT-02 | KAN-20 — system requirements; KAN-21 — business rules | Manual maintenance record creation | Pending | PR #11 — system requirements; PR #12 — business rules | Pending |
| SR-MT-02 | UR-MT-02 | KAN-17 — maintenance attributes | Maintenance ID generation and equipment association | Pending | PR #5 — maintenance attributes | Pending |
| SR-MT-03 | UR-MT-02 | KAN-18 — maintenance workflow | Maintenance record status and origin | Pending | PR #8 — maintenance status values and workflow | Pending |
| SR-MT-04 | UR-MT-02, UR-MT-05 | KAN-20 — system requirements | Damaged return maintenance creation | Pending | PR #11 — system requirements | Pending |
| SR-MT-05 | UR-MT-02 | KAN-20 — system requirements | Atomic maintenance record creation and equipment transition | NFR-05 atomicity verification | PR #11 — system requirements | Pending |
| SR-MT-06 | UR-MT-01 | KAN-19 — user requirements | Maintenance technician maintenance view | Pending | PR #10 — user requirements | Pending |
| SR-MT-07 | UR-MT-06 | KAN-19 — user requirements | Maintenance history view | Pending | PR #10 — user requirements | Pending |
| SR-MT-08 | UR-MT-07 | KAN-19 — user requirements | Equipment under maintenance view | Pending | PR #10 — user requirements | Pending |
| SR-MT-09 | UR-MT-03 | KAN-18 — maintenance workflow | Maintenance status transition: Open to InProgress | Pending | PR #8 — workflow documentation | Pending |
| SR-MT-10 | UR-MT-03, UR-MT-04 | KAN-20 — system requirements | Maintenance record updates | Pending | PR #11 — system requirements | Pending |
| SR-MT-11 | UR-MT-05 | KAN-18 — maintenance workflow | Maintenance completion and equipment availability transition | NFR-05 atomicity verification | PR #14 — workflow traceability documentation | Pending |
| SR-MT-12 | UR-MT-03, UR-MT-05 | KAN-18 — maintenance workflow | Maintenance status transition validation | Pending | PR #8 — workflow documentation | Pending |
| SR-MT-13 | UR-MT-05, UR-MT-06 | KAN-20 — system requirements | Maintenance completion timestamp | Pending | PR #11 — system requirements | Pending |
| SR-MT-14 | UR-MT-06, UR-EQ-07 | KAN-21 — business rules | Equipment retirement rules | Pending | PR #12 — business rules | Pending |
| SR-MT-15 | UR-MT-06, UR-EQ-07 | KAN-21 — business rules | Retirement and maintenance record closure | NFR-05 atomicity verification | PR #12 — business rules | Pending |
| SR-MT-16 | UR-MT-06 | KAN-20 — system requirements | Maintenance history preservation | Pending | PR #11 — system requirements | Pending |
| SR-MT-17 | UR-MT-01, UR-MT-07 | KAN-21 — business rules | Borrowing eligibility for equipment under maintenance | Pending | PR #12 — business rules | Pending |
| SR-MT-18 | UR-MT-02, UR-MT-03 | KAN-22 — acceptance criteria | Maintenance record validation | Pending | PR #15 — acceptance criteria | Pending |
| SR-MT-19 | UR-MT-02, UR-MT-03, UR-MT-05 | QA-07 — authorization work; exact mapping pending | Maintenance authorization rules | Authorization matrix tests — test ID pending confirmation | Pending | Pending |
| SR-MT-20 | UR-MT-02, UR-MT-03, UR-MT-05 | QA-07 — authorization work; exact mapping pending | HTTP 403 handling and data integrity | Authorization matrix tests — test ID pending confirmation | Pending | Pending |
| SR-MT-21 | UR-MT-03, UR-MT-05 | KAN-18 — maintenance workflow | Separate maintenance and equipment status models | Pending | PR #8 and PR #14 — workflow documentation | Pending |
| SR-MT-22 | UR-MT-02, UR-MT-05 | Pending | Atomic maintenance transition handling | NFR-05 fault-injection testing | Pending | Pending |

## 6. Overdue Tracking — System Requirements

**Source:** `docs/requirements/system-requirements.md`  
**Related user requirements:** UR-OD-01 and UR-OD-02

| Requirement ID | Related User Requirement | Jira Card | Design Element | Test / Verification | Pull Request | Release |
|---|---|---|---|---|---|---|
| SR-OD-01 | UR-OD-01 | KAN-20 — system requirements | Overdue identification based on due date and return status | Pending | PR #11 — system requirements | Pending |
| SR-OD-02 | UR-OD-01 | KAN-20 — system requirements | Due-date boundary validation | Pending | PR #11 — system requirements | Pending |
| SR-OD-03 | UR-OD-01 | KAN-20 — system requirements | Returned loan exclusion | Pending | PR #11 — system requirements | Pending |
| SR-OD-04 | UR-OD-01 | KAN-20 — system requirements | Return Requested overdue handling | Pending | PR #11 — system requirements | Pending |
| SR-OD-05 | UR-OD-01 | KAN-21 — business rules | Derived overdue information | Pending | PR #12 — business rules | Pending |
| SR-OD-06 | UR-OD-01 | KAN-20 — system requirements | Laboratory Manager overdue list | Pending | PR #11 — system requirements | Pending |
| SR-OD-07 | UR-OD-02 | KAN-20 — system requirements | Overdue loan details view | Pending | PR #11 — system requirements | Pending |
| SR-OD-08 | UR-OD-01 | KAN-20 — system requirements | Overdue list update after return confirmation | Pending | PR #11 — system requirements | Pending |
| SR-OD-09 | UR-OD-01, UR-OD-02 | QA-07 — authorization work; exact mapping pending | Overdue list authorization | Authorization matrix tests — test ID pending confirmation | Pending | Pending |
| SR-OD-10 | UR-OD-01, UR-OD-02 | QA-07 — authorization work; exact mapping pending | HTTP 403 access control | Authorization matrix tests — test ID pending confirmation | Pending | Pending |
| SR-OD-11 | UR-OD-01 | KAN-21 — business rules | Separation of overdue information and equipment status | Pending | PR #12 — business rules | Pending |

## 7. Non-Functional Requirements

**Source:** `docs/requirements/NFRs.md`

The following requirements have been defined, but their measurements and verification evidence must be added after testing.

| Requirement ID | Requirement | Jira Card | Design / Process Element | Test / Verification | Pull Request | Release |
|---|---|---|---|---|---|---|
| NFR-01 | Performance: 95th-percentile loan creation API response time must be no more than 500 ms. | QA-08 | API and service layer | Performance test: 1,000 equipment records, 200 loan records, 20 concurrent users, CI/Docker environment; script executed three times | Pending | Pending |
| NFR-02 | Concurrency Integrity: exactly one successful loan creation when multiple users attempt to borrow the same available equipment item simultaneously. | QA-08 | Loan creation and concurrency control | 20 simultaneous requests for one available item; repeat 10 times; verify active loan records | Pending | Pending |
| NFR-03 | Usability: at least 80% of tasks completed without assistance within three minutes. | QA-08 | User interface and workflows | At least four non-team participants; five defined tasks; record completion rate and time | Pending | Pending |
| NFR-04 | Authorization Correctness: 100% of operations denied by the authorization matrix return HTTP 403 and make no changes to system data. | QA-07 / QA-08 | Authorization and security components | Automated authorization matrix test suite on every CI build; verify rejected operations do not modify data | Pending | Pending |
| NFR-05 | Atomicity of Automatic Transitions: zero out of 20 injected failures leave an invalid partial state. | QA-08 | Loan, maintenance, equipment status transitions and database transactions | Fault injection between SR-LN-10 and SR-MT-11; 20 injected failures; verify database state after each failure | Pending | Pending |

### 7.1 NFR Measurement Evidence

For each NFR measurement, record:

- Test execution date.
- Test environment and configuration.
- Test data and conditions.
- Actual measured result.
- Pass/fail outcome against the requirement threshold.
- Test report, log, or screenshot location.
- Known limitations or deviations.

No NFR is marked as passed until its required measurement has been performed and the evidence has been recorded.

## 8. Development and Quality Requirements

These requirements track the development and quality processes that support the project.

| Requirement ID | Requirement / Objective | Jira Card | Design / Process Element | Verification / Evidence | Pull Request | Release |
|---|---|---|---|---|---|---|
| DEV-01 | Changes must follow the agreed branch and pull-request review policy. | Pending confirmation | Git branching and independent PR review process | Evidence of independent PR approval | Pending | Pending |
| DEV-02 | The backend must use an automated CI pipeline to build and test changes. | QA-02 / CI work | GitHub Actions backend CI pipeline | Successful CI runs on the feature PR and main branch | PR #16 — merged; checks passed (2/2) | Pending |
| DEV-03 | Core business logic must achieve the agreed 80% line coverage target. | QA-04 — exact card confirmation pending | JaCoCo coverage configuration | Coverage report demonstrating the target | Pending | Pending |
| DEV-04 | The project must follow the agreed secrets and synthetic-data policy. | Pending confirmation | Secrets management and synthetic test data policy | Repository and configuration review | Pending | Pending |

## 9. Confirmed Documentation and Quality Evidence

The following pull requests are visible in the repository's GitHub history.

| PR | Work | Status | Traceability Relevance |
|---|---|---|---|
| #2 | QA-01 — Add initial non-functional requirements | Merged | NFR definition documentation |
| #5 | KAN-17 — Identify Maintenance Attributes | Merged | Maintenance attributes |
| #7 | EQ-02, EQ-04, EQ-05, EQ-06 — Align equipment documentation with plan | Merged | Equipment requirements and documentation |
| #8 | KAN-18 — Define Maintenance Status Values and Workflow | Merged | Maintenance workflow |
| #9 | ARCH-01 — Add application architecture diagram | Merged | Architecture evidence |
| #10 | KAN-19 — Write Maintenance and Overdue User Requirements | Merged | User requirements |
| #11 | KAN-20 — Write Maintenance and Overdue System Requirements | Merged | System requirements |
| #12 | KAN-21 — Define Maintenance and Overdue Business Rules | Merged | Business rules |
| #13 | KAN-38 — Add system use case diagram | Merged | Use case design |
| #14 | KAN-18 — Update Maintenance Workflow Traceability | Merged | Workflow traceability |
| #15 | KAN-22 — Define Maintenance and Overdue Acceptance Criteria | Merged | Acceptance criteria |
| #16 | CI-01 — Set Up GitHub Actions Backend Pipeline | Merged; approved; checks passed (2/2) | CI verification evidence |
| #18 | KAN-40 — Complete Equipment and MaintenanceRecord Attributes in Class Diagram | Merged | Class diagram and attributes |

**Open PR:**

| PR | Work | Status |
|---|---|---|
| #17 | Docs/eq 03 align ur eq 12 and use cases | Open — approved; merge not yet confirmed |

**Note:** Documentation PRs are recorded as documentation evidence only. They must not be treated as proof of completed implementation or successful functional testing.

## 10. Traceability Gaps and Pending Actions

The following items must be completed before QA-09 can be considered fully complete:

1. Confirm the exact Jira card for each requirement or related group of requirements.
2. Confirm the relevant design element for each requirement.
3. Add actual test names and test IDs when test cases are created.
4. Link implementation pull requests when implementation work is submitted.
5. Record test execution evidence and results.
6. Add release identifiers only after the relevant work is included in a release.
7. Confirm the open PR #17 status and update the evidence index if it is merged.
8. Update NFR measurement results after the planned performance, concurrency, usability, authorization, and fault-injection tests.
9. Confirm DEV-01, DEV-03, and DEV-04 evidence.

## 11. Update Policy

- Every system requirement and non-functional requirement must have a corresponding matrix entry.
- Each requirement must be linked to its relevant user requirement or business rule where applicable.
- Link the relevant Jira card or cards once confirmed.
- Record the corresponding design element and test identifier.
- Add the pull request number once the relevant change is submitted.
- Distinguish documentation PRs from implementation PRs.
- Record the release identifier only after the relevant work is included in a release.
- Keep unavailable information marked as **Pending**.
- Do not mark a requirement as verified without test evidence.
- Update the matrix whenever a team member delivers relevant work.

## 12. Completion Criteria

QA-09 can be considered complete when:

- All agreed requirements are represented in the matrix.
- Requirement-to-Jira traceability is established.
- Requirement-to-design traceability is established.
- Requirement-to-test traceability is established.
- Relevant pull requests and releases are linked where available.
- Missing evidence is explicitly identified.
- The matrix has been reviewed and updated with the latest project status.

**Current status:** Initial comprehensive requirements coverage is recorded. Several Jira, design, test, implementation, and release links remain pending confirmation. Therefore, QA-09 remains **In Progress**.
