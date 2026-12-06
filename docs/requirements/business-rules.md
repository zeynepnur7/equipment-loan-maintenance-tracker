# Equipment Management – Business Rules

This document defines the business rules governing equipment identification, availability, status management, and role-based permissions in the Equipment Loan and Maintenance Tracker. Shared rules (BR-01 to BR-18) follow the numbering of the team plan v2.0. Rules specific to equipment management use the prefix BR-EQ.

## 1. Equipment-Specific Rules

| ID | Business Rule |
|---|---|
| BR-EQ-01 | Every equipment item must have a unique Equipment ID. The generation method is pending team decision (OD-EQ-01). |
| BR-EQ-02 | If a Serial Number is provided, it must be unique across equipment records. |
| BR-EQ-03 | Equipment records with loan or maintenance history must not be permanently deleted. |
| BR-EQ-04 | Every equipment item must belong to exactly one equipment category. The category list is pending team approval (OD-EQ-02). Student and Staff are borrower categories, not equipment categories. |

## 2. Shared Rules Applied to Equipment

| ID | Business Rule |
|---|---|
| BR-01 | Only equipment with Available status can be loaned. |
| BR-02 | Equipment with Maintenance or Retired status cannot be allocated. |
| BR-04 | An equipment item cannot have more than one active loan at the same time. |
| BR-06 | Valid equipment statuses are Available, Loaned, Maintenance and Retired; transitions not listed in the status transition rules are rejected. |
| BR-07 | Only authorized roles may change equipment, loan and maintenance status. |
| BR-08 | A rejected operation leaves all existing records unchanged. |
| BR-11 | Confirming a Damaged return atomically closes the loan, creates a maintenance record and sets the equipment to Maintenance (D1). |
| BR-12 | When the Maintenance Technician confirms the equipment is ready for use, the system atomically completes the maintenance record and sets the equipment to Available (D2). |
| BR-13 | Only the Laboratory Manager may set equipment to Retired, and only from Available or Maintenance. An open maintenance record is closed with outcome ClosedRetired. Retired is final (D3). |
| BR-15 | Equipment cannot be moved into Maintenance while Loaned; it must be returned first. |

## 3. Role-Based Permission Rules

| ID | Role | Equipment-Related Permissions |
|---|---|---|
| BR-EQ-05 | Borrower | Can view equipment and its availability. Cannot create, update, retire, or change the status of equipment. |
| BR-EQ-06 | Laboratory Manager | Can create, view, update and retire equipment. Can view maintenance records. Cannot create or update maintenance records. |
| BR-EQ-07 | Maintenance Technician | Can view equipment and maintenance records. Can create manual maintenance records for Available equipment, update maintenance records and confirm equipment as ready for use. Cannot create, update or retire equipment records. |

## 4. General Business Constraints

- Retiring equipment means permanently withdrawing it from use while keeping its record in the system.
- Equipment status and loan status are managed separately.
- Overdue is a derived loan property, not an equipment status.
- Any status transition not explicitly defined as valid must be rejected.
- Newly registered equipment has the default status Available.