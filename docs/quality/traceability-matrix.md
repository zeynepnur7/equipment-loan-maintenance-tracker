# Requirements Traceability Matrix (QA-09)

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** QA-09 — Traceability Matrix and Evidence Index  
**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Status:** In Progress  
**Last Updated:** 2026-12-08

## 1. Purpose

This document maintains traceability between project requirements, Jira work items, design elements, tests, pull requests, and releases.

It provides evidence that requirements are addressed by the corresponding design, implementation, and verification activities.

## 2. Traceability Matrix

| Requirement ID | Jira Card | Design Element | Test / Test ID | Pull Request | Release |
|---|---|---|---|---|---|
| SR-17 | QA-07 | Authorization filter and role-based authorization | Authorization matrix tests (TDD-05) | Pending | Pending |
| SR-18 | Relevant authentication work — Pending confirmation | Authentication service and password-hash handling | Authentication tests — Pending | Pending | Pending |
| NFR-01 | QA-08 | API and service layer | Performance measurement — Pending | Pending | Pending |
| NFR-02 | QA-08 | Pending | NFR measurement — Pending | Pending | Pending |
| NFR-03 | QA-08 | Pending | NFR measurement — Pending | Pending | Pending |
| NFR-04 | QA-07 / QA-08 | Authorization and security components | Authorization and security tests — Pending | Pending | Pending |
| NFR-05 | QA-08 | Pending | NFR measurement — Pending | Pending | Pending |

## 3. Development and Quality Requirements

| Requirement ID | Jira Card | Design / Process Element | Verification / Evidence | Pull Request | Release |
|---|---|---|---|---|---|
| DEV-01 | Pending | Branch and pull-request review policy | Independent PR approval | Pending | Pending |
| DEV-02 | QA-02 / CI work | GitHub Actions CI pipeline | Successful build and test runs | PR #16 | Pending |
| DEV-03 | QA-04 / coverage work — confirm card | JaCoCo coverage configuration | Core business-logic coverage report | Pending | Pending |
| DEV-04 | Pending | Secrets and synthetic-data policy | Repository and configuration review | Pending | Pending |

## 4. Update Policy

- Add every project requirement to the matrix.
- Link each requirement to its relevant Jira card or cards.
- Record the corresponding design element and test identifier.
- Add the pull request number once the implementation or documentation change is submitted.
- Add the release identifier only after the relevant work is included in a release.
- Keep unavailable information marked as **Pending**.
- Update the matrix whenever a team member delivers relevant work.

## 5. Evidence Status

The matrix is a living project document. Pending entries do not indicate completed work; they identify traceability links that still need confirmation or evidence.
