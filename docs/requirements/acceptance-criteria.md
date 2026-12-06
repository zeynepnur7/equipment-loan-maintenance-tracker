# Equipment Management – Acceptance Criteria

This document defines testable acceptance criteria for the Equipment Management module. Each criterion uses the Given–When–Then format and is linked to the relevant user and system requirements.

## 1. Equipment Creation

### AC-EQ-01: Add Equipment Successfully
**Related Requirements:** UR-EQ-04, SR-EQ-01, SR-EQ-02, SR-EQ-04

- **Given:** An authorized Laboratory Manager provides all required equipment information with a unique Equipment ID.
- **When:** The Laboratory Manager submits the new equipment record.
- **Then:** The system creates the equipment record and assigns it the Available status.

### AC-EQ-02: Reject Duplicate Equipment ID
**Related Requirements:** SR-EQ-03, SR-EQ-05

- **Given:** An equipment record with the same Equipment ID already exists.
- **When:** An authorized Laboratory Manager attempts to create another record using that ID.
- **Then:** The system rejects the operation and displays an appropriate error message.

### AC-EQ-03: Reject Duplicate Serial Number
**Related Requirements:** SR-EQ-06, SR-EQ-24, BR-11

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
**Related Requirements:** SR-EQ-20, SR-EQ-23, BR-08

- **Given:** An equipment item has a current status.
- **When:** A user attempts a status transition that is not defined as valid.
- **Then:** The system rejects the transition and preserves the current status.

### AC-EQ-12: Prevent Borrowing Unavailable Equipment
**Related Requirements:** SR-EQ-19, BR-01, BR-02

- **Given:** An equipment item has Maintenance or Retired status.
- **When:** A Borrower attempts to borrow that equipment.
- **Then:** The system rejects the borrowing operation.

## 5. Equipment Retirement

### AC-EQ-13: Retire Equipment Successfully
**Related Requirements:** UR-EQ-08, SR-EQ-17

- **Given:** An equipment item is not associated with an active loan and the Laboratory Manager is authorized.
- **When:** The Laboratory Manager retires the equipment.
- **Then:** The system changes its status to Retired and preserves its record.

### AC-EQ-14: Prevent Retirement with Active Loan
**Related Requirements:** SR-EQ-18, BR-12

- **Given:** An equipment item has an active loan.
- **When:** A Laboratory Manager attempts to retire it.
- **Then:** The system rejects the operation and keeps the equipment status unchanged.

### AC-EQ-15: Prevent Permanent Deletion with Maintenance History
**Related Requirements:** SR-EQ-25, BR-13

- **Given:** An equipment item has maintenance history.
- **When:** A user attempts to permanently delete the equipment record.
- **Then:** The system rejects the operation and preserves the equipment and maintenance records.

## 6. Role-Based Access Control

### AC-EQ-16: Prevent Unauthorized Equipment Changes
**Related Requirements:** SR-EQ-21, BR-07, BR-14, BR-15, BR-16

- **Given:** A Borrower attempts to perform an operation restricted to authorized roles.
- **When:** The Borrower attempts to add, update, retire, or directly change an equipment status.
- **Then:** The system rejects the operation and displays an appropriate permission error.

### AC-EQ-17: Reject Invalid Equipment Categories

**Given** an equipment record is being created or updated,

**When** the selected category is not in the predefined category list,

**Then** the system must reject the operation and display an appropriate error message.

**Related Requirements:** SR-EQ-26

## 7. Acceptance Criteria Summary

| Category | Acceptance Criteria |
|---|---|
| Creation | AC-EQ-01 to AC-EQ-04 |
| Viewing and Searching | AC-EQ-05 to AC-EQ-08 |
| Updating | AC-EQ-09 to AC-EQ-10 |
| Status Management | AC-EQ-11 to AC-EQ-12 |
| Retirement | AC-EQ-13 to AC-EQ-15 |
| Access Control | AC-EQ-16 |

All acceptance criteria must produce a verifiable pass or fail result during testing.

---

# Loan & Return Management – Acceptance Criteria

This section defines testable acceptance criteria for the Loan & Return Management module. Each criterion uses the Given–When–Then format and is linked to the relevant user and system requirements.

## 1. Loan Creation

### AC-LN-01: Create Loan Successfully
**Related Requirements:** UR-LN-01, SR-LN-01, SR-LN-02, SR-LN-05, SR-LN-06

- **Given:** An equipment item has Available status and an authorized Borrower has not reached their category borrowing limit.
- **When:** A loan request is submitted for that equipment item.
- **Then:** The system creates an Active loan record with the calculated due date and changes the equipment status to Loaned.

### AC-LN-02: Prevent Double-Booking of Same Equipment
**Related Requirements:** UR-LN-06, SR-LN-03, BR-04

- **Given:** An equipment item already has an Active loan record.
- **When:** Any user attempts to create a second Active loan for the same equipment item.
- **Then:** The system rejects the request, preserves the existing loan record, and displays an appropriate error message.

### AC-LN-03: Reject Loan for Unavailable Equipment
**Related Requirements:** SR-LN-03, BR-01, BR-02

- **Given:** An equipment item has Loaned, Maintenance, or Retired status.
- **When:** A Borrower attempts to borrow that equipment item.
- **Then:** The system rejects the loan request and creates no new loan record.

## 2. Borrowing Limits

### AC-LN-04: Enforce User Category Borrowing Limit
**Related Requirements:** UR-LN-02, UR-LN-06, SR-LN-04, BR-03

- **Given:** A Borrower already has the maximum number of Active loans allowed for their user category.
- **When:** The Borrower attempts to borrow another Available equipment item.
- **Then:** The system rejects the request and displays a borrowing limit exceeded error.

### AC-LN-05: Allow Borrowing Up to Exact Category Limit
**Related Requirements:** UR-LN-02, SR-LN-04, BR-03

- **Given:** A Borrower currently has one fewer Active loan than their user category maximum.
- **When:** The Borrower requests an Available equipment item.
- **Then:** The system approves the loan and sets the Borrower's active loan count to the maximum limit.

## 3. Viewing Active Loans

### AC-LN-06: View Active Loans
**Related Requirements:** UR-LN-03, UR-LN-04, SR-LN-07, SR-LN-08

- **Given:** Active and returned loan records exist in the system.
- **When:** An authorized user views active loans.
- **Then:** The system displays all permitted Active loans with loan ID, equipment ID, borrower ID, loan date, due date, and status.

## 4. Return Workflow

### AC-LN-07: Confirm Equipment Return Successfully
**Related Requirements:** UR-LN-05, SR-LN-09, SR-LN-10, SR-LN-11, BR-06, BR-20

- **Given:** An Active or Overdue loan record exists for a Loaned equipment item.
- **When:** An authorized Laboratory Manager confirms the return and selects the equipment's post-return condition.
- **Then:** The system records the return date, updates the loan status to Returned, and changes the equipment status to Available or Maintenance.

### AC-LN-08: Reject Return of Already Returned Loan
**Related Requirements:** SR-LN-12, BR-19

- **Given:** A loan record already has Returned status.
- **When:** A user attempts to confirm a return for that same loan record again.
- **Then:** The system rejects the operation and leaves the loan and equipment records unchanged.

### AC-LN-09: Reject Return for Non-Existent Loan
**Related Requirements:** SR-LN-12

- **Given:** No loan record exists for the provided loan ID.
- **When:** A user attempts to confirm a return using that ID.
- **Then:** The system rejects the operation and displays an appropriate error message.

## 5. Due Date & Boundary Conditions

### AC-LN-10: Return on Exact Due Date Is Not Overdue
**Related Requirements:** SR-LN-09, SR-LN-10, BR-18

- **Given:** An Active loan has a due date equal to the current date.
- **When:** The Laboratory Manager confirms the return on the due date before the cutoff time.
- **Then:** The system closes the loan as Returned normally without flagging it as Overdue.

### AC-LN-11: Reject Invalid Due Date on Loan Creation
**Related Requirements:** SR-LN-05, BR-17

- **Given:** A loan request specifies or resolves to a due date earlier than or equal to the loan start date.
- **When:** The loan creation is submitted.
- **Then:** The system rejects the operation and displays an invalid due date error.

## 6. Role-Based Access Control

### AC-LN-12: Prevent Unauthorized Return Confirmation
**Related Requirements:** SR-LN-13, SR-LN-14, BR-20

- **Given:** A Borrower or unauthorized user attempts to confirm an equipment return or manually alter a loan status.
- **When:** The user submits the request.
- **Then:** The system rejects the operation and displays an appropriate permission error.

## 7. Loan & Return Acceptance Criteria Summary

| Category | Acceptance Criteria |
|---|---|
| Loan Creation | AC-LN-01 to AC-LN-03 |
| Borrowing Limits | AC-LN-04 to AC-LN-05 |
| Viewing Active Loans | AC-LN-06 |
| Return Workflow | AC-LN-07 to AC-LN-09 |
| Due Date & Boundaries | AC-LN-10 to AC-LN-11 |
| Access Control | AC-LN-12 |

All acceptance criteria must produce a verifiable pass or fail result during testing.