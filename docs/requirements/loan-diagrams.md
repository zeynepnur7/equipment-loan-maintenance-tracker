# Loan & Return Management – Domain Models

This document contains the versioned Mermaid Class Diagram, Equipment Lifecycle State Diagram, Loan Lifecycle State Diagram, and Sequence Diagram SD-01 aligned with Plan v2.0.

**Related Requirements:** UR-02, UR-03, UR-05, UR-06, UR-08, SR-02 to SR-09, SR-11, SR-12, SR-15, SR-16, SR-17, BR-01 to BR-18, ADR-02, ADR-04, NFR-02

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
        +String description
        +EquipmentStatus status
        +String location
        +String serialNumber
        +DateTime createdAt
        +DateTime updatedAt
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
        +String description
        +MaintenanceStatus status
        +MaintenanceOrigin origin
        +String loanId
        +String technicianId
        +DateTime startDate
        +DateTime completionDate
        +String notes
        +DateTime createdAt
        +DateTime updatedAt
    }

    User "1" --> "0..*" Loan : borrows
    User "1" --> "0..*" WaitingRequest : submits
    Equipment "1" --> "0..*" Loan : loaned in (at most 1 open)
    Equipment "1" --> "0..*" WaitingRequest : queued for
    Equipment "1" --> "0..*" MaintenanceRecord : has
    Loan "0..1" --> "0..1" MaintenanceRecord : triggers on Damaged return (D1)
```
**Note:** Equipment attributes follow `docs/requirements/equipment-attributes.md` and MaintenanceRecord attributes follow `docs/requirements/maintenance-attributes.md`. The Equipment ID is entered by the Laboratory Manager and the equipment category is free text (team decisions OD-EQ-01 and OD-EQ-02, see CHG-03).

## 2. Equipment Lifecycle State Diagram

**Related Requirements:** UR-04, UR-05, UR-06, UR-08, SR-02, SR-06, SR-08, SR-09, SR-11, SR-12, BR-01, BR-02, BR-06, BR-11 to BR-15

```mermaid
stateDiagram-v2
    [*] --> Available : Equipment created (Manager)

    Available --> Loaned : Loan created (Borrower)
    Loaned --> Available : Good return confirmed (Manager)
    Loaned --> Maintenance : Damaged return confirmed (Manager; system automatic, D1)
    Available --> Maintenance : Manual maintenance started (Technician)
    Maintenance --> Available : Ready for use confirmed (Technician - D2)
    Available --> Retired : Retired by Manager (D3)
    Maintenance --> Retired : Retired as unrepairable (Manager - D3)

    Retired --> [*]

    note right of Retired
        Retired is final (no outgoing transitions).
        Any transition not shown, including Loaned to Retired,
        is rejected (BR-06).
    end note
```

## 3. Loan Lifecycle State Diagram

**Related Requirements:** UR-02, UR-03, UR-05, SR-03 to SR-09, SR-13, SR-16, BR-03, BR-04, BR-05, BR-10, BR-11, BR-14, BR-16, BR-17, BR-18, ADR-02

```mermaid
stateDiagram-v2
    [*] --> Active : Borrower creates loan<br/>(Equipment Available, within limit)

    Active --> Active : Borrower renews once<br/>(not overdue, CHG-01 no Open waiting request)
    Active --> ReturnRequested : Borrower requests return
    Active --> Returned : Manager confirms return directly<br/>(Good = Available / Damaged = Maintenance + Open Record)
    ReturnRequested --> Returned : Manager confirms return<br/>(Good = Available / Damaged = Maintenance + Open Record)

    Returned --> [*]

    note right of Active
        Overdue is derived at query time
        (status != Returned && today > dueDate).
        Not a stored state (ADR-02, D4).
    end note
```

## 4. Sequence Diagram – SD-01: Create Loan

**Related Requirements:** UR-02, SR-03, SR-04, SR-05, SR-06, SR-17, BR-01 to BR-04, BR-08, FS-01, DT-01, ADR-04, NFR-02

```mermaid
sequenceDiagram
    autonumber
    actor User as Borrower / Requester
    participant Auth as AuthFilter
    participant Ctrl as LoanController
    participant Svc as LoanService
    participant DB as PostgreSQL (Repos)

    User->>Auth: POST /api/loans {equipmentId, dueDate}

    alt Requester is not an authenticated Borrower
        Auth-->>User: 403 FORBIDDEN (no data changed)
    else Authenticated Borrower
        Auth->>Ctrl: Forward request (borrowerId, category)
        Ctrl->>Svc: createLoan(borrowerId, equipmentId, dueDate)

        Svc->>DB: Fetch equipment status & borrower active loan count (status IN Active, ReturnRequested)
        DB-->>Svc: Equipment(status), activeLoanCount

        alt Equipment status != Available (Loaned / Maintenance / Retired)
            Svc-->>Ctrl: Throw EquipmentUnavailableException
            Ctrl-->>User: 409 EQUIPMENT_UNAVAILABLE (no data changed)
        else activeLoanCount >= categoryLimit (includes Active & ReturnRequested)
            Svc-->>Ctrl: Throw LimitReachedException
            Ctrl-->>User: 409 LIMIT_REACHED (no data changed)
        else dueDate <= today OR dueDate > today + maxLoanDuration
            Svc-->>Ctrl: Throw InvalidDueDateException
            Ctrl-->>User: 400 INVALID_DUE_DATE (no data changed)
        else All preconditions pass
            Note over Svc,DB: Single atomic transaction (SR-06)
            Svc->>DB: BEGIN TX
            Svc->>DB: INSERT Loan (status = Active)
            Note right of DB: Partial unique index on Loan(equipmentId)<br/>WHERE status IN ('Active', 'ReturnRequested') (ADR-04)

            alt Unique index check succeeds
                Svc->>DB: UPDATE Equipment SET status = 'Loaned'
                Svc->>DB: COMMIT TX
                DB-->>Svc: Committed Loan
                Svc-->>Ctrl: LoanDTO (Active)
                Ctrl-->>User: 201 Created (Loan Active, Equipment Loaned)
            else Concurrent request won (Unique constraint violation)
                DB-->>Svc: UniqueConstraintViolation
                Svc->>DB: ROLLBACK TX
                Svc-->>Ctrl: Throw AlreadyLoanedException
                Ctrl-->>User: 409 ALREADY_LOANED (no data changed)
            end
        end
    end
```