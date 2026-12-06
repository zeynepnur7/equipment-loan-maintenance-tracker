# Equipment Management – Acceptance Criteria

This document defines testable acceptance criteria for the Equipment Management module. Each criterion uses the Given–When–Then format and is linked to the relevant user and system requirements.

## 1. Equipment Creation

### AC-EQ-01: Add Equipment Successfully
**Related Requirements:** UR-EQ-04, SR-EQ-01, SR-EQ-02, SR-EQ-03, SR-EQ-04, BR-EQ-01

- **Given:** An authorized Laboratory Manager provides all required equipment information (name, category and location).
- **When:** The Laboratory Manager submits the new equipment record.
- **Then:** The system creates the equipment record with a unique Equipment ID and assigns it the Available status. (ID generation method: pending team decision OD-EQ-01.)

### AC-EQ-02: Reject Duplicate Equipment ID
**Related Requirements:** SR-EQ-03, SR-EQ-05, BR-EQ-01

- **Given:** An equipment record with a particular Equipment ID already exists.
- **When:** A record with the same Equipment ID is submitted for creation.
- **Then:** The system rejects the operation, creates no duplicate record and reports an appropriate error.

### AC-EQ-03: Reject Duplicate Serial Number
**Related Requirements:** SR-EQ-06, SR-EQ-24, BR-EQ-02

- **Given:** An equipment record already has a particular Serial Number.
- **When:** A Laboratory Manager attempts to register another equipment item using the same Serial Number.
- **Then:** The system rejects the operation and displays an appropriate error message.

### AC-EQ-04: Reject Missing Required Fields
**Related Requirements:** SR-EQ-02, SR-EQ-06

- **Given:** One or more required fields are missing.
- **When:** A Laboratory Manager submits a new equipment record.
- **Then:** The system rejects the operation and identifies the missing required information.

## 2. Equipment Viewing and Searching

### AC-EQ-05: View Equipment Details
**Related Requirements:** UR-EQ-02, UR-EQ-05, SR-EQ-07, SR-EQ-08

- **Given:** An equipment record exists in the system.
- **When:** An authorized user opens the equipment record.
- **Then:** The system displays its ID, name, category, description, status, and location.

### AC-EQ-06: View Available Equipment
**Related Requirements:** UR-EQ-01, UR-EQ-03, SR-EQ-12

- **Given:** Equipment records with different statuses exist.
- **When:** A Borrower views available equipment.
- **Then:** The system displays equipment with Available status.

### AC-EQ-07: Search Equipment
**Related Requirements:** UR-EQ-05, SR-EQ-09

- **Given:** Equipment records exist in the system.
- **When:** A user searches by equipment name or ID.
- **Then:** The system displays matching equipment records.

### AC-EQ-08: Filter Equipment
**Related Requirements:** UR-EQ-03, UR-EQ-09, SR-EQ-10, SR-EQ-11

- **Given:** Equipment records belong to different categories and statuses.
- **When:** A user applies a category or status filter.
- **Then:** The system displays only records matching the selected filter.

## 3. Equipment Updating

### AC-EQ-09: Update Equipment Information
**Related Requirements:** UR-EQ-06, SR-EQ-13, SR-EQ-14, SR-EQ-16

- **Given:** An existing equipment record is available and the user is an authorized Laboratory Manager.
- **When:** The Laboratory Manager updates valid equipment information.
- **Then:** The system saves the changes and updates the last modification date and time.

### AC-EQ-10: Reject Invalid Equipment Updates
**Related Requirements:** SR-EQ-14, SR-EQ-15

- **Given:** An equipment record exists.
- **When:** A Laboratory Manager submits an update with missing required fields or invalid values.
- **Then:** The system rejects the update and preserves the previous valid record.

## 4. Equipment Status Management

### AC-EQ-11: Reject Invalid Status Transition
**Related Requirements:** SR-EQ-20, SR-EQ-23, BR-06

- **Given:** An equipment item has a current status.
- **When:** A user attempts a status transition that is not defined as valid.
- **Then:** The system rejects the transition and preserves the current status.

### AC-EQ-12: Prevent Borrowing Unavailable Equipment
**Related Requirements:** SR-EQ-19, BR-01, BR-02

- **Given:** An equipment item has Maintenance or Retired status.
- **When:** A Borrower attempts to borrow that equipment.
- **Then:** The system rejects the borrowing operation.

## 5. Equipment Retirement

### AC-EQ-13: Retire Available Equipment Successfully
**Related Requirements:** UR-EQ-08, SR-EQ-17, SR-EQ-28

- **Given:** An equipment item has Available status and the user is an authorized Laboratory Manager.
- **When:** The Laboratory Manager retires the equipment.
- **Then:** The system changes its status to Retired and preserves its record.

### AC-EQ-14: Prevent Retirement with Active Loan
**Related Requirements:** SR-EQ-18, BR-13

- **Given:** An equipment item has Loaned status or an active loan.
- **When:** A Laboratory Manager attempts to retire it.
- **Then:** The system rejects the operation and keeps the equipment status unchanged.

### AC-EQ-15: Prevent Permanent Deletion with Maintenance History
**Related Requirements:** SR-EQ-25, BR-EQ-03

- **Given:** An equipment item has maintenance history.
- **When:** A user attempts to permanently delete the equipment record.
- **Then:** The system rejects the operation and preserves the equipment and maintenance records.

### AC-EQ-18: Retire Unrepairable Equipment from Maintenance
**Related Requirements:** UR-EQ-08, SR-EQ-17, SR-EQ-27, BR-13

- **Given:** An equipment item has Maintenance status with an open maintenance record and the user is an authorized Laboratory Manager.
- **When:** The Laboratory Manager retires the equipment.
- **Then:** The system changes its status to Retired and closes the open maintenance record with the outcome ClosedRetired.

### AC-EQ-19: Reject Retirement by Unauthorized Roles
**Related Requirements:** SR-EQ-17, SR-EQ-21, BR-07

- **Given:** An equipment item has Available or Maintenance status.
- **When:** A Borrower or Maintenance Technician attempts to retire it.
- **Then:** The system rejects the operation and keeps the equipment status unchanged.

### AC-EQ-20: Reject Status Change of Retired Equipment
**Related Requirements:** SR-EQ-20, SR-EQ-19

- **Given:** An equipment item has Retired status.
- **When:** Any user attempts to change its status or borrow it.
- **Then:** The system rejects the operation and the status remains Retired.

## 6. Role-Based Access Control

### AC-EQ-16: Prevent Unauthorized Equipment Changes
**Related Requirements:** SR-EQ-21, BR-07, BR-EQ-05, BR-EQ-06, BR-EQ-07

- **Given:** A Borrower attempts to perform an operation restricted to authorized roles.
- **When:** The Borrower attempts to add, update, retire, or directly change an equipment status.
- **Then:** The system rejects the operation and displays an appropriate permission error.

### AC-EQ-17: Reject Invalid Equipment Categories
**Related Requirements:** SR-EQ-26, BR-EQ-04

- **Given:** An equipment record is being created or updated.
- **When:** The selected category is not in the equipment category list approved by the team (list pending approval, OD-EQ-02).
- **Then:** The system rejects the operation and displays an appropriate error message.

## 7. Automatic Status Transitions (D1, D2)

### AC-EQ-21: Damaged Return Sets Equipment to Maintenance
**Related Requirements:** SR-EQ-29, BR-11, BR-08

- **Given:** An equipment item has Loaned status with an active loan.
- **When:** The Laboratory Manager confirms the return with condition Damaged.
- **Then:** The system, in one atomic transaction, closes the loan, creates an Open maintenance record with origin Damaged Return and sets the equipment status to Maintenance. The Laboratory Manager does not create the maintenance record manually.

### AC-EQ-22: Damaged Return Is Atomic
**Related Requirements:** SR-EQ-29, BR-08

- **Given:** A Damaged return is being confirmed.
- **When:** Any step (closing the loan, creating the maintenance record or changing the equipment status) fails.
- **Then:** The system applies none of the changes, and the loan, maintenance records and equipment status remain unchanged.

### AC-EQ-23: Ready-for-Use Confirmation Sets Equipment to Available
**Related Requirements:** SR-EQ-30, BR-12, BR-08

- **Given:** An equipment item has Maintenance status with an open maintenance record.
- **When:** The Maintenance Technician confirms the equipment is ready for use.
- **Then:** The system, in one atomic transaction, completes the maintenance record and sets the equipment status to Available.

### AC-EQ-24: Reject Manual Available Change by Technician
**Related Requirements:** SR-EQ-30, SR-EQ-21, BR-07, BR-EQ-07

- **Given:** An equipment item has Maintenance status.
- **When:** A Maintenance Technician attempts to set it to Available as an independent manual status edit, without the ready-for-use confirmation.
- **Then:** The system rejects the operation and the status remains Maintenance.

## 8. Acceptance Criteria Summary

| Category | Acceptance Criteria |
|---|---|
| Creation | AC-EQ-01 to AC-EQ-04 |
| Viewing and Searching | AC-EQ-05 to AC-EQ-08 |
| Updating | AC-EQ-09 to AC-EQ-10 |
| Status Management | AC-EQ-11 to AC-EQ-12 |
| Retirement | AC-EQ-13 to AC-EQ-15, AC-EQ-18 to AC-EQ-20 |
| Access Control | AC-EQ-16 |
| Category Validation | AC-EQ-17 |
| Automatic Status Transitions | AC-EQ-21 to AC-EQ-24 |

All acceptance criteria must produce a verifiable pass or fail result during testing.





---

# Loan & Return Management – Acceptance Criteria

This section defines testable acceptance criteria for the Loan & Return Management module (aligned with Plan v2.0).

## 1. Loan Creation & Concurrency

### AC-LN-01: Create Loan Successfully
**Related Requirements:** UR-LN-01, SR-LN-01, SR-LN-02, SR-LN-05

- **Given:** An equipment item has Available status and an authenticated Borrower has not reached their category borrowing limit.
- **When:** The Borrower submits a loan request with a valid due date.
- **Then:** The system creates an Active loan record and changes the equipment status to Loaned in one transaction.

### AC-LN-02: Prevent Double-Booking Under Simultaneous Requests
**Related Requirements:** UR-LN-06, SR-LN-03, BR-04

- **Given:** An equipment item is Available (or already has an Active loan).
- **When:** Two Borrowers submit loan requests for the same equipment item simultaneously (or a second loan is requested for a Loaned item).
- **Then:** Exactly one Active loan exists; the conflicting request is rejected with `ALREADY_LOANED` or `EQUIPMENT_UNAVAILABLE` and creates no record.

### AC-LN-03: Reject Loan for Unavailable Equipment
**Related Requirements:** SR-LN-03, BR-01, BR-02

- **Given:** An equipment item has Loaned, Maintenance, or Retired status.
- **When:** A Borrower attempts to borrow that equipment item.
- **Then:** The system rejects the request with `EQUIPMENT_UNAVAILABLE` and leaves all records unchanged.

### AC-LN-04: Reject Loan Creation by Non-Borrower
**Related Requirements:** SR-LN-01, SR-LN-14, BR-23

- **Given:** A Laboratory Manager or Maintenance Technician attempts to create a loan.
- **When:** The loan request is submitted.
- **Then:** The system rejects the operation with 403 `FORBIDDEN` and creates no loan record.

## 2. Borrowing Limits & Due Dates

### AC-LN-05: Enforce User Category Borrowing Limit
**Related Requirements:** UR-LN-02, UR-LN-06, SR-LN-04, BR-03

- **Given:** A Borrower already holds the maximum number of Active loans for their category (e.g., 2 for Student).
- **When:** The Borrower attempts to borrow another Available equipment item.
- **Then:** The system rejects the request with `LIMIT_REACHED` and preserves existing records.

### AC-LN-06: Allow Borrowing Up to Exact Category Limit
**Related Requirements:** UR-LN-02, SR-LN-04, BR-03

- **Given:** A Borrower currently has one fewer Active loan than their category maximum.
- **When:** The Borrower requests an Available equipment item with a valid due date.
- **Then:** The system approves the loan and sets the Borrower's active loan count to the maximum limit.

### AC-LN-07: Reject Invalid Due Date
**Related Requirements:** SR-LN-05

- **Given:** A loan request specifies a due date on or before today, or exceeding the category maximum duration.
- **When:** The Borrower submits the loan request.
- **Then:** The system rejects the request with `INVALID_DUE_DATE` and creates no loan record.

## 3. Return Workflow (Good & Damaged)

### AC-LN-08: Borrower Requests Return
**Related Requirements:** SR-LN-08, BR-17

- **Given:** A Borrower holds an Active loan.
- **When:** The Borrower requests a return for their loan.
- **Then:** The system updates the loan status to Return Requested while keeping the equipment status as Loaned until Manager confirmation.

### AC-LN-09: Manager Confirms Good Return
**Related Requirements:** UR-LN-05, SR-LN-08, SR-LN-09, BR-18

- **Given:** A loan is Active or Return Requested.
- **When:** An authorized Laboratory Manager confirms the return with condition `Good`.
- **Then:** The system records the return date, sets the loan status to Returned, and sets the equipment status to Available.

### AC-LN-10: Manager Confirms Damaged Return Atomically (D1)
**Related Requirements:** UR-LN-05, SR-LN-10, BR-19

- **Given:** A loan is Active or Return Requested.
- **When:** An authorized Laboratory Manager confirms the return with condition `Damaged`.
- **Then:** In one atomic transaction, the system sets the loan to Returned, creates an Open maintenance record (origin `Damaged Return`), and sets the equipment to Maintenance; if any step fails, the entire transaction rolls back.

### AC-LN-11: Reject Invalid or Unauthorized Return Confirmation
**Related Requirements:** SR-LN-11, SR-LN-14, BR-17

- **Given:** A loan is already Returned (or does not exist), OR a non-Manager attempts to confirm a return.
- **When:** The return confirmation is submitted.
- **Then:** The system rejects the operation (`LOAN_NOT_OPEN` or `FORBIDDEN`) and leaves all records unchanged.

## 4. Waiting Requests & Renewals

### AC-LN-12: Create Waiting Request and Reject Duplicates
**Related Requirements:** SR-LN-12, BR-22

- **Given:** An equipment item is currently Loaned to Borrower A.
- **When:** Borrower B adds a waiting request for that item.
- **Then:** One Open waiting request is created; any duplicate request by Borrower B or any waiting request by Borrower A (the current holder) is rejected.

### AC-LN-13: Renew Active Loan (v1) and Block Renewal When User Is Waiting (v2 / CHG-01)
**Related Requirements:** SR-LN-13, BR-21

- **Given:** Borrower A holds an Active, not-yet-overdue, never-renewed loan.
- **When:** Borrower A requests a renewal.
- **Then:** Under v1, the due date is extended once by the original period; under v2 (CHG-01), if another user has an Open waiting request for that item, the renewal is rejected with `WAITING_REQUEST_EXISTS` and the original due date is preserved.

## 5. Loan & Return Acceptance Criteria Summary

| Category | Acceptance Criteria |
|---|---|
| Loan Creation & Concurrency | AC-LN-01 to AC-LN-04 |
| Borrowing Limits & Due Dates | AC-LN-05 to AC-LN-07 |
| Return Workflow (Good & Damaged) | AC-LN-08 to AC-LN-11 |
| Waiting Requests & Renewals | AC-LN-12 to AC-LN-13 |

All acceptance criteria must produce a verifiable pass or fail result during testing.