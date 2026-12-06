# Equipment Status Transitions

This document defines the lifecycle statuses of equipment items and the valid transitions between them in the Equipment Loan and Maintenance Tracker.

## 1. Equipment Status Definitions

| Status | Description |
|---|---|
| Available | Equipment is available for borrowing. |
| Loaned | Equipment is currently borrowed by a student or staff member. |
| Maintenance | Equipment is undergoing maintenance and cannot be borrowed. |
| Retired | Equipment is permanently withdrawn from use and cannot be borrowed. |

## 2. Valid Status Transitions

| Current Status | New Status | Trigger | Performed By |
|---|---|---|---|
| Available | Loaned | A loan is created. | System (on Borrower's loan request) |
| Loaned | Available | The Laboratory Manager confirms the return with condition Good. | Laboratory Manager |
| Loaned | Maintenance | The Laboratory Manager confirms the return with condition Damaged (D1). The system automatically creates a maintenance record and sets the status in the same transaction. | System (automatic, triggered by Laboratory Manager) |
| Available | Maintenance | A Maintenance Technician manually starts maintenance. | Maintenance Technician |
| Maintenance | Available | The Maintenance Technician confirms the equipment is ready for use (D2). The system automatically completes the maintenance record and sets the status in the same transaction. | System (automatic, triggered by Maintenance Technician) |
| Available | Retired | The Laboratory Manager retires the equipment (D3). | Laboratory Manager |
| Maintenance | Retired | The Laboratory Manager retires unrepairable equipment (D3). Any open maintenance record is closed as ClosedRetired. | Laboratory Manager |

## 3. Invalid Status Transitions

- Retired equipment cannot transition to any other status.
- Loaned equipment cannot be retired while an active loan exists.
- Maintenance equipment cannot be borrowed.
- Retired equipment cannot be borrowed.
- Any status transition not explicitly listed as valid must be rejected by the system.
- Status changes must be performed by authorized roles.
- Equipment cannot be moved to Maintenance while it is Loaned; it must be returned first.
- Loaned equipment cannot be retired. Retirement is allowed only from Available or Maintenance.
- Only the Laboratory Manager can set equipment to Retired.
- Retired is a final status in the MVP.

## 4. Default Equipment Status

Newly registered equipment items must have the default status **Available**, provided that they are ready for use.

## 5. Status Management Rules

- Only authorized users can change equipment statuses.
- The system must validate each status transition before applying it.
- Invalid transitions must be rejected.
- Equipment status and loan status are managed separately.
- Overdue is derived from loan due dates; it is not an equipment status.
- Automatic transitions (D1 and D2) are performed in a single transaction. If any step fails, no change is applied.
- When equipment is retired from Maintenance, the open maintenance record is closed with outcome ClosedRetired.