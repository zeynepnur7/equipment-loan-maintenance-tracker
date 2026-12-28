# Equipment Management – Business Rules

This document defines the business rules governing equipment identification, availability, status management, and role-based permissions in the Equipment Loan and Maintenance Tracker. Shared rules (BR-01 to BR-18) follow the numbering of the team plan v2.0. Rules specific to equipment management use the prefix BR-EQ.

## 1. Equipment-Specific Rules

| ID | Business Rule |
|---|---|
| BR-EQ-01 | Every equipment item must have a unique Equipment ID, entered by the Laboratory Manager when the record is created (decision OD-EQ-01). |
| BR-EQ-02 | If a Serial Number is provided, it must be unique across equipment records. |
| BR-EQ-03 | Equipment may be permanently deleted only if its status is Available and it has no loan or maintenance history (for example, equipment registered by mistake). Retired equipment and equipment with historical records must never be deleted. Only Laboratory Managers may delete equipment. |
| BR-EQ-04 | Every equipment item must belong to exactly one equipment category. The category is free text (decision OD-EQ-02, change CHG-03). Student and Staff are borrower categories, not equipment categories. |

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
- Newly registered equipment must have the default status Available, provided it is ready for use.

## 6. Relationship with Other Business Rules

The following previously established rules remain applicable:

- BR-03: Maximum active loan limits depend on the user category.
- BR-05: A loan becomes overdue when its due date passes without a confirmed return.
- BR-06: Confirming a return closes the active loan.
- BR-09: A renewal must be rejected if another borrower is waiting for the same equipment.

---

# Loan & Return Management – Business Rules

## 1. Borrowing Limits & User Categories (Proposed Starting Values – Expands BR-03 & BR-09)

| User Category | Max Active Loans | Max Loan Duration | Renewals |
|---|---|---|---|
| Student | 2 | 7 days | 1 |
| Staff | 5 | 14 days | 1 |

## 2. Loan, Return, Renewal & Waiting Rules (Aligned with Plan v2.0)

| ID | Business Rule |
|---|---|
| BR-17 | A Borrower can only request a return; a return is closed only when the Laboratory Manager confirms it and records the condition as Good or Damaged. |
| BR-18 | Confirming a Good return closes the loan as Returned and sets the equipment status to Available. |
| BR-19 | (D1) Confirming a Damaged return atomically closes the loan as Returned, creates an Open maintenance record (origin Damaged Return), and sets the equipment status to Maintenance. If any step fails, none is applied. |
| BR-20 | A loan is overdue starting the day after its due date if unreturned; Overdue is derived at query time (D4), not stored as a loan status, and a loan returned on its due date is not overdue. |
| BR-21 | Renewal (v1): an Active, not-yet-overdue loan may be renewed once, extending the due date by the original period. Revised rule (v2, CHG-01): renewal is rejected if another user has an Open waiting request for the same equipment. |
| BR-22 | A Borrower may hold at most one Open waiting request per currently Loaned equipment item, and may not place a waiting request on an item they currently hold on loan. |
| BR-23 | Only authenticated Borrowers may create loans, renew their own loans, request returns, or add waiting requests; rejected operations leave all existing records unchanged. |

---

# Maintenance Management – Business Rules

This section defines the business rules governing maintenance operations, equipment availability, maintenance history, and role-based permissions (aligned with Plan v2.0).

## 1. Maintenance Record Creation

| ID | Business Rule |
|---|---|
| BR-24 | Only authorized Maintenance Technicians can manually create maintenance records for equipment with Available status (D2). A new maintenance record must not be created if the equipment already has an Open or InProgress maintenance record. |
| BR-25 | Every maintenance record must have a unique Maintenance ID and must be associated with an existing equipment item. |
| BR-26 | Newly created maintenance records must have Open status and a recorded maintenance origin. |
| BR-27 | Manual maintenance record creation with Open status and the associated equipment status change from Available to Maintenance must occur in a single atomic transaction, in accordance with BR-34. |

## 2. Maintenance Status and Workflow Rules

| ID | Business Rule |
|---|---|
| BR-28 | Maintenance record statuses are limited to Open, InProgress, Completed, and ClosedRetired. |
| BR-29 | Only authorized Maintenance Technicians can start, update, and complete ongoing maintenance records. |
| BR-30 | Maintenance completion requires confirmation from an authorized Maintenance Technician that the equipment is ready for use (D2). |
| BR-31 | Confirming equipment readiness must atomically transition the maintenance record from InProgress to Completed and the equipment status from Maintenance to Available. |
| BR-32 | Invalid maintenance record and equipment status transitions must be rejected. |
| BR-33 | Maintenance record statuses and equipment statuses must be managed separately. |
| BR-34 | If any step of an atomic maintenance transition fails, all affected records must remain unchanged. |

## 3. Equipment Retirement and Maintenance History

| ID | Business Rule |
|---|---|
| BR-35 | Only authorized Laboratory Managers can retire unusable equipment (D3). |
| BR-36 | When equipment in Maintenance status is retired, the equipment status must change to Retired and its ongoing maintenance record must transition from Open or InProgress to ClosedRetired in a single atomic transaction, in accordance with BR-34 (D3). |
| BR-37 | Maintenance records and their association with equipment must be preserved after maintenance completion or equipment retirement. |

## 4. Role-Based Permissions

| ID | Role | Permissions |
|---|---|---|
| BR-38 | Maintenance Technician | Can view equipment requiring maintenance, manually create maintenance records, update ongoing maintenance records, and confirm equipment readiness. Cannot retire equipment. |
| BR-39 | Laboratory Manager | Can view maintenance records, monitor equipment under maintenance, view maintenance history, and retire unusable equipment within authorized permissions. |
| BR-40 | Borrower | Cannot view internal maintenance records or notes, create, update, complete, or directly change maintenance record statuses. Can only view the equipment status. |

## 5. Relationship with Existing Business Rules

- BR-02: Equipment under maintenance cannot be borrowed.
- BR-07: Only authorized roles can change equipment and maintenance statuses.
- BR-EQ-03: Equipment can be permanently deleted only when it is Available and has no loan or maintenance history.
- BR-19: Confirming a damaged return automatically creates a maintenance record and changes the equipment status to Maintenance (D1).

---

# Overdue Tracking – Business Rules

This section defines the business rules governing overdue loan identification and monitoring (aligned with Plan v2.0).

## 1. Overdue Identification Rules

| ID | Business Rule |
|---|---|
| BR-41 | Loans in Active or Return Requested status are considered overdue when their due date is earlier than the current date. |
| BR-42 | Loans due today or on a future date must not be considered overdue. |
| BR-43 | A return request alone does not remove a loan from the current overdue list. |
| BR-44 | Returned loans must be excluded from the current overdue list. |
| BR-45 | Overdue identification must not change the associated equipment status. |

## 2. Overdue Monitoring and Permissions

| ID | Business Rule |
|---|---|
| BR-46 | Only authorized Laboratory Managers can access the laboratory-wide overdue loan list. |
| BR-47 | Laboratory Managers must be able to view equipment, borrower, due date, and loan status information for overdue loans. |

## 3. General Business Constraints

- BR-05 and BR-20 remain applicable to overdue identification.
- Overdue is derived loan information, not a separate stored loan status or equipment status.
- Historical overdue reporting, automatic notifications, and fines are outside the agreed MVP scope (D4).
- Unauthorized operations must be rejected without modifying existing records.
