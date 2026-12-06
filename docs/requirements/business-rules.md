# Equipment Management – Business Rules

This document defines the business rules governing equipment identification, availability, status management, and role-based permissions in the Equipment Loan and Maintenance Tracker.

## 1. Equipment Identification Rules

| ID | Business Rule |
|---|---|
| BR-10 | Every equipment item must have a unique Equipment ID. |
| BR-11 | If a Serial Number is provided, it must be unique across equipment records. |

## 2. Equipment Availability Rules

| ID | Business Rule |
|---|---|
| BR-01 | Only equipment with Available status can be borrowed. |
| BR-02 | Equipment with Maintenance or Retired status cannot be borrowed. |
| BR-04 | An equipment item cannot have more than one active loan at the same time. |

## 3. Equipment Status Rules

| ID | Business Rule |
|---|---|
| BR-07 | Only authorized roles can change equipment and maintenance statuses. |
| BR-08 | Equipment statuses are limited to Available, Loaned, Maintenance, and Retired. |
| BR-12 | Equipment with an active loan cannot be retired or permanently deleted. |
| BR-13 | Equipment with maintenance history cannot be permanently deleted. |

## 4. Role-Based Permission Rules

| ID | Role | Permissions |
|---|---|---|
| BR-14 | Borrower | Can view available equipment and its details. Cannot add, edit, retire, or directly change equipment statuses. |
| BR-15 | Laboratory Manager | Can add, view, update, and retire equipment records. Can confirm returns and perform authorized equipment status transitions. |
| BR-16 | Maintenance Technician | Can view equipment requiring maintenance and update maintenance-related information and statuses within assigned permissions. |

## 5. General Business Constraints

- Retiring equipment means permanently withdrawing it from use while keeping its record in the system.
- Permanent deletion must not remove equipment records that are needed to preserve loan or maintenance history.
- Equipment status and loan status must be managed separately.
- Overdue is a loan status, not an equipment status.
- Any status transition not explicitly defined as valid must be rejected.
- Newly registered equipment must have the default status Available, provided it is ready for use.

## 6. Relationship with Other Business Rules

The following previously established rules remain applicable:

- BR-03: Maximum active loan limits depend on the user category.
- BR-05: A loan becomes overdue when its due date passes without a confirmed return.
- BR-06: Confirming a return closes the active loan.
- BR-09: A renewal must be rejected if another borrower is waiting for the same equipment.

---

# Loan & Return Management – Business Rules

## 1. Borrowing Limits & User Categories (Proposed Starting Values – Expands BR-03 & BR-09)

| User Category | Max Active Loans | Max Loan Duration | Renewals |
|---|---|---|---|
| Student | 2 | 7 days | 1 |
| Staff | 5 | 14 days | 1 |

## 2. Loan, Return, Renewal & Waiting Rules (Aligned with Plan v2.0)

| ID | Business Rule |
|---|---|
| BR-17 | A Borrower can only request a return; a return is closed only when the Laboratory Manager confirms it and records the condition as Good or Damaged. |
| BR-18 | Confirming a Good return closes the loan as Returned and sets the equipment status to Available. |
| BR-19 | (D1) Confirming a Damaged return atomically closes the loan as Returned, creates an Open maintenance record (origin Damaged Return), and sets the equipment status to Maintenance. If any step fails, none is applied. |
| BR-20 | A loan is overdue starting the day after its due date if unreturned; Overdue is derived at query time (D4), not stored as a loan status, and a loan returned on its due date is not overdue. |
| BR-21 | Renewal (v1): an Active, not-yet-overdue loan may be renewed once, extending the due date by the original period. Revised rule (v2, CHG-01): renewal is rejected if another user has an Open waiting request for the same equipment. |
| BR-22 | A Borrower may hold at most one Open waiting request per currently Loaned equipment item, and may not place a waiting request on an item they currently hold on loan. |
| BR-23 | Only authenticated Borrowers may create loans, renew their own loans, request returns, or add waiting requests; rejected operations leave all existing records unchanged. |