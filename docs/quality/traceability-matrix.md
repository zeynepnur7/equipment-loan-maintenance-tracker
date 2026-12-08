# Requirements Traceability Matrix (QA-09)

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** QA-09 — Traceability Matrix and Evidence Index  
**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Status:** In Progress  
**Last Updated:** 2026-12-08

## 1. Purpose

This document maintains traceability between project requirements, Jira work items, design elements, tests, pull requests, and releases.

It provides evidence that requirements are addressed by the corresponding design, implementation, and verification activities.

The matrix is a living document and will be updated as team members deliver their work and additional evidence becomes available.

## 2. Traceability Matrix

| **Requirement ID** | **Jira Card** | **Design Element** | **Test / Test ID** | **Pull Request** | **Release** |
|---|---|---|---|---|---|
| SR-17 | QA-07 | Authorization filter and role-based authorization | Authorization matrix test suite — test ID to be confirmed | Pending | Pending |
| SR-18 | Authentication work — Pending confirmation | Authentication service and password-hash handling | Authentication and error-handling integration tests — Pending | Pending | Pending |
| NFR-01 | QA-08 | Loan-creation API and service layer | Performance measurement — Pending | Pending | Pending |
| NFR-02 | QA-08 | Database concurrency protection and loan-creation operation | Concurrent integration tests — Pending | Pending | Pending |
| NFR-03 | QA-08 | User interface and main workflow screens — Pending confirmation | Usability measurements — Pending | Pending | Pending |
| NFR-04 | QA-07 | Authorization and security components | Authorization matrix tests — Pending | Pending | Pending |
| NFR-05 | QA-08 | Transactional handling of automatic loan and maintenance transitions | Fault-injection and atomicity tests — Pending | Pending | Pending |

## 3. Development and Quality Requirements

| **Requirement ID** | **Jira Card** | **Design / Process Element** | **Verification / Evidence** | **Pull Request** | **Release** |
|---|---|---|---|---|---|
| DEV-01 | Pending | Branch and pull-request review policy | Repository settings and pull-request history showing independent approval | Pending | Pending |
| DEV-02 | CI-01 — Set Up GitHub Actions Backend Pipeline | GitHub Actions CI pipeline | Successful build and test runs; CI workflow and run history | PR #16 | Pending |
| DEV-03 | QA-04 — Coverage work, card to be confirmed | JaCoCo coverage configuration and defined core business-logic scope | Core business-logic line coverage report (minimum 80%) — Pending | Pending | Pending |
| DEV-04 | Pending | Secrets protection and synthetic-data policy | Secret-scan CI results and repository/configuration review — Pending | Pending | Pending |

## 4. Additional Traceability References

The following related requirements are also relevant to the verification of the NFRs:

| **Related Requirement** | **Relationship** |
|---|---|
| SR-05 | Related to NFR-02 — concurrency integrity |
| SR-09 | Related to NFR-05 — atomic damaged-return transition |
| SR-11 | Related to NFR-05 — atomic maintenance-completion transition |

## 5. Update Policy

- Add every project requirement to the matrix.
- Link each requirement to its relevant Jira card or cards.
- Record the corresponding design element and test identifier.
- Add the pull request number once the implementation or documentation change is submitted.
- Add the release identifier only after the relevant work is included in a release.
- Keep unavailable or unverified information marked as **Pending**.
- Update the matrix whenever a team member delivers relevant work.
- Verify Jira identifiers, test IDs, PR numbers, and release references before changing their status from Pending.
- Do not treat a merged pull request as evidence that a release has been published.

## 6. Evidence Status

The matrix is a living project document.

- **Confirmed:** A traceability link supported by an identified project artifact or record.
- **Pending:** The relevant work, identifier, or evidence has not yet been confirmed.
- **Pending confirmation:** A possible link has been identified but still requires verification.

Pending entries do not indicate completed work; they identify traceability links that still need confirmation or evidence.

**Current status:** The CI pipeline has been merged through PR #16. Other implementation, test, and release links will be updated as the corresponding work is delivered and verified.

**Document status:** In Progress — maintained by the Integration and Quality Lead.
