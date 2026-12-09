# Equipment Status Transitions

This document defines the lifecycle statuses of equipment items and the valid transitions between them in the Equipment Loan and Maintenance Tracker.

## 1. Equipment Status Definitions

| Status | Description |
|---|---|
| Available | Equipment is available for borrowing. |
| Loaned | Equipment is currently borrowed by a student or staff member. |
| Maintenance | Equipment is undergoing maintenance and cannot be borrowed. |
| Retired | Equipment is permanently withdrawn from use and cannot be borrowed. |

## 2. Valid Status Transitions (EQ-08)

| ID | Current Status | New Status | Trigger / Condition | Performed By | Rules | Requirements |
|---|---|---|---|---|---|---|
| T-01 | Available | Loaned | A loan is successfully created. | System, on Borrower's loan request | BR-01, BR-04 | SR-EQ-19 |
| T-02 | Loaned | Available | The Laboratory Manager confirms a return with condition Good. | Laboratory Manager | BR-14 | SR-EQ-20 |
| T-03 | Loaned | Maintenance | The Laboratory Manager confirms a return with condition Damaged (D1). The system automatically closes the loan, creates an Open maintenance record (origin Damaged Return) and sets the status, all in one transaction. | System, triggered by the Laboratory Manager | BR-11, BR-08 | SR-EQ-29 |
| T-04 | Available | Maintenance | A Maintenance Technician manually creates a maintenance record for the equipment. | Maintenance Technician | BR-07 | SR-EQ-20 |
| T-05 | Maintenance | Available | The Maintenance Technician confirms the equipment is ready for use (D2). The system automatically completes the maintenance record and sets the status, all in one transaction. | System, triggered by the Maintenance Technician | BR-12, BR-08 | SR-EQ-30 |
| T-06 | Available | Retired | The Laboratory Manager retires the equipment (D3). | Laboratory Manager | BR-13 | SR-EQ-17 |
| T-07 | Maintenance | Retired | The Laboratory Manager retires unrepairable equipment (D3). Any open maintenance record is closed with outcome ClosedRetired. | Laboratory Manager | BR-13 | SR-EQ-17, SR-EQ-27 |

**Related cards:**
- **EQ-08 (KAN-44):** this table is the equipment state-transition table (plan section 5.2). It is consistent with the Equipment Lifecycle State Diagram in `docs/requirements/loan-diagrams.md`. Related: SR-EQ-20, SR-EQ-29, SR-EQ-30, AC-EQ-11, AC-EQ-21 to AC-EQ-24.
- **EQ-07 (KAN-43):** retirement of unrepairable equipment (D3) is covered by transitions T-06 and T-07. Related: UR-EQ-07, UR-EQ-08, SR-EQ-17, SR-EQ-18, SR-EQ-27, SR-EQ-28, BR-13, BR-EQ-03, AC-EQ-13 to AC-EQ-15 and AC-EQ-18 to AC-EQ-20.

## 3. Invalid Status Transitions

- Any transition not listed in section 2 must be rejected, and the current status is preserved (BR-06, BR-08, SR-EQ-20).
- Retired is a final status. No transition out of Retired is permitted.
- Loaned equipment cannot be retired directly (including Loaned → Retired).
- Equipment cannot be moved to Maintenance while it is Loaned; it must be returned first (BR-15).
- Only the Laboratory Manager can set equipment to Retired.
- Equipment in Maintenance or Retired status cannot be borrowed (BR-02).
- The Maintenance Technician cannot set equipment to Available as an independent manual edit. The change happens only through the D2 confirmation (T-05).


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