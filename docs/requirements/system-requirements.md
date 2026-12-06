# Equipment Management – System Requirements

This document defines the functional system requirements for the Equipment Management module of the Equipment Loan and Maintenance Tracker.

## 1. Equipment Creation

| ID | System Requirement |
|---|---|
| SR-EQ-01 | The system shall allow authorized Laboratory Managers to create new equipment records. |
| SR-EQ-02 | The system shall require a name, category, and location when creating an equipment record. |
| SR-EQ-03 | The system shall automatically generate a unique Equipment ID for each new equipment record. |
| SR-EQ-04 | The system shall assign the default status Available to newly created equipment records. |
| SR-EQ-05 | The system shall ensure that each generated Equipment ID is unique and reject an equipment record if an ID collision occurs. |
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
| SR-EQ-17 | The system shall allow authorized Laboratory Managers to retire equipment that is no longer usable. |
| SR-EQ-18 | The system shall prevent equipment from being retired while it has an active loan. |
| SR-EQ-19 | The system shall prevent retired equipment from being borrowed. |
| SR-EQ-20 | The system shall reject status transitions that are not defined as valid in the equipment status transition rules. |

## 5. Validation and Access Control

| ID | System Requirement |
|---|---|
| SR-EQ-21 | The system shall prevent unauthorized users from creating, updating, or retiring equipment records. |
| SR-EQ-22 | The system shall display an appropriate error message when an equipment operation fails due to invalid input or insufficient permissions. |
| SR-EQ-23 | The system shall ensure that equipment status values are limited to Available, Loaned, Maintenance, and Retired. |

## 6. Additional Business Rule Enforcement

| ID | System Requirement |
|---|---|
| SR-EQ-24 | The system shall reject the creation or update of an equipment record if its Serial Number duplicates the Serial Number of another equipment record, when a Serial Number is provided. |
| SR-EQ-25 | The system shall prevent the permanent deletion of equipment records that have maintenance history. |
| SR-EQ-26 | The system shall reject the creation or update of an equipment record if its category is not one of the predefined category values. |

## 7. General Rules

- All system requirements must be testable and traceable to relevant user requirements or business rules.
- Equipment status and loan status must be managed separately.
- Overdue is a loan status and must not be used as an equipment status.
- Equipment in Maintenance or Retired status must not be available for borrowing.

---

# Loan & Return Management – System Requirements

This section defines the functional system requirements for the Loan & Return Management module.

## 1. Loan Creation & Validation

| ID | System Requirement |
|---|---|
| SR-LN-01 | The system shall allow authorized Borrowers or Laboratory Managers to create a loan record for an Available equipment item. |
| SR-LN-02 | The system shall automatically generate a unique Loan ID and record the borrower ID, equipment ID, loan date, and due date upon loan creation. |
| SR-LN-03 | The system shall reject a loan request if the equipment status is Loaned, Maintenance, or Retired, or if an Active loan already exists for that item. |
| SR-LN-04 | The system shall verify the Borrower's active loan count against their user category limit and reject the loan if the limit would be exceeded. |
| SR-LN-05 | The system shall automatically calculate the due date based on the Borrower's user category and reject any loan with a due date earlier than or equal to the loan date. |
| SR-LN-06 | The system shall automatically update the equipment status from Available to Loaned when a loan is created. |

## 2. Viewing Active Loans

| ID | System Requirement |
|---|---|
| SR-LN-07 | The system shall allow Borrowers to view their own active and historical loan records. |
| SR-LN-08 | The system shall allow Laboratory Managers to view all active loan records, including loan ID, equipment ID, borrower ID, loan date, due date, and loan status. |

## 3. Return Workflow

| ID | System Requirement |
|---|---|
| SR-LN-09 | The system shall allow authorized Laboratory Managers to confirm the return of an Active or Overdue loan. |
| SR-LN-10 | The system shall record the return date and update the loan status to Returned upon return confirmation. |
| SR-LN-11 | The system shall update the equipment status from Loaned to Available (good condition) or Maintenance (requires repair) upon return confirmation by the Laboratory Manager. |
| SR-LN-12 | The system shall reject return attempts for non-existent loans or loans that already have Returned status. |

## 4. Access Control & Error Handling

| ID | System Requirement |
|---|---|
| SR-LN-13 | The system shall prevent Borrowers from directly confirming returns or manually altering loan statuses. |
| SR-LN-14 | The system shall display an appropriate error message when a loan or return operation fails due to limit violations, invalid state, or insufficient permissions. |