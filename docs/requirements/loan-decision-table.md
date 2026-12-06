# Loan & Return – Decision Tables

This document defines the decision tables for Loan Creation (DT-01) and Return Confirmation (DT-02) aligned with Plan v2.0.

## DT-01: Loan Creation

*(Y = condition true, N = condition false)*

| Condition / Outcome | R1 | R2 | R3 | R4 | R5 |
|---|---|---|---|---|---|
| **C1: Requester is an authenticated Borrower** | Y | Y | Y | Y | N |
| **C2: Equipment status is Available** | Y | N | Y | Y | — |
| **C3: Active loans below category limit** | Y | — | N | Y | — |
| **C4: Due date is valid (after today & within max duration)** | Y | — | — | N | — |
| **Outcome** | Create loan (Active); set equipment to Loaned | Reject (`EQUIPMENT_UNAVAILABLE`) | Reject (`LIMIT_REACHED`) | Reject (`INVALID_DUE_DATE`) | Reject (`FORBIDDEN`, 403) |

> **Concurrency Note:** If two simultaneous requests pass C1–C4 for the same Available item, the database partial unique index allows exactly one to succeed and rejects the second with `ALREADY_LOANED` or `EQUIPMENT_UNAVAILABLE`.

## DT-02: Return Confirmation

| Condition / Outcome | R1 | R2 | R3 | R4 |
|---|---|---|---|---|
| **C1: Requester is Laboratory Manager** | Y | Y | N | Y |
| **C2: Loan is open (Active or Return Requested)** | Y | Y | — | N |
| **C3: Recorded Condition** | Good | Damaged | — | — |
| **Outcome** | Loan `Returned`; Equipment `Available` | Atomically: Loan `Returned`, create `Open` Maintenance record, Equipment `Maintenance` | Reject (`FORBIDDEN`, 403) | Reject (`LOAN_NOT_OPEN`) |