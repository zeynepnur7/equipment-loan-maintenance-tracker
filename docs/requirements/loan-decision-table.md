# Loan Creation – Decision Table

This decision table defines the system outcome for loan creation requests based on equipment status, active loan conflicts, and user borrowing limits.

| Condition / Action | R1 | R2 | R3 | R4 | R5 |
|---|---|---|---|---|---|
| **Equipment Status is Available** | Yes | Yes | No | No | Yes |
| **No Active Loan Exists for Equipment** | Yes | Yes | Yes | No | No |
| **Borrower Below Category Loan Limit** | Yes | No | Yes | Yes | Yes |
| **Outcome: Approve Loan & Set Equipment to Loaned** | **X** | | | | |
| **Outcome: Reject – Borrowing Limit Exceeded** | | **X** | | | |
| **Outcome: Reject – Equipment Unavailable** | | | **X** | **X** | |
| **Outcome: Reject – Double-Booking Conflict** | | | | | **X** |