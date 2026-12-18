# Development and Quality Policies

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** Task 7 — Development and Quality Policies  
**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Status:** In Progress  
**Last Updated:** 2026-12-08

## 1. Purpose

This document defines the development and quality policies that all team members must follow when contributing to the Equipment Loan and Maintenance Tracker.

The policies cover pull request reviews, continuous integration, code coverage, and repository security.

## 2. Development and Quality Policies

### DEV-01 — Pull Request Review Policy

- Every normal feature, bug fix, or code change must be submitted through a pull request.
- The author must not approve their own pull request.
- At least one different team member must review and approve the pull request before it is merged.
- Pull requests must be linked to the relevant Jira work item.
- Reviewers should check requirement alignment, implementation correctness, tests, and maintainability.
- Review feedback must be addressed before merging.

**Verification evidence:** Pull request history showing an independent approval before merge.

### DEV-02 — Continuous Integration Policy

- GitHub Actions must run the automated build and test pipeline on every push and pull request.
- The pipeline must include the required build and automated test steps.
- Failed required checks must prevent merging.
- Packaging and deployment must not proceed when required build or test checks fail.
- CI results must remain accessible through GitHub Actions.

**Verification evidence:** Successful and failed GitHub Actions runs, together with repository branch protection settings.

**Existing implementation:** The Backend CI pipeline was introduced through PR #16, which was merged successfully with passing checks.

### DEV-03 — Code Coverage Policy

- Core business logic must achieve at least 80% line coverage.
- Coverage must be measured using the project's configured coverage tool.
- Coverage reports must be generated as part of the quality verification process.
- Areas below the required threshold must be identified and addressed.
- Coverage results must be retained as evidence.

**Verification evidence:** JaCoCo coverage reports showing the line coverage of core business logic.

**Measurement scope:** Core domain and service classes: `Equipment`, `EquipmentStatusTransitions`, `EquipmentService`, `Loan`, `LoanService`, `OverdueService`, and `MaintenanceRecord`.

**Exclusions:** Configuration, controllers, DTOs, repository adapters, application entry point, and other supporting non-core classes are outside this class-level measurement.

**Verification results (2026-12-18):**

| Metric | Result |
|---|---:|
| Required core line coverage | 80% |
| Measured core line coverage | 94.64% |
| Overall line coverage | 95.53% |
| Overall instruction coverage | 96% |
| Overall branch coverage | 99% |
| Surefire tests passed | 158 |
| Failsafe integration tests passed | 24 |
| Total tests passed | 182 |
| Failures, errors and skipped tests | 0 |

**Result:** The measured coverage exceeds the DEV-03 threshold for the current PR snapshot. The listed class-level scope should be confirmed by the team and retained for subsequent measurements.

**CI evidence:** [Backend CI #76 - Successful attempt](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50170612850/attempts/2).

**Evidence artifact:** `backend-test-and-coverage-reports`, including JaCoCo, Surefire and Failsafe reports.
### DEV-04 — Repository Security and Data Policy

- Credentials, passwords, API keys, tokens, and other secrets must never be committed to the repository.
- Personal or sensitive real-world data must not be included in commits or test fixtures.
- Synthetic data must be used for development and testing.
- Example configuration files must use placeholder values rather than real credentials.
- Local environment files containing secrets must be excluded through `.gitignore`.
- If a secret is accidentally committed, it must be treated as exposed and addressed immediately.

**Verification evidence:** Repository configuration review, `.gitignore`, example configuration files, and synthetic test data.

## 3. Enforcement and Responsibilities

- Every team member is responsible for following these policies.
- The Integration and Quality Lead coordinates CI, coverage reporting, and quality-policy verification.
- Pull request authors are responsible for requesting independent reviews.
- Reviewers are responsible for checking the changes before approval.
- Required repository settings must support the enforcement of these policies.

## 4. Policy Verification Status

| Policy | Required evidence | Status |
|---|---|---|
| DEV-01 | Independent PR approval | Pending verification |
| DEV-02 | CI pipeline and required merge checks | CI implemented; merge protection pending verification |
| DEV-03 | JaCoCo report showing at least 80% core business-logic line coverage | Target met (94.64%); scope confirmation pending |
| DEV-04 | Secret-handling and synthetic-data review | Pending |

## 5. Update Policy

This document must be updated when repository settings, CI configuration, coverage requirements, or security practices change.

Evidence must reflect the actual repository configuration and test results. A policy must not be marked as verified until its required evidence is available.
