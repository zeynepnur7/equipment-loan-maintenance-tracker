# AI-Use Log (Plan §16)

| Date | Member | Task / PR | Tool | Scope of Use | Verification & Manual Edits |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 2026-12-16 | Ali Badalov | `LN-05` / `LN-07` (`feature/LN-05-return-workflow`) | Gemini | Drafted PR review fixes (`ReturnCondition`, `ConfirmReturnRequest`, Flyway `V4`, `LoanExceptionHandler`), scaffolded `LoanReturnServiceTest` / `LoanReturnIT`, and diagnosed `jakarta.persistence.Version` optimistic-locking issue | Matched gateway/service signatures (`findStatusById`, `createLoan`, `register`), scoped `LoanExceptionHandler`, removed duplicate transition checks, and verified via `mvn test` and `mvn verify` |
| 2026-12-16 | Ali Badalov | `LN-06` (`feature/LN-06-loan-return-tests`) | Gemini | Audited existing loan tests against FS-01/FS-02/DT-01/DT-02 and scaffolded `LoanTest`, `LoanControllerTest`, and minimum valid due-date boundary tests in `LoanLimitsTest` | Verified assertions against `Loan`, `LoanController`, `LoanExceptionHandler`, and `ReturnCondition`, ran `mvn verify`, and checked the JaCoCo report (94.3% line / 98% branch coverage in `com.equipmenttracker.loan`) |

| 2026-12-16 | Ayşe Selin Kargı | `MT-03` (`fix/maintenance-review-followups`) | ChatGPT | Assisted with drafting the damaged-return JPA/FK integration test and formatting MaintenanceRecord, MaintenanceRecordTest, and MaintenanceRepositoryIT | Verified compatibility with the updated Loan entity, ran targeted `mvn verify` twice (23/23 tests passed), validated Flyway V4, and checked changes using `git diff --check` |
