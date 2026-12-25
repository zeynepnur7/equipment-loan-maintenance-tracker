# Requirement Change Log

## CHG-01 — Block Loan Renewal When Another Borrower Has an Open Waiting Request

| Field | Details |
| :--- | :--- |
| Request ID | `CHG-01` |
| Date Logged | 2026-12-24 |
| Requester | Simulated University Laboratory Manager (`SIMULATED` client; see `docs/project-decisions.md` §1 and §9) |
| Reason | Prevent a borrower from extending an active loan when another laboratory user is already waiting for the same equipment item, ensuring fair access to shared lab equipment. |
| Affected Requirements (Plan IDs) | `UR-03`, `BR-17` (v1 -> v2), `SR-16` (v1 -> v2), `FS-03` (v1 -> v2), `SC-04` (plan §12 change trail) |
| Mapped Repository Doc IDs | `BR-09`, `BR-21` (`BR-17 v2`), `SR-LN-13` (`SR-16 v2`), `AC-LN-13` (`FS-03 v2`) |
| Affected Components & Tests | `LoanService.renewLoan(...)`, `WaitingRequestRepository.existsByEquipmentIdAndBorrowerIdNotAndStatus(...)`, `LoanRenewalServiceTest`, `LoanRenewalIT` |
| Impact | `POST /api/loans/{loanId}/renew` rejects renewal with HTTP `409 Conflict` and error code `WAITING_REQUEST_EXISTS` whenever another borrower holds an `OPEN` waiting request for the same equipment, leaving `due_date` and `renewed` unchanged in PostgreSQL and keeping the waiting request `OPEN`. No database schema migration or `SecurityConfig` change required. Regression trail (`SC-04` / plan §12): `LN-10` (PR `#42`) v1 baseline test `v1_borrowerCanRenewEvenWhenAnotherBorrowerHasOpenWaitingRequest` was intentionally replaced in `LN-11` (PR `#53`) with `chg01_borrowerCannotRenewWhenAnotherBorrowerHasOpenWaitingRequest`, alongside `CLOSED`-request and own-request (`BorrowerIdNot`) PostgreSQL integration tests and unit tests while all unchanged v1 renewal tests remain green. |
| Decision | Accepted for implementation in `LN-11` (PR `#53`). |
| Approval Record | `SIMULATED` — planned requirement change originating from the Simulated University Laboratory Manager (`docs/project-decisions.md` §9); technical/peer review approved on PR `#53` by `@zeynepnur7` (2026-12-24). Formal external/instructor demo approval remains **Pending** until demo sign-off. |
| Implementation & Verification Status | Implemented on `feature/LN-11-block-renewal-waiting-request` (PR `#53`); verified locally via `mvn -f backend/pom.xml clean verify` and GitHub Actions Backend CI. PR `#53` merged at `4fa7dfa`. Post-merge traceability mapping (`SR-16` / `SR-LN-13`) updated in the Week 3 QA-09 draft in `docs/quality/traceability-matrix.md`; peer review and merge of this documentation update remain pending. |
| `TDD-07` Note | `LN-11` was **not** executed strictly test-first (no retroactive `tdd/LN-11-red` / `tdd/LN-11-green` tags) and is explicitly excluded from the TDD cycle count. |

### Known Limitations & Intentional Design Notes

1. **Waiting-request cancellation / expiry (Known Limitation):** Waiting requests currently close only when the waiting borrower creates a loan (`BR-18` in `LoanService.createLoan`); there is no cancellation endpoint or TTL expiry in current scope, so a stale `OPEN` waiting request blocks renewal until fulfilled or addressed by a future scope decision.
2. **Check-then-renew concurrency window (Intentional):** `LoanService.renewLoan` checks `existsByEquipmentIdAndBorrowerIdNotAndStatus(...)` within the transaction without taking a table/gap lock on `waiting_requests`. A waiting request created concurrently immediately after the check will not retroactively block an in-flight renewal; accepted as intentional.
