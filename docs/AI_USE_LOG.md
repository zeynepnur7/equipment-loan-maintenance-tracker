# AI-Use Log (Plan §16)

| Date | Member | Task / PR | Tool | Scope of Use | Verification & Manual Edits |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 2026-12-16 | Ali Badalov | `LN-05` / `LN-07` (`feature/LN-05-return-workflow`) | Gemini | Drafted PR review fixes (`ReturnCondition`, `ConfirmReturnRequest`, Flyway `V4`, `LoanExceptionHandler`), scaffolded `LoanReturnServiceTest` / `LoanReturnIT`, and diagnosed `jakarta.persistence.Version` optimistic-locking issue | Matched gateway/service signatures (`findStatusById`, `createLoan`, `register`), scoped `LoanExceptionHandler`, removed duplicate transition checks, and verified via `mvn test` and `mvn verify` |