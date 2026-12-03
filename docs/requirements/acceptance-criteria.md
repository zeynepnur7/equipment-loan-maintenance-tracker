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