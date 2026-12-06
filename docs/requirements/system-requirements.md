# Equipment Management – System Requirements

This document defines the functional system requirements for the Equipment Management module of the Equipment Loan and Maintenance Tracker.

## 1. Equipment Creation

| ID | System Requirement |
|---|---|
| SR-EQ-01 | The system shall allow authorized Laboratory Managers to create new equipment records. |
| SR-EQ-02 | The system shall require a name, category, and location when creating an equipment record. |
| SR-EQ-03 | The system shall ensure that each equipment record has a unique Equipment ID. The generation method (system-generated or manually entered) is pending team decision (OD-EQ-01). |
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
| SR-EQ-25 | The system shall prevent the permanent deletion of equipment records that have maintenance history. |
| SR-EQ-26 | The system shall reject the creation or update of an equipment record if its category is not in the equipment category list approved by the team (list pending approval, OD-EQ-02). |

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