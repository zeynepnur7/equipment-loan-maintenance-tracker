# FI-01 — Controlled Fault Injection

## 1. Objective

Verify that the existing automated tests and CI pipeline
detect a deliberately introduced business-logic defect.

## 2. Experiment Details

- Date: 2026-12-18
- Performed by: Fatma Alsaghir (Member 4)
- Experiment branch: `experiment/fi-01-loan-limit`
- Component: LoanService.java
- Test suite: LoanLimitsTest
- Defect type: Boundary-condition fault

## 3. Injected Fault

Original implementation:

```java
if (activeCount >= category.getMaxActiveLoans()) {
```

Intentionally defective implementation:

```java
if (activeCount > category.getMaxActiveLoans()) {
```

The modified condition fails to reject borrowers when their
active loan count equals the maximum permitted limit.

## 4. Verification Procedure

1. Execute the original LoanLimitsTest suite.
2. Introduce the controlled comparison-operator defect.
3. Execute the same test suite without changing the tests.
4. Push the defect to an isolated experiment branch.
5. Verify that GitHub Actions detects the failure.
6. Revert the defective commit.
7. Repeat local tests and CI verification.

Local verification command:

```powershell
mvn -f backend/pom.xml "-Dtest=LoanLimitsTest" test
```

## 5. Results

| Metric | Baseline | Fault injected | Restored |
|---|---:|---:|---:|
| Tests executed | 13 | 13 | 13 |
| Passed | 13 | 10 | 13 |
| Failures | 0 | 3 | 0 |
| Errors | 0 | 0 | 0 |
| Skipped | 0 | 0 | 0 |
| Build status | SUCCESS | FAILURE | SUCCESS |

## 6. CI Evidence

| Stage | Commit | Workflow | Result |
|---|---|---|---|
| Controlled fault | `0067ca7` | Backend CI #84 | Expected failure |
| Correction | `1c63ca3` | Backend CI #87 | Success |

- [Failed CI workflow #84](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50307365151)
- [Successful recovery workflow #87](https://github.com/zeynepnur7/equipment-loan-maintenance-tracker/actions/runs/50308124578)

The report-upload step also executed successfully during
the failed workflow.

## 7. Conclusion

The existing automated tests detected the intentionally
introduced boundary-condition defect.

After restoring the correct comparison operator, all 13
targeted tests passed and the CI pipeline succeeded.

The experiment was performed on an isolated branch.
The defective implementation was not merged into main.

This exercise provides evidence for FI-01 and the project's
controlled CI failure and corrective-change requirement.

It verifies fault detection and recovery for this selected
rule, not the absence of all possible defects.
