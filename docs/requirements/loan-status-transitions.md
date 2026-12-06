# Loan Status Transitions

This document defines the lifecycle statuses of loan records and the valid transitions between them in the Equipment Loan and Maintenance Tracker.

## 1. Loan Status Definitions

| Status | Description |
|---|---|
| Active | Equipment is currently borrowed and the due date has not passed. |
| Overdue | The due date has passed without a confirmed return by the Laboratory Manager. |
| Returned | The Laboratory Manager has confirmed the return and closed the loan. |

## 2. Valid Status Transitions

| Current Status | New Status | Condition |
|---|---|---|
| Active | Returned | Laboratory Manager confirms the return on or before the due date. |
| Active | Overdue | The current date passes the due date without a confirmed return. |
| Overdue | Returned | Laboratory Manager confirms the late return of the equipment. |

## 3. Invalid Status Transitions

- Returned loans cannot transition back to Active or Overdue.
- Overdue loans cannot transition back to Active.
- Any status transition not explicitly listed as valid must be rejected by the system.

## 4. Default Loan Status

Newly created loan records must have the default status **Active**.