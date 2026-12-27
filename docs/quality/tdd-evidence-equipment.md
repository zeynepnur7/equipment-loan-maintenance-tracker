# TDD Evidence — Equipment Module (Member 1)

Three representative Red–Green cycles for the Equipment module. Each Red and Green revision is preserved in the `main` history (PRs were merged with merge commits) and tagged as `tdd/<ID>-<name>-red` and `tdd/<ID>-<name>-green`. The failure output below was produced by checking out the Red tag in a clean worktree and running the named test class.

To reproduce a Red result:

```bash
git worktree add /tmp/tdd-red tdd/EQ-13-delete-auth-red
cd /tmp/tdd-red/backend && mvn -Dtest=EquipmentDeletionServiceTest test
```

## Cycle 1 — Deletion is restricted to Laboratory Managers

| Item | Details |
| :--- | :--- |
| Work item / requirements | `KAN-52` (`EQ-13`); `SR-EQ-21`, `BR-EQ-03`; requirement change `CHG-02` |
| Test | `EquipmentDeletionServiceTest.deleteRejectsUsersWhoAreNotLabManagers` (null, empty, `BORROWER`, `TECHNICIAN`): `delete(...)` must throw `LoanException` ("Laboratory Managers") and must not touch the repository. |
| Red revision | `fb38766` (tag `tdd/EQ-13-delete-auth-red`) |
| Red output | `Tests run: 11, Failures: 4, Errors: 0, Skipped: 0 <<< FAILURE!`, with `Expecting actual throwable to be an instance of ... but was ...` for all four parameters. |
| Why Red shows missing behavior | `delete` had no role check. The call went on to the repository lookup, so the throwable was not a `LoanException`. The test compiled and ran, so this is a behavior failure, not an environment failure. |
| Green revision | `c2163a8` (tag `tdd/EQ-13-delete-auth-green`) |
| Green output | `Tests run: 11, Failures: 0, Errors: 0, Skipped: 0` |
| Refactor | None needed. A first Green attempt placed the role check after the equipment lookup and the same four tests still failed, so the check was moved to the start of `delete` before committing. |

## Cycle 2 — Only Available equipment can be deleted

| Item | Details |
| :--- | :--- |
| Work item / requirements | `KAN-52` (`EQ-13`); `BR-EQ-03`, `SR-EQ-25`; requirement change `CHG-02` |
| Test | `EquipmentDeletionServiceTest.deleteRejectsEquipmentThatIsNotAvailable` (`MAINTENANCE`, `LOANED` without history): `delete(...)` must throw `EquipmentDeletionNotAllowedException` ("Available") and must not delete. |
| Red revision | `641020b` (tag `tdd/EQ-13-delete-available-red`) |
| Red output | `Tests run: 7, Failures: 2, Errors: 0, Skipped: 0 <<< FAILURE!`, with `Expecting code to raise a throwable.` for both parameters. |
| Why Red shows missing behavior | The service only rejected `RETIRED` equipment and equipment with history. Equipment in another status without history was deleted without any exception. |
| Green revision | `36152f7` (tag `tdd/EQ-13-delete-available-green`) |
| Green output | `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0` |
| Refactor | None needed. The check is a single guard placed after the `RETIRED` check, which keeps its more specific message. |

## Cycle 3 — Laboratory Managers create equipment through the API

| Item | Details |
| :--- | :--- |
| Work item / requirements | `KAN-73` (`EQ-15`); `SR-EQ-01`, `SR-EQ-21` |
| Test | `EquipmentControllerTest.managerCreatesEquipmentAndGets201`: `POST /api/equipment` as a manager returns `201` with the created equipment; Borrower and Technician requests return `403` (these two tests passed already because `SecurityConfig` denies unknown routes by default). |
| Red revision | `a5aadba` (tag `tdd/EQ-15-create-api-red`) |
| Red output | `Tests run: 3, Failures: 1, Errors: 0, Skipped: 0`; `java.lang.AssertionError: Status expected:<201> but was:<403>` |
| Why Red shows missing behavior | No create endpoint and no route rule existed, so the final `denyAll` rule answered `403`. |
| Green revision | `7b814de` (tag `tdd/EQ-15-create-api-green`) |
| Green output | `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` |
| Refactor | None needed. `EquipmentResponse` was introduced in the Green step so that the entity is not exposed directly. |