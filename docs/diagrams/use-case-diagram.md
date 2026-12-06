# Use Case Diagram

**Jira:** KAN-38 | **Related requirements:** UR-01 to UR-08 | **Authorization source:** Project Plan v2.0, section 4

## 1. Diagram

```mermaid
flowchart LR
    B["Borrower"]
    M["Laboratory Manager"]
    T["Maintenance Technician"]

    subgraph SYS["Equipment Loan and Maintenance Tracker"]
        UC01(["UC-01 View equipment and availability"])
        UC02(["UC-02 Borrow equipment"])
        UC03(["UC-03 Renew loan"])
        UC04(["UC-04 Request return"])
        UC05(["UC-05 Add waiting request"])
        UC06(["UC-06 Create, view and update equipment"])
        UC07(["UC-07 Retire equipment"])
        UC08(["UC-08 Confirm return and condition"])
        UC09(["UC-09 View overdue loans"])
        UC10(["UC-10 View maintenance records"])
        UC11(["UC-11 Create manual maintenance record"])
        UC12(["UC-12 Update maintenance record"])
        UC13(["UC-13 Confirm equipment ready for use"])
        UC14(["Create maintenance record automatically"])
    end

    B --- UC01
    B --- UC02
    B --- UC03
    B --- UC04
    B --- UC05

    M --- UC01
    M --- UC06
    M --- UC07
    M --- UC08
    M --- UC09
    M --- UC10

    T --- UC01
    T --- UC10
    T --- UC11
    T --- UC12
    T --- UC13

    UC14 -. "extend: Damaged return (D1)" .-> UC08
```

## 2. Use Case Table

| ID | Use Case | Actor | Requirement |
|---|---|---|---|
| UC-01 | View equipment and availability | Borrower, Manager, Technician | UR-01 |
| UC-02 | Borrow equipment | Borrower | UR-02 |
| UC-03 | Renew loan | Borrower | UR-03 |
| UC-04 | Request return | Borrower | UR-05 (return workflow) |
| UC-05 | Add waiting request | Borrower | UR-03 (waiting request rule) |
| UC-06 | Create, view and update equipment | Manager | UR-04 |
| UC-07 | Retire equipment (Available or Maintenance, D3) | Manager | UR-08 |
| UC-08 | Confirm return and condition (Good or Damaged, D1) | Manager | UR-05 |
| UC-09 | View overdue loans | Manager | UR-07 |
| UC-10 | View maintenance records | Manager, Technician | UR-06 |
| UC-11 | Create manual maintenance record (equipment Available) | Technician | UR-06 |
| UC-12 | Update maintenance record | Technician | UR-06 |
| UC-13 | Confirm equipment ready for use (D2) | Technician | UR-06 |

## 3. Notes

- The diagram shows which actor can start which use case. It does not replace the authorization matrix or the acceptance criteria.
- The automatic creation of a maintenance record on a Damaged return is performed by the system as part of UC-08 (D1); the Manager does not create it manually.
- Confirming equipment ready for use (UC-13) automatically completes the maintenance record and sets the equipment to Available (D2).
- The equipment lifecycle is shown in the Equipment Lifecycle State Diagram in `docs/diagrams/loan-diagrams.md`.
- Equipment-specific use cases are detailed by the requirements in `docs/requirements/` (UR-EQ, SR-EQ, AC-EQ).