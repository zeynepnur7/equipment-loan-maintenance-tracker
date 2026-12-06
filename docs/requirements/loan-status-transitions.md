# Loan Status Transitions

This document defines the lifecycle statuses of loan records and the valid transitions between them in the Equipment Loan and Maintenance Tracker (aligned with Plan v2.0).

## 1. Loan Status Definitions

| Status | Description |
|---|---|
| Active | Equipment is currently borrowed by a Borrower. |
| Return Requested | The Borrower has requested to return the equipment; awaiting Laboratory Manager confirmation. |
| Returned | The Laboratory Manager has confirmed the return, recorded the condition (Good or Damaged), and closed the loan. |

> **Note (ADR-02):** Overdue is **derived at query time** (unreturned loans whose due date is before the current date) and is not a stored loan status.

## 2. Valid Status Transitions

| Current Status | New Status | Trigger and Actor |
|---|---|---|
| Active | Return Requested | Borrower requests return of their own active loan. |
| Return Requested | Returned | Laboratory Manager confirms return and records condition (Good or Damaged). |
| Active | Returned | Laboratory Manager confirms return directly and records condition (Good or Damaged). |

## 3. Invalid Status Transitions

- Returned loans cannot transition back to Active or Return Requested.
- Return Requested loans cannot transition back to Active.
- Any status transition not explicitly listed as valid must be rejected by the system.

## 4. Default Loan Status

Newly created loan records must have the default status **Active**.