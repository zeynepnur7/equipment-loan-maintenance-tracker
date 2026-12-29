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


---

## CHG-02 — Restrict Permanent Equipment Deletion to Available Equipment and Laboratory Managers

| Field | Details |
| :--- | :--- |
| Request ID | `CHG-02` |
| Date Logged | 2026-12-23 |
| Requester | Member 4 (QA lead), raised in the review of PR `#51` and confirmed by Member 2 and Member 3 |
| Reason | The original rule only blocked deletion of equipment with loan or maintenance history. Equipment in any other state without history (for example, Loaned or Maintenance) could still be deleted, and no role was required. Deletion should only fix incorrectly registered items and must be restricted to Laboratory Managers. |
| Affected Requirements | `BR-EQ-03`, `SR-EQ-25`, `SR-EQ-21`, `AC-EQ-15` |
| Affected Components & Tests | `EquipmentDeletionService.delete(...)`, `EquipmentController` (`DELETE /api/equipment/{id}`), `EquipmentDeletionServiceTest`, `EquipmentDeletionServiceIT`, `EquipmentControllerTest` |
| Impact | Before: any non-retired equipment without maintenance or loan history could be deleted, with no role check. After: only Available equipment without loan or maintenance history can be deleted, and only by a Laboratory Manager. Equipment in Loaned or Maintenance status is rejected with `409 DELETION_NOT_ALLOWED`; other roles receive `403`. No database migration. Regression trail: `deleteRejectsEquipmentThatIsNotAvailable` (red `641020b`, green `36152f7`) and `deleteRejectsUsersWhoAreNotLabManagers` (red `fb38766`, green `c2163a8`); the existing deletion tests remain green. |
| Decision | Accepted for implementation in `KAN-52` (PR `#51`) and enforced at the API in `KAN-73` (PR `#55`). |
| Approval Record | Review comment by Member 4 on PR `#51` (2026-12-23); confirmed by Member 2 and Member 3 in the team chat. |
| Implementation & Verification Status | Implemented and merged. `EquipmentDeletionServiceTest`, `EquipmentDeletionServiceIT` and `EquipmentControllerTest` pass in CI. |
| `TDD-07` Note | Implemented test-first with separate red and green commits (`641020b`/`36152f7`, `fb38766`/`c2163a8`). |

---

## CHG-03 — Equipment ID Entered by the Manager and Free-Text Equipment Categories

| Field | Details |
| :--- | :--- |
| Request ID | `CHG-03` |
| Date Logged | 2026-12-27 |
| Requester | Member 1 (Equipment lead), raised as open decisions `OD-EQ-01` and `OD-EQ-02` and confirmed in the team chat |
| Reason | `SR-EQ-26` required the category to be in an approved list, but no list was ever approved and the implementation accepted any non-blank text, so the requirement and the behavior disagreed. The Equipment ID generation method was also undecided. |
| Affected Requirements | `SR-EQ-03`, `SR-EQ-26`, `BR-EQ-01`, `BR-EQ-04`, `AC-EQ-17` |
| Affected Components & Tests | `EquipmentService.create(...)` and `update(...)` (length validation and ID trimming, `KAN-79`), `EquipmentServiceFieldLengthTest`, `EquipmentApiValidationTest` |
| Impact | Before: `SR-EQ-26` rejected categories outside an approved list that did not exist. After: the category is free text (required, at most 100 characters), and the Equipment ID is entered by the Laboratory Manager (trimmed, at most 64 characters, unique). Values longer than the database columns are rejected with `400 INVALID_EQUIPMENT` instead of a database error. No database migration. |
| Decision | Option A (free-text category, manager-entered ID), accepted by the team on 2026-12-27. |
| Approval Record | Team chat on 2026-12-27; review comments on PR `#61`. |
| Implementation & Verification Status | Implemented and verified in `KAN-79` (PR `#61`); documentation updated in `KAN-78`. |
| `TDD-07` Note | The validation was implemented test-first with separate red and green commits in `KAN-79`. |

### Known Limitations & Intentional Design Notes

1. **Free-text categories (Known Limitation):** Inconsistent spelling and typos are not detected. The category filter ignores case but does not correct typos.