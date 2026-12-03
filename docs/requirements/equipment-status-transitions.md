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

| Current Status | New Status | Condition |
|---|---|---|
| Available | Loaned | A loan is approved and recorded. |
| Available | Maintenance | Equipment requires maintenance. |
| Available | Retired | Equipment is permanently withdrawn from use. |
| Loaned | Available | The Laboratory Manager confirms the return and determines that the equipment is in good condition. |
| Loaned | Maintenance | The Laboratory Manager confirms the return and determines that the equipment requires maintenance. Borrowers cannot directly trigger this transition. |
| Maintenance | Available | Maintenance is completed and equipment is ready for use. |
| Maintenance | Retired | Equipment is determined to be unusable. |

## 3. Invalid Status Transitions

- Retired equipment cannot transition to any other status.
- Loaned equipment cannot be retired while an active loan exists.
- Maintenance equipment cannot be borrowed.
- Retired equipment cannot be borrowed.
- Any status transition not explicitly listed as valid must be rejected by the system.
- Status changes must be performed by authorized roles.

## 4. Default Equipment Status

Newly registered equipment items must have the default status **Available**, provided that they are ready for use.

## 5. Status Management Rules

- Only authorized users can change equipment statuses.
- The system must validate each status transition before applying it.
- Invalid transitions must be rejected.
- Equipment status and loan status are managed separately.
- Overdue is a loan status, not an equipment status.