# Equipment Management – Acceptance Criteria

This document defines testable acceptance criteria for the Equipment Management module. Each criterion uses the Given–When–Then format and is linked to the relevant user and system requirements.

## 1. Equipment Creation

### AC-EQ-01: Add Equipment Successfully
**Related Requirements:** UR-EQ-04, SR-EQ-01, SR-EQ-02, SR-EQ-03, SR-EQ-04, BR-EQ-01

- **Given:** An authorized Laboratory Manager provides all required equipment information (equipment ID, name, category and location).
- **When:** The Laboratory Manager submits the new equipment record.
- **Then:** The system creates the equipment record with a unique Equipment ID and assigns it the Available status. (The Equipment ID is entered by the Laboratory Manager, decision OD-EQ-01.)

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

### AC-EQ-17: Reject Blank or Too-Long Equipment Categories
**Related Requirements:** SR-EQ-26, BR-EQ-04

- **Given:** An equipment record is being created or updated.
- **When:** The category is blank or longer than 100 characters (decision OD-EQ-02, change CHG-03).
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

- **Given:** An equipment item has Maintenance status and its maintenance record has InProgress status.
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


---

# Maintenance Management – Acceptance Criteria

This section defines testable acceptance criteria for the Maintenance Management module (aligned with Plan v2.0).

## 1. Maintenance Record Creation

### AC-MT-01: Create Manual Maintenance Record Successfully
**Related Requirements:** UR-MT-02, SR-MT-01, SR-MT-02, SR-MT-03, SR-MT-05, BR-24, BR-25, BR-26, BR-27

- **Given:** An equipment item has Available status and no ongoing maintenance record.
- **When:** An authorized Maintenance Technician submits a valid manual maintenance record.
- **Then:** The system creates a record with a unique Maintenance ID, Open status, Manual origin, and null relatedLoanId, associates it with the equipment, and changes the equipment status to Maintenance in one atomic transaction.

### AC-MT-02: Reject Manual Maintenance Creation for Unavailable Equipment
**Related Requirements:** UR-MT-02, SR-MT-01, BR-24

- **Given:** An equipment item has Loaned, Maintenance, or Retired status.
- **When:** A Maintenance Technician attempts to create a manual maintenance record.
- **Then:** The system rejects the operation, creates no maintenance record, and preserves the equipment status.

### AC-MT-03: Prevent Multiple Ongoing Maintenance Records
**Related Requirements:** SR-MT-01, BR-24

- **Given:** An equipment item already has an Open or InProgress maintenance record.
- **When:** A Maintenance Technician attempts to create another maintenance record for the same equipment.
- **Then:** The system rejects the request and preserves the existing maintenance record.

### AC-MT-04: Prevent Duplicate Maintenance Records Under Simultaneous Requests
**Related Requirements:** SR-MT-01, SR-MT-05, BR-24, BR-27

- **Given:** An Available equipment item has no ongoing maintenance record.
- **When:** Two valid manual maintenance creation requests are submitted simultaneously for the same equipment.
- **Then:** Exactly one Open maintenance record is created, the equipment status becomes Maintenance, and the conflicting request is rejected.

### AC-MT-05: Automatically Create Maintenance Record After Damaged Return (D1)
**Related Requirements:** UR-LN-05, SR-LN-10, SR-MT-02, SR-MT-03, SR-MT-04, BR-19, BR-25, BR-26

- **Given:** An equipment item has Loaned status and its loan is Active or Return Requested.
- **When:** An authorized Laboratory Manager confirms the return with condition Damaged.
- **Then:** In one atomic transaction, the system sets the loan status to Returned, creates an Open maintenance record with Damaged Return origin and the related loan ID, and changes the equipment status to Maintenance.

### AC-MT-06: Roll Back Failed Manual Maintenance Creation
**Related Requirements:** SR-MT-05, SR-MT-22, BR-27, BR-34

- **Given:** A valid manual maintenance creation operation is being processed.
- **When:** Any step of maintenance record creation or equipment status updating fails.
- **Then:** The system rolls back the entire transaction, creates no maintenance record, and preserves the Available equipment status.

### AC-MT-07: Roll Back Failed Damaged Return Processing
**Related Requirements:** SR-LN-10, SR-MT-04, SR-MT-22, BR-19, BR-34

- **Given:** A damaged equipment return is being confirmed.
- **When:** Any step of loan closure, maintenance record creation, or equipment status updating fails.
- **Then:** The system rolls back the entire transaction and preserves the original loan, equipment, and maintenance records.

## 2. Maintenance Record Viewing

### AC-MT-08: Technician Views Maintenance Records
**Related Requirements:** UR-MT-01, SR-MT-06, BR-38

- **Given:** Equipment requiring maintenance and associated maintenance records exist.
- **When:** An authorized Maintenance Technician views the maintenance records.
- **Then:** The system displays the relevant equipment and associated maintenance records.

### AC-MT-09: Manager Views Maintenance Records and History
**Related Requirements:** UR-MT-06, SR-MT-07, BR-37, BR-39

- **Given:** Ongoing and historical maintenance records exist for an equipment item.
- **When:** An authorized Laboratory Manager views its maintenance history.
- **Then:** The system displays the associated ongoing and historical maintenance records.

### AC-MT-10: Manager Monitors Equipment Under Maintenance
**Related Requirements:** UR-MT-07, SR-MT-08, BR-39

- **Given:** Equipment items with different statuses exist.
- **When:** An authorized Laboratory Manager views equipment currently under maintenance.
- **Then:** The system displays equipment items with Maintenance status and excludes items with other statuses from that list.

## 3. Maintenance Execution and Completion

### AC-MT-11: Start Maintenance Successfully
**Related Requirements:** UR-MT-03, SR-MT-09, SR-MT-21, BR-29, BR-33

- **Given:** An equipment item has Maintenance status and its maintenance record has Open status.
- **When:** An authorized Maintenance Technician starts maintenance.
- **Then:** The system changes the maintenance record status to InProgress, records startDate, updates updatedAt, and preserves the Maintenance equipment status.

### AC-MT-12: Update Maintenance Findings and Notes
**Related Requirements:** UR-MT-03, UR-MT-04, SR-MT-10, BR-29

- **Given:** An ongoing maintenance record exists.
- **When:** An authorized Maintenance Technician submits valid maintenance findings, descriptions, or notes.
- **Then:** The system saves the updated information, updates updatedAt, and preserves the current maintenance and equipment statuses.

### AC-MT-13: Complete Maintenance Successfully (D2)
**Related Requirements:** UR-MT-05, SR-MT-11, SR-MT-13, BR-30, BR-31

- **Given:** An equipment item has Maintenance status and its maintenance record has InProgress status.
- **When:** An authorized Maintenance Technician confirms that the equipment is ready for use.
- **Then:** In one atomic transaction, the system changes the maintenance record status to Completed, records completionDate, and changes the equipment status to Available, making it eligible for borrowing.

### AC-MT-14: Reject Invalid Maintenance Status Transitions
**Related Requirements:** SR-MT-09, SR-MT-11, SR-MT-12, BR-28, BR-32

- **Given:** A maintenance record exists with a valid maintenance status.
- **When:** A user attempts a transition not permitted by the maintenance workflow, including Open to Completed or any transition from Completed or ClosedRetired.
- **Then:** The system rejects the transition and preserves the existing maintenance and equipment records.

### AC-MT-15: Roll Back Failed Maintenance Completion
**Related Requirements:** SR-MT-11, SR-MT-22, BR-31, BR-34

- **Given:** An InProgress maintenance record is being completed through readiness confirmation.
- **When:** Any step of maintenance completion or equipment status updating fails.
- **Then:** The system rolls back the entire transaction, preserves the InProgress maintenance status and Maintenance equipment status, and leaves completionDate unchanged.

## 4. Equipment Retirement and Maintenance History

### AC-MT-16: Retire Equipment Before Maintenance Starts (D3)
**Related Requirements:** SR-MT-14, SR-MT-15, SR-MT-16, BR-35, BR-36, BR-37

- **Given:** An equipment item has Maintenance status and an Open maintenance record with null startDate.
- **When:** An authorized Laboratory Manager retires the unusable equipment.
- **Then:** In one atomic transaction, the system changes the equipment status to Retired, changes the maintenance record status to ClosedRetired, records completionDate, and preserves null startDate and the maintenance history.

### AC-MT-17: Retire Equipment During Maintenance (D3)
**Related Requirements:** SR-MT-14, SR-MT-15, SR-MT-16, BR-35, BR-36, BR-37

- **Given:** An equipment item has Maintenance status and an InProgress maintenance record.
- **When:** An authorized Laboratory Manager retires the unusable equipment.
- **Then:** In one atomic transaction, the system changes the equipment status to Retired, changes the maintenance record status to ClosedRetired, records completionDate, and preserves the existing startDate and maintenance history.

### AC-MT-18: Roll Back Failed Equipment Retirement
**Related Requirements:** SR-MT-15, SR-MT-22, BR-34, BR-36

- **Given:** Equipment under maintenance is being retired.
- **When:** Any step of equipment retirement or maintenance record closure fails.
- **Then:** The system rolls back the entire transaction and preserves the original equipment status, maintenance record status, and timestamps.

### AC-MT-19: Preserve Maintenance History
**Related Requirements:** UR-MT-06, SR-MT-07, SR-MT-16, BR-EQ-03, BR-37

- **Given:** An equipment item has Completed or ClosedRetired maintenance records.
- **When:** An authorized Laboratory Manager views its maintenance history after maintenance completion or equipment retirement.
- **Then:** The system displays the preserved maintenance records and their association with the equipment. Any attempt to permanently delete equipment with maintenance history must be rejected.

## 5. Validation and Access Control

### AC-MT-20: Reject Invalid Maintenance Record Data
**Related Requirements:** SR-MT-02, SR-MT-18, BR-25

- **Given:** A maintenance creation or update request contains missing required fields, invalid values, or an invalid equipment reference.
- **When:** An authorized Maintenance Technician submits the request.
- **Then:** The system rejects the operation, reports a validation error, and leaves existing records unchanged.

### AC-MT-21: Reject Unauthorized Maintenance Operations
**Related Requirements:** SR-MT-19, SR-MT-20, BR-07, BR-29, BR-35, BR-38, BR-39, BR-40

- **Given:** An authenticated user lacks permission for a maintenance operation.
- **When:** A Borrower attempts to view internal maintenance records or notes, create, update, or complete maintenance records; a Laboratory Manager attempts manual maintenance creation or completion; or a Maintenance Technician attempts equipment retirement.
- **Then:** The system rejects each unauthorized operation with HTTP 403, exposes no restricted maintenance information, and leaves all existing records unchanged.

### AC-MT-22: Prevent Borrowing and Invalid Equipment Status Changes
**Related Requirements:** SR-LN-03, SR-MT-12, SR-MT-17, SR-MT-21, BR-02, BR-07, BR-32, BR-33

- **Given:** An equipment item has Maintenance status.
- **When:** A Borrower attempts to borrow it, or a user attempts to change its status directly to Available without authorized readiness confirmation.
- **Then:** The system rejects each operation, creates no loan record, and preserves the existing equipment and maintenance statuses.

## 6. Maintenance Acceptance Criteria Summary

| Category | Acceptance Criteria |
|---|---|
| Maintenance Record Creation | AC-MT-01 to AC-MT-07 |
| Maintenance Record Viewing | AC-MT-08 to AC-MT-10 |
| Maintenance Execution and Completion | AC-MT-11 to AC-MT-15 |
| Equipment Retirement and Maintenance History | AC-MT-16 to AC-MT-19 |
| Validation and Access Control | AC-MT-20 to AC-MT-22 |

All acceptance criteria must produce a verifiable pass or fail result during testing.

---

# Overdue Tracking – Acceptance Criteria

This section defines testable acceptance criteria for the Overdue Tracking module (aligned with Plan v2.0).

## 1. Overdue Identification

### AC-OD-01: Identify Expired Active Loans as Overdue
**Related Requirements:** UR-OD-01, SR-OD-01, SR-OD-05, BR-05, BR-20, BR-41

- **Given:** An Active loan has a due date earlier than the current date.
- **When:** The system evaluates the current overdue loans.
- **Then:** The loan is identified as overdue and included in the current overdue list.

### AC-OD-02: Exclude Loans Due Today
**Related Requirements:** SR-OD-02, BR-20, BR-42

- **Given:** An unreturned loan has a due date equal to the current date.
- **When:** The system evaluates the current overdue loans.
- **Then:** The loan is not identified as overdue and is excluded from the overdue list.

### AC-OD-03: Exclude Loans with Future Due Dates
**Related Requirements:** SR-OD-02, BR-42

- **Given:** An unreturned loan has a due date later than the current date.
- **When:** The system evaluates the current overdue loans.
- **Then:** The loan is not identified as overdue and is excluded from the overdue list.

### AC-OD-04: Include Overdue Return Requested Loans
**Related Requirements:** SR-OD-01, SR-OD-04, BR-41, BR-43

- **Given:** An overdue Active loan exists.
- **When:** The Borrower requests a return and the loan status changes to Return Requested.
- **Then:** The loan remains in the current overdue list until the Laboratory Manager confirms its return.

### AC-OD-05: Exclude Returned Loans
**Related Requirements:** SR-OD-03, SR-OD-08, BR-44

- **Given:** An overdue loan exists in Active or Return Requested status.
- **When:** An authorized Laboratory Manager confirms its return.
- **Then:** The loan status becomes Returned and the loan is excluded from the current overdue list, even though its original due date has passed.

## 2. Overdue Monitoring and Access Control

### AC-OD-06: Manager Views Overdue Loan Details
**Related Requirements:** UR-OD-01, UR-OD-02, SR-OD-06, SR-OD-07, SR-OD-09, BR-46, BR-47

- **Given:** The system contains both overdue and non-overdue loans.
- **When:** An authorized Laboratory Manager opens the current overdue loan list.
- **Then:** The system displays all and only currently overdue loans, including loan ID, equipment details, borrower details, due date, and loan status. If no overdue loans exist, the list is empty.

### AC-OD-07: Reject Unauthorized Access to Overdue List
**Related Requirements:** SR-OD-09, SR-OD-10, BR-46

- **Given:** An authenticated Borrower or Maintenance Technician attempts to access the laboratory-wide overdue loan list.
- **When:** The user submits the request.
- **Then:** The system rejects the request with HTTP 403 and exposes no restricted overdue loan information.

### AC-OD-08: Derive Overdue Information Without Changing Stored Statuses
**Related Requirements:** SR-OD-01, SR-OD-02, SR-OD-05, SR-OD-11, BR-20, BR-41, BR-42, BR-45

- **Given:** An Active or Return Requested loan is due today and its return has not been confirmed.
- **When:** The current date advances to the day after its due date and the overdue list is queried again.
- **Then:** The loan is identified as overdue at query time without introducing a stored Overdue status or changing the existing loan and equipment statuses.

## 3. Overdue Acceptance Criteria Summary

| Category | Acceptance Criteria |
|---|---|
| Overdue Identification | AC-OD-01 to AC-OD-05 |
| Overdue Monitoring and Access Control | AC-OD-06 to AC-OD-08 |

All acceptance criteria must produce a verifiable pass or fail result during testing.
