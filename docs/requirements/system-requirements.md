# Equipment Management – System Requirements

This document defines the functional system requirements for the Equipment Management module of the Equipment Loan and Maintenance Tracker.

## 1. Equipment Creation

| ID | System Requirement |
|---|---|
| SR-EQ-01 | The system shall allow authorized Laboratory Managers to create new equipment records. |
| SR-EQ-02 | The system shall require an equipment ID, a name, a category, and a location when creating an equipment record. |
| SR-EQ-03 | The system shall ensure that each equipment record has a unique Equipment ID. The Equipment ID is entered by the Laboratory Manager when the record is created (decision OD-EQ-01). The system shall trim the ID, reject a blank ID or an ID longer than 64 characters, and reject duplicates. |
| SR-EQ-04 | The system shall assign the default status Available to newly created equipment records. |
| SR-EQ-05 | The system shall reject the creation of an equipment record if its Equipment ID already exists. |
| SR-EQ-06 | The system shall reject equipment records with missing or invalid required fields. |

## 2. Equipment Viewing and Searching

| ID | System Requirement |
|---|---|
| SR-EQ-07 | The system shall allow authorized users to view equipment records. |
| SR-EQ-08 | The system shall display equipment details, including equipment ID, name, category, description, status, and location. |
| SR-EQ-09 | The system shall allow users to search for equipment by its name or equipment ID. |
| SR-EQ-10 | The system shall allow users to filter equipment records by status. |
| SR-EQ-11 | The system shall allow users to filter equipment records by category. |
| SR-EQ-12 | The system shall allow Borrowers to view available equipment and its details. |

## 3. Equipment Updating

| ID | System Requirement |
|---|---|
| SR-EQ-13 | The system shall allow authorized Laboratory Managers to update equipment information. |
| SR-EQ-14 | The system shall validate updated information before saving changes. |
| SR-EQ-15 | The system shall reject updates that result in missing required fields or invalid values. |
| SR-EQ-16 | The system shall automatically update the last modification date and time when an equipment record is changed. |

## 4. Equipment Retirement

| ID | System Requirement |
|---|---|
| SR-EQ-17 | The system shall allow only the Laboratory Manager to set equipment to Retired, and only when the equipment status is Available or Maintenance. |
| SR-EQ-18 | The system shall reject retirement of equipment whose status is Loaned or that has an active loan. |
| SR-EQ-19 | The system shall prevent retired equipment from being borrowed. |
| SR-EQ-20 | The system shall reject status transitions that are not defined as valid in the equipment status transition rules, including any transition out of Retired. |
| SR-EQ-27 | When equipment is retired from Maintenance, the system shall close any open maintenance record with the outcome ClosedRetired. |
| SR-EQ-28 | The system shall keep the record of retired equipment in the system and shall not delete it. |

## 4a. Automatic Status Transitions (D1, D2)
| ID | System Requirement |
|---|---|
| SR-EQ-29 | When the Laboratory Manager confirms a Damaged return, the system shall automatically set the equipment status from Loaned to Maintenance in the same atomic transaction in which the loan is closed and an Open maintenance record (origin Damaged Return) is created. If any step fails, no change shall be applied. The Laboratory Manager shall not be required to create the maintenance record manually. |
| SR-EQ-30 | When the Maintenance Technician confirms that equipment is ready for use, the system shall automatically complete the maintenance record and set the equipment status from Maintenance to Available in one atomic transaction. If either step fails, no change shall be applied. The Technician shall not change the equipment status as an independent manual operation. |

## 5. Validation and Access Control

| ID | System Requirement |
|---|---|
| SR-EQ-21 | The system shall reject with 403 any equipment operation not permitted by the authorization matrix: Borrowers and Maintenance Technicians cannot create, update or retire equipment records; Laboratory Managers cannot create or update maintenance records; a Maintenance Technician cannot change equipment status except through creating a manual maintenance record for Available equipment or confirming readiness (D2). |
| SR-EQ-22 | The system shall display an appropriate error message when an equipment operation fails due to invalid input or insufficient permissions. |
| SR-EQ-23 | The system shall ensure that equipment status values are limited to Available, Loaned, Maintenance, and Retired. |

## 6. Additional Business Rule Enforcement

| ID | System Requirement |
|---|---|
| SR-EQ-24 | The system shall reject the creation or update of an equipment record if its Serial Number duplicates the Serial Number of another equipment record, when a Serial Number is provided. |
| SR-EQ-25 | The system shall allow permanent deletion of an equipment record only if its status is Available and it has no loan or maintenance history, and only by a Laboratory Manager. Any other deletion attempt shall be rejected and the record and its history shall be preserved. |
| SR-EQ-26 | The system shall require a non-blank equipment category of at most 100 characters when an equipment record is created or updated. The category is free text and there is no fixed category list (decision OD-EQ-02, change CHG-03). |

## 7. General Rules

- All system requirements must be testable and traceable to relevant user requirements or business rules.
- Equipment status and loan status must be managed separately.
- Overdue is derived from loan due dates and must not be used as an equipment status.
- Equipment in Maintenance or Retired status must not be available for borrowing.

---

# Loan & Return Management – System Requirements

This section defines the functional system requirements for the Loan & Return Management module (aligned with Plan v2.0).

## 1. Loan Creation & Validation

| ID | System Requirement |
|---|---|
| SR-LN-01 | The system shall allow only authenticated Borrowers to create a loan record for an Available equipment item and reject other roles with 403 Forbidden. |
| SR-LN-02 | The system shall automatically generate a unique Loan ID and record the borrower ID, equipment ID, loan date, and due date, and set the equipment status to Loaned in one transaction. |
| SR-LN-03 | The system shall reject a loan request if the equipment status is not Available (Loaned, Maintenance, or Retired) and guarantee at most one active loan per equipment item, including under simultaneous requests. |
| SR-LN-04 | The system shall verify the Borrower's active loan count against their user category limit and reject the loan if the limit is reached. |
| SR-LN-05 | The system shall validate that the due date is after the loan date and within the Borrower's category maximum duration, rejecting invalid due dates. |

## 2. Viewing Loans

| ID | System Requirement |
|---|---|
| SR-LN-06 | The system shall allow Borrowers to view only their own active and historical loan records. |
| SR-LN-07 | The system shall allow Laboratory Managers to view all active loan records, including loan ID, equipment ID, borrower ID, loan date, due date, and loan status. |

## 3. Return Workflow

| ID | System Requirement |
|---|---|
| SR-LN-08 | The system shall allow a Borrower to request the return of their own Active loan (transitioning it to Return Requested) and allow only the Laboratory Manager to confirm the return, recording the return date and condition (Good or Damaged). |
| SR-LN-09 | On a Good return confirmation, the system shall close the loan as Returned and set the equipment status to Available. |
| SR-LN-10 | On a Damaged return confirmation (D1), the system shall in one atomic transaction close the loan as Returned, create a maintenance record (status Open, origin Damaged Return), and set the equipment status to Maintenance; if any step fails, no changes shall be applied. |
| SR-LN-11 | The system shall reject return confirmation attempts for non-existent loans, already Returned loans, or invalid condition values. |

## 4. Waiting Requests & Renewals

| ID | System Requirement |
|---|---|
| SR-LN-12 | The system shall allow a Borrower to create one Open waiting request per equipment item that is currently Loaned, not for an item they themselves have on loan, and reject duplicate waiting requests. |
| SR-LN-13 | The system shall allow a Borrower to renew an Active, not-yet-overdue loan once by its original period (v1); under planned change CHG-01 (v2), the system shall reject renewal if another user has an Open waiting request for the same equipment, preserving the original due date. |

## 5. Access Control & Error Handling

| ID | System Requirement |
|---|---|
| SR-LN-14 | The system shall enforce the role authorization matrix on all loan, return, renewal, and waiting-request operations, returning clear error codes and messages while leaving existing records unchanged on rejection. |

---

# Maintenance Management – System Requirements

This section defines the functional system requirements for the Maintenance Management module (aligned with Plan v2.0).

## 1. Maintenance Record Creation

| ID | System Requirement |
|---|---|
| SR-MT-01 | The system shall allow authorized Maintenance Technicians to manually create maintenance records only for Available equipment requiring inspection or repair (D2). The system shall reject the creation of a new maintenance record if the equipment already has an Open or InProgress maintenance record. |
| SR-MT-02 | The system shall automatically generate a unique Maintenance ID and associate each maintenance record with an existing equipment item. |
| SR-MT-03 | The system shall assign Open status to newly created maintenance records and record their origin. |
| SR-MT-04 | When a Laboratory Manager confirms a damaged equipment return, the system shall automatically create a maintenance record in accordance with SR-LN-10 (D1). |
| SR-MT-05 | The system shall create the manual maintenance record with Open status and change the associated equipment status from Available to Maintenance in a single atomic transaction, in accordance with SR-MT-22. |

## 2. Maintenance Record Viewing

| ID | System Requirement |
|---|---|
| SR-MT-06 | The system shall allow authorized Maintenance Technicians to view equipment requiring maintenance and its associated maintenance records. |
| SR-MT-07 | The system shall allow Laboratory Managers to view maintenance records and equipment maintenance history. |
| SR-MT-08 | The system shall allow Laboratory Managers to view equipment currently in Maintenance status. |

## 3. Maintenance Record Updating and Completion

| ID | System Requirement |
|---|---|
| SR-MT-09 | The system shall allow authorized Maintenance Technicians to start maintenance activities by transitioning a maintenance record from Open to InProgress. |
| SR-MT-10 | The system shall allow authorized Maintenance Technicians to update maintenance descriptions, findings, and notes for ongoing maintenance records. |
| SR-MT-11 | When an authorized Maintenance Technician confirms equipment readiness, the system shall atomically transition the maintenance record from InProgress to Completed and change the equipment status from Maintenance to Available (D2). |
| SR-MT-12 | The system shall reject invalid maintenance record status transitions. |
| SR-MT-13 | The system shall record the completion date and time when a maintenance record is completed. |

## 4. Equipment Retirement and Maintenance History

| ID | System Requirement |
|---|---|
| SR-MT-14 | The system shall allow authorized Laboratory Managers to retire unusable equipment in accordance with the equipment retirement rules (D3). |
| SR-MT-15 | When equipment in Maintenance status is retired, the system shall change the equipment status to Retired and transition its ongoing maintenance record from Open or InProgress to ClosedRetired in a single atomic transaction, in accordance with SR-MT-22 (D3). |
| SR-MT-16 | The system shall preserve maintenance records and their association with equipment after maintenance completion or equipment retirement. |
| SR-MT-17 | The system shall prevent equipment in Maintenance status from being borrowed, in accordance with SR-LN-03. |

## 5. Validation and Access Control

| ID | System Requirement |
|---|---|
| SR-MT-18 | The system shall validate required maintenance record fields before saving a new or updated record. |
| SR-MT-19 | The system shall prevent unauthorized users from creating, updating, or completing maintenance records. |
| SR-MT-20 | The system shall return HTTP 403 for maintenance operations denied by the authorization matrix and leave existing records unchanged. |
| SR-MT-21 | The system shall manage maintenance record statuses separately from equipment statuses. |
| SR-MT-22 | If any step of an atomic maintenance transition fails, the system shall leave all affected records unchanged. |

## 6. General Rules

- Maintenance record statuses are Open, InProgress, Completed, and ClosedRetired.
- Equipment status and maintenance record status are separate concepts.
- Damaged return processing must comply with SR-LN-10.
- Only authorized Maintenance Technicians can manually create maintenance records and confirm equipment readiness.
- Equipment retirement is restricted to authorized Laboratory Managers.
- Maintenance history must be preserved.

---

# Overdue Tracking – System Requirements

This section defines the functional system requirements for the Overdue Tracking module (aligned with Plan v2.0).

## 1. Overdue Identification

| ID | System Requirement |
|---|---|
| SR-OD-01 | The system shall identify a loan as overdue when its due date is earlier than the current date and its return has not been confirmed. |
| SR-OD-02 | The system shall exclude loans whose due date is equal to or later than the current date from the overdue list. |
| SR-OD-03 | The system shall exclude Returned loans from the current overdue list. |
| SR-OD-04 | The system shall include overdue loans in Return Requested status until their return is confirmed. |
| SR-OD-05 | The system shall derive overdue information from the loan due date and return status without introducing a separate stored Overdue status. |

## 2. Overdue Loan Viewing

| ID | System Requirement |
|---|---|
| SR-OD-06 | The system shall allow authorized Laboratory Managers to view all currently overdue loans. |
| SR-OD-07 | The system shall display the loan ID, equipment details, borrower details, due date, and loan status for each overdue loan. |
| SR-OD-08 | The system shall remove a loan from the current overdue list once its return is confirmed. |

## 3. Access Control and Scope

| ID | System Requirement |
|---|---|
| SR-OD-09 | The system shall restrict access to the laboratory-wide overdue loan list to authorized Laboratory Managers. |
| SR-OD-10 | The system shall return HTTP 403 when an unauthorized authenticated user attempts to access the laboratory-wide overdue loan list. |
| SR-OD-11 | The system shall identify overdue loans without changing the associated equipment status. |

## 4. General Rules

- Overdue is derived information, not a separate equipment or stored loan status.
- Loans due today are not considered overdue.
- Return Requested loans may remain overdue until their return is confirmed.
- Returned loans are excluded from the current overdue list.
- Historical overdue reporting, automatic notifications, and fines are outside the agreed MVP scope (D4).
