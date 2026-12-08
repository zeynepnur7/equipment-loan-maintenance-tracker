# Requirements Traceability Matrix (QA-09)

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** QA-09 — Traceability Matrix and Evidence Index  
**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Status:** In Progress  
**Last Updated:** 2026-12-08  
**Source:** SRS Requirements Register v0.1 and Project Plan v2.0 DRAFT

## 1. Purpose

This document maintains traceability between project requirements, Jira work items, design elements, tests, pull requests, and releases.

It provides an overview of how requirements are addressed through design, implementation, and verification activities. It also identifies missing links and evidence that must be added as the project progresses.

This is a living document and must be updated whenever a team member delivers relevant work.

## 2. Traceability Matrix

| Requirement ID | Jira Card | Design Element | Test / Verification | Pull Request | Release |
|---|---|---|---|---|---|
| SR-17 | QA-07 — Authorization Matrix Tests | Authorization filter; role-based authorization; authorization matrix | Authorization matrix test suite (TDD-05); verify HTTP 403 and no data changes for denied operations | Pending | Pending |
| SR-18 | Authentication and error-handling work — Jira card to be confirmed | Authentication service; seeded user accounts; password hashing; common error handling | Authentication integration tests; password-storage checks; validation, authorization, and conflict error-response tests | Pending | Pending |
| NFR-01 | QA-08 — NFR Measurement Plan | Loan-creation API; service layer; database | Performance test: 95th-percentile response time ≤ 500 ms under specified conditions | Pending | Pending |
| NFR-02 | Loan concurrency work — Jira card to be confirmed | Loan-creation service; database concurrency protection | Concurrent integration test: 20 simultaneous requests, repeated 10 times; exactly one successful loan and zero duplicates | Pending | Pending |
| NFR-03 | QA-08 — NFR Measurement Plan | User interface; main user workflows | Usability test: at least four non-team participants; at least 80% of tasks completed without help within three minutes | Pending | Pending |
| NFR-04 | QA-07 — Authorization Matrix Tests / QA-08 — NFR Measurement Plan | Authorization filter; role-based authorization components | Automated authorization tests: 100% of denied operations return HTTP 403 and make no data changes | Pending | Pending |
| NFR-05 | QA-08 — NFR Measurement Plan; fault-injection work — Jira card to be confirmed | Database transactions; damaged-return workflow (D1); maintenance-readiness workflow (D2) | Controlled fault-injection tests: 20 injected failures; zero invalid partial states | Pending | Pending |
| DEV-01 | Repository and pull-request workflow — Jira card to be confirmed | Branching strategy; pull-request review policy | Verify independent approval by a member other than the PR author before merge | Existing PR history — individual PR references to be recorded | Pending |
| DEV-02 | QA-02 / CI-01 — Set Up GitHub Actions Backend Pipeline | GitHub Actions workflow; Maven build; automated tests; PostgreSQL test service; JaCoCo reporting | Successful CI runs on pull requests and main; test results and coverage artifacts | PR #16 | Pending |
| DEV-03 | QA-04 / coverage work — exact Jira card to be confirmed | JaCoCo configuration; core business-logic coverage scope | Coverage report showing at least 80% line coverage for the defined core business-logic scope | Pending | Pending |
| DEV-04 | Security and repository-quality work — Jira card to be confirmed | Secrets-management practices; synthetic test data; example configuration; secret-scanning CI check | Secret-scan results and repository/configuration review | Pending | Pending |

## 3. Non-Functional Requirement Measurement Conditions

The following measurement conditions are taken from the SRS Requirements Register and Project Plan §6.3. Actual results must be recorded only after the measurements have been performed.

| Requirement | Measurement Conditions | Expected Evidence |
|---|---|---|
| NFR-01 | 1,000 equipment records, 200 loans, 20 concurrent users, CI/Docker environment; execute the load script three times | Load-test report showing response-time results and the 95th percentile |
| NFR-02 | 20 simultaneous loan requests for one Available equipment item; repeat 10 times | Integration-test results and database evidence showing exactly one active loan per run |
| NFR-03 | At least four non-team participants; five specified usability tasks; measure completion time and assistance | Usability test records, task-completion results, and completion times |
| NFR-04 | Run the complete authorization matrix test suite on every CI build; inspect database state before and after denied operations | CI test results showing HTTP 403 responses and no data changes |
| NFR-05 | Inject failures between the steps of SR-09 and SR-11; perform 20 injected-failure tests in the test environment | Fault-injection test results and database evidence showing no invalid partial states |

## 4. Development and Quality Evidence

| Requirement | Evidence to Maintain | Current Status |
|---|---|---|
| DEV-01 | Pull-request history showing independent review and approval | Ongoing; record individual PR references |
| DEV-02 | GitHub Actions workflow, successful build and test runs, and uploaded test/coverage artifacts | PR #16 merged; successful PR and main workflow runs observed |
| DEV-03 | JaCoCo report with defined coverage scope and exclusions | Pending |
| DEV-04 | Secret-scanning results and confirmation that committed test data is synthetic | Pending |

## 5. Open Traceability Items

The following links require confirmation or additional work:

1. Confirm the Jira cards responsible for SR-18 authentication and error handling.
2. Confirm the Jira card for NFR-02 concurrency implementation and tests.
3. Confirm the exact Jira card for DEV-03 coverage configuration.
4. Confirm the Jira card and evidence for DEV-04 secret scanning and synthetic-data practices.
5. Record individual PR numbers for SR-17, SR-18, NFRs, and DEV requirements as the work is submitted.
6. Add test identifiers when the corresponding test cases are created.
7. Add release identifiers only after the relevant work is included in a release.
8. Record actual NFR measurement results after the scheduled measurements are completed.

## 6. Update Policy

- Maintain a traceability entry for every requirement in the SRS Requirements Register.
- Link each requirement to its relevant Jira card or cards.
- Record the relevant design element and test identifier.
- Add the pull request number when implementation or documentation changes are submitted.
- Record the release identifier only after the relevant work is included in a release.
- Keep unavailable information explicitly marked as **Pending**.
- Do not report test results or performance measurements that have not been performed.
- Update the matrix whenever a team member delivers relevant work or an approved requirement changes.
- Record changes with their reason, affected requirements, impact, approval, and implementation status.

## 7. Scope and Document Status

This initial matrix covers the 11 requirements documented in the current Member 4 SRS Requirements Register:

- System requirements: SR-17 and SR-18.
- Non-functional requirements: NFR-01 to NFR-05.
- Development and quality-process requirements: DEV-01 to DEV-04.

The other team members' user and module-specific system requirements must also be linked as the complete project SRS is consolidated. Their exact requirement IDs and Jira mappings should be added from the approved requirements register rather than inferred.

**Document status:** In Progress — initial Member 4 requirement traceability documented; additional project-wide links and evidence remain pending.
