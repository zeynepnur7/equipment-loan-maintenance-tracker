# Use Case Diagram

**Jira:** KAN-38 | **Authorization source:** Project Plan v2.0, section 4

## 1. Diagram

![Use Case Diagram](use-case-diagram.png)

Mermaid source (rendered on GitHub; the PNG above is an export of the same diagram):

```mermaid
flowchart LR
    B["Borrower"]
    M["Laboratory Manager"]
    T["Maintenance Technician"]

    subgraph SYS["Equipment Loan and Maintenance Tracker"]
        UC01(["UC-01 View equipment and availability"])
        UC02(["UC-02 Borrow equipment"])
        UC03(["UC-03 View own loans"])
        UC04(["UC-04 View borrowing limit and due date"])
        UC05(["UC-05 Renew loan"])
        UC06(["UC-06 Request return"])
        UC07(["UC-07 Add waiting request"])
        UC08(["UC-08 Create, view and update equipment"])
        UC09(["UC-09 Retire equipment"])
        UC10(["UC-10 Confirm return and condition (D1)"])
        UC11(["UC-11 View all active loans"])
        UC12(["UC-12 View overdue loans"])
        UC13(["UC-13 View equipment and maintenance records"])
        UC14(["UC-14 Create manual maintenance record"])
        UC15(["UC-15 Update maintenance record (incl. start maintenance)"])
        UC16(["UC-16 Confirm equipment ready for use (D2)"])
    end

    B --- UC01
    B --- UC02
    B --- UC03
    B --- UC04
    B --- UC05
    B --- UC06
    B --- UC07

    M --- UC01
    M --- UC08
    M --- UC09
    M --- UC10
    M --- UC11
    M --- UC12
    M --- UC13

    T --- UC01
    T --- UC13
    T --- UC14
    T --- UC15
    T --- UC16
```

## 2. Use Case Table

| ID | Use Case | Actor | User Requirements | System Requirements |
|---|---|---|---|---|
| UC-01 | View equipment and availability | Borrower, Manager, Technician | UR-EQ-01, UR-EQ-02, UR-EQ-03, UR-EQ-05, UR-EQ-12 | SR-EQ-07 to SR-EQ-12 |
| UC-02 | Borrow equipment | Borrower | UR-LN-01, UR-LN-06 | SR-LN-01 to SR-LN-05 |
| UC-03 | View own loans | Borrower | UR-LN-03 | SR-LN-06 |
| UC-04 | View borrowing limit and due date | Borrower | UR-LN-02 | SR-LN-04, SR-LN-05 |
| UC-05 | Renew loan | Borrower | Pending (no UR-LN yet; plan UR-03) | SR-LN-13 |
| UC-06 | Request return | Borrower | Pending (no UR-LN yet) | SR-LN-08 |
| UC-07 | Add waiting request | Borrower | Pending (no UR-LN yet) | SR-LN-12 |
| UC-08 | Create, view and update equipment | Manager | UR-EQ-04, UR-EQ-05, UR-EQ-06 | SR-EQ-01 to SR-EQ-16 |
| UC-09 | Retire equipment (from Available or Maintenance, D3) | Manager | UR-EQ-07, UR-EQ-08 | SR-EQ-17, SR-EQ-18, SR-EQ-27, SR-EQ-28 |
| UC-10 | Confirm return and condition (Good or Damaged, D1) | Manager | UR-LN-05 | SR-LN-08 to SR-LN-11, SR-EQ-29 |
| UC-11 | View all active loans | Manager | UR-LN-04 | SR-LN-07 |
| UC-12 | View overdue loans | Manager | UR-OD-01, UR-OD-02 | SR-OD-01 to SR-OD-11 |
| UC-13 | View equipment and maintenance records, including equipment assigned for maintenance and its details | Manager, Technician | UR-EQ-10, UR-EQ-11, UR-MT-01, UR-MT-06, UR-MT-07 | SR-EQ-07, SR-EQ-08, SR-MT-06, SR-MT-07, SR-MT-08, SR-MT-20 |
| UC-14 | Create manual maintenance record (equipment Available) | Technician | UR-MT-02 | SR-EQ-21, SR-MT-01, SR-MT-02, SR-MT-03, SR-MT-05, SR-MT-18, SR-MT-19, SR-MT-20, SR-MT-22 |
| UC-15 | Update maintenance record, including starting maintenance (Open to InProgress) | Technician | UR-MT-03, UR-MT-04 | SR-EQ-21, SR-MT-09, SR-MT-10, SR-MT-12, SR-MT-18, SR-MT-19, SR-MT-20, SR-MT-21 |
| UC-16 | Confirm equipment ready for use (D2) | Technician | UR-MT-05 | SR-EQ-30 |

## 3. Notes

- The diagram shows which actor can start which use case. It does not replace the authorization matrix or the acceptance criteria.
- UC-10 includes the D1 behavior: on a Damaged return the system automatically closes the loan, creates an Open maintenance record (origin Damaged Return) and sets the equipment to Maintenance in one atomic transaction. The Manager does not create the maintenance record manually, so it is not a separate use case.
- UC-16 includes the D2 behavior: the system automatically completes the maintenance record and sets the equipment to Available in one atomic transaction.
- Rows marked "Pending" in the User Requirements column (UC-05, UC-06 and UC-07) have no matching UR-LN requirement yet; their system requirements are listed.
- The equipment lifecycle is shown in the Equipment Lifecycle State Diagram in `docs/requirements/loan-diagrams.md`.
- Equipment-specific details are defined in `docs/requirements/` (UR-EQ, SR-EQ, AC-EQ).
- UC-15 includes starting maintenance: the Technician moves a maintenance record from Open to InProgress (recording the start date) and updates it until readiness is confirmed in UC-16. This changes the maintenance record status only; the equipment status changes only through D1, D2 or D3.