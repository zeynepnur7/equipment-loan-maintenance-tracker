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

## 1. Borrowing Limits & User Categories (Expands BR-03)

| User Category | Max Active Loans | Default Loan Duration |
|---|---|---|
| Student | 2 | 7 days |
| Faculty / Staff | 5 | 14 days |

## 2. Loan & Return Rules

| ID | Business Rule |
|---|---|
| BR-17 | A loan due date must be strictly after the loan creation date and calculated from the user category's default loan duration. |
| BR-18 | Returning an active loan on or before its due date closes the loan normally without flagging it as Overdue. |
| BR-19 | A loan with Returned status cannot be returned again or transitioned back to Active or Overdue. |
| BR-20 | Only a Laboratory Manager can confirm a return and select whether the returned equipment transitions to Available or Maintenance. |