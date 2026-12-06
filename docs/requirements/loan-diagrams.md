# Loan & Return Management – Domain Models

This document contains the versioned Mermaid Class Diagram (Loan & Return core domain) and Loan State Diagram aligned with Plan v2.0.

**Related Requirements:** UR-02, UR-03, UR-05, SR-03 to SR-09, SR-15, SR-16, BR-03 to BR-18

## 1. Core Domain Class Diagram (Loan & Return Focus)

```mermaid
classDiagram
    class User {
        +String userId
        +String name
        +UserRole role
        +UserCategory category
        +int getMaxActiveLoans()
        +int getMaxLoanDays()
    }

    class Equipment {
        +String equipmentId
        +String name
        +EquipmentCategory category
        +EquipmentStatus status
        +String location
    }

    class Loan {
        +String loanId
        +String equipmentId
        +String borrowerId
        +LoanStatus status
        +Date loanDate
        +Date dueDate
        +Date returnDate
        +ReturnCondition returnCondition
        +String confirmedByManagerId
        +boolean renewed
        +boolean isOverdue(Date currentDate)
        +void requestReturn()
        +void confirmReturn(String managerId, ReturnCondition condition, Date returnDate)
        +void renew(int extensionDays)
    }

    class WaitingRequest {
        +String waitingRequestId
        +String equipmentId
        +String borrowerId
        +WaitingStatus status
        +DateTime createdAt
    }

    class MaintenanceRecord {
        +String maintenanceId
        +String equipmentId
        +String sourceLoanId
        +MaintenanceStatus status
        +String origin
    }

    User "1" --> "0..*" Loan : borrows
    User "1" --> "0..*" WaitingRequest : submits
    Equipment "1" --> "0..*" Loan : loaned in (at most 1 open)
    Equipment "1" --> "0..*" WaitingRequest : queued for
    Loan "0..1" --> "0..1" MaintenanceRecord : triggers on Damaged return (D1)
```

## 2. Loan Lifecycle State Diagram

```mermaid
stateDiagram-v2
    [*] --> Active : Borrower creates loan\n(Equipment Available, within limit)

    Active --> Active : Borrower renews once\n(not overdue; CHG-01: no Open waiting request)
    Active --> ReturnRequested : Borrower requests return
    Active --> Returned : Manager confirms return directly\n(Good -> Available | Damaged -> Maintenance + Open Record)
    ReturnRequested --> Returned : Manager confirms return\n(Good -> Available | Damaged -> Maintenance + Open Record)

    Returned --> [*]

    note right of Active
        Overdue is derived at query time
        (status != Returned && today > dueDate).
        Not a stored state (ADR-02, D4).
    end note
```