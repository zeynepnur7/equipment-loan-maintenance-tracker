# Equipment Management – System Requirements

This document defines the functional system requirements for the Equipment Management module of the Equipment Loan and Maintenance Tracker.

## 1. Equipment Creation

| ID | System Requirement |
|---|---|
| SR-EQ-01 | The system shall allow authorized Laboratory Managers to create new equipment records. |
| SR-EQ-02 | The system shall require an equipment ID, name, category, and location when creating an equipment record. |
| SR-EQ-03 | The system shall generate or assign a unique equipment ID to each equipment record. |
| SR-EQ-04 | The system shall assign the default status Available to newly created equipment records. |
| SR-EQ-05 | The system shall reject the creation of an equipment record if its equipment ID already exists. |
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

## 6. General Rules

- All system requirements must be testable and traceable to relevant user requirements or business rules.
- Equipment status and loan status must be managed separately.
- Overdue is a loan status and must not be used as an equipment status.
- Equipment in Maintenance or Retired status must not be available for borrowing.