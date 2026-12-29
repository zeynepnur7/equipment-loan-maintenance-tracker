# Development and Quality Policies

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** Task 7 — Development and Quality Policies  
**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Status:** In Progress  
**Last Updated:** 2026-12-29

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
| DEV-01 | Independent PR approval | Enforced from 2026-12-29; historical exceptions documented |
| DEV-02 | CI pipeline and required merge checks | Required check enforced; trigger correction passed on PR #67; integration pending |
| DEV-03 | JaCoCo report showing at least 80% core business-logic line coverage | PASS (97.24%); expanded scope confirmation pending |
| DEV-04 | Automated secret scanning and repository data review | Secret scan passed; integration into main and complete data review pending |

## 5. Update Policy

This document must be updated when repository settings, CI configuration, coverage requirements, or security practices change.

Evidence must reflect the actual repository configuration and test results. A policy must not be marked as verified until its required evidence is available.

## 6. Integrated Verification - 2026-12-29

### DEV-01 - Pull Request Review

The repository owner confirmed that no branch protection ruleset
was active before 2026-12-29. Before that date, peer review was
followed through team agreement rather than automated enforcement.

Earlier direct pushes are acknowledged as historical exceptions,
including the retroactive PR #7.

On 2026-12-29, the repository owner activated the Protect main
ruleset, requiring pull requests and at least one approving review.
Enforcement was demonstrated by the blocked merge on PR #67
while independent approval was pending.

### DEV-02 - Continuous Integration

Backend CI #163 successfully verified main revision `256994f`.

- Surefire: 363 tests passed.
- Failsafe: 121 integration tests passed.
- Total: 484 tests passed.
- Failures, errors and skipped tests: 0.
- Backend packaging and Docker image creation succeeded.
- Deployment and health/database smoke tests succeeded.

Evidence: [Backend CI #163](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52545452222).

The existing backend workflow performs packaging and deployment only
after a successful build and test step. At the CI #163 baseline, path filters excluded
documentation-only changes. Required-check enforcement was
subsequently confirmed on PR #67. Historical failed-run evidence
remains pending.

### DEV-03 - Integrated Coverage Measurement

Source: JaCoCo XML and Maven test reports from Backend CI #163.

| Metric | Covered / Total | Coverage |
|---|---:|---:|
| Required core line coverage | - | 80% |
| Original seven-class core scope | 423 / 435 | 97.24% |
| Expanded twelve-class core scope | 597 / 625 | 95.52% |
| Overall backend line coverage | 902 / 943 | 95.65% |
| Overall instruction coverage | 3616 / 3775 | 95.79% |
| Overall branch coverage | 255 / 280 | 91.07% |

The original seven-class scope is retained for comparison with the
previous 94.64% measurement.

The expanded measurement additionally includes EquipmentDeletionService,
EquipmentRetirementService, WaitingRequest, WaitingRequestService and
MaintenanceService. Formal confirmation of this expanded scope remains
pending.

Result: PASS against the 80% core line coverage threshold.

Evidence artifact: `backend-test-and-coverage-reports` from Backend CI #163.
The artifact has a 14-day retention period and should be retained as
project verification evidence.

### DEV-04 - Automated Secret Scanning

A dedicated GitHub Actions workflow was implemented in
`.github/workflows/secret-scan.yml` using Gitleaks v8.30.1.

The workflow uses a digest-pinned scanner image, read-only repository
mounting, restricted permissions and redacted output. It checks pushes
and pull requests targeting main without backend path restrictions.

Initial verification:

| Metric | Result |
|---|---|
| Workflow | Secret Scan #1 |
| Revision | c7067ae |
| Git history | 249 commits scanned |
| Historical data scanned | 2,205,494 bytes |
| Current repository data scanned | 724,295 bytes |
| Detected secrets | 0 |
| Result | PASS |

Evidence: [Secret Scan #1](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/52565966664).

The repository ignores `.env` files, and no actual `.env` file was
identified in the tracked file listing or reachable main history.

The initial automated scan passed on the feature branch.
Integration into main and comprehensive synthetic-data review remain
pending. A successful secret scan does not guarantee the absence of
all possible credentials or sensitive personal data.

### Branch Protection and CI Trigger Update

The repository owner activated the Protect main ruleset on
2026-12-29.

Verified configuration:

- Enforcement status: Active.
- Target branch: main.
- Pull request required before merging.
- At least one approving review required.
- Build and Test Backend status check required.
- Force pushes blocked.
- Branch deletion restricted.
- Bypass list empty.

Evidence: repository-owner settings screenshot and
[PR #67](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/pull/67).

PR #67 demonstrated both approval enforcement and the required
backend status check. Initially, the existing backend path filters
left the required check pending.

Both path filters were removed without changing the build, test
or deployment steps. Backend CI now runs on all branch pushes
and pull requests targeting main in the proposed workflow.

Following the correction, revision `12f6600` completed all four
CI checks successfully. Integration into main remains pending.

Historical review compliance and failed-run evidence remain
separate verification items. The new ruleset does not establish
retroactive enforcement before 2026-12-29.
