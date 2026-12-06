
# Maintenance Status Values and Workflow

This document defines the maintenance record lifecycle, authorized roles, and valid status transitions according to the revised project plan (v2.0).

## 1. Maintenance Status Values

| Status | Description |
|---|---|
| Open | A maintenance record has been created but maintenance has not started. |
| InProgress | Maintenance activities are being performed. |
| Completed | The Maintenance Technician has confirmed that the equipment is ready for use. |
| ClosedRetired | The maintenance record has been closed because the equipment has been retired. |

## 2. Valid Status Transitions

| Current Status | Next Status | Authorized Role | Condition |
|---|---|---|---|
| Open | InProgress | Maintenance Technician | Maintenance activities begin. |
| InProgress | Completed | Maintenance Technician | Equipment readiness is confirmed. |
| Open | ClosedRetired | Laboratory Manager | Unrepairable equipment is retired. |
| InProgress | ClosedRetired | Laboratory Manager | Unrepairable equipment is retired. |

Completed and ClosedRetired are terminal statuses. Any transition not listed above must be rejected.

A direct transition from Open to Completed is not permitted. Maintenance must first enter InProgress to ensure that startDate is recorded.

## 3. Maintenance Record Creation

### 3.1 Automatic Creation (D1)

When the Laboratory Manager confirms a damaged equipment return:

1. The loan status changes to Returned.
2. A maintenance record is created with the Open status.
3. The maintenance origin is set to Damaged Return.
4. The related loan ID is recorded.
5. The equipment status changes to Maintenance.

These operations must be performed in one atomic transaction. If any operation fails, all changes must be rolled back.

### 3.2 Manual Creation

An authorized Maintenance Technician can manually create a maintenance record only for equipment with Available status.

- The initial maintenance status must be Open.
- The maintenance origin must be Manual.
- The maintenance record must reference an existing equipment item.
- The relatedLoanId must be null.
- The equipment status changes from Available to Maintenance.
- Manual creation must be rejected for equipment with Loaned, Maintenance, or Retired status.

Maintenance record creation and the equipment status update must be performed in one atomic transaction. If any operation fails, all changes must be rolled back.

## 4. Maintenance Execution

When maintenance begins:

- The maintenance status changes from Open to InProgress.
- The startDate is recorded.
- Maintenance-related information and notes can be updated by an authorized Maintenance Technician.
- The equipment remains in Maintenance status.

## 5. Maintenance Completion (D2)

When the Maintenance Technician confirms that the equipment is ready for use:

1. The maintenance status changes from InProgress to Completed.
2. The completionDate is recorded.
3. The equipment status changes to Available.

These changes must be performed in one atomic transaction. If any operation fails, all changes must be rolled back.

## 6. Retirement of Unrepairable Equipment

If equipment cannot be repaired:

- An authorized Laboratory Manager can retire the equipment.
- The equipment status changes from Maintenance to Retired.
- The associated Open or InProgress maintenance record changes to ClosedRetired.
- The completionDate is recorded as the date and time of maintenance record closure.
- If the record transitions directly from Open to ClosedRetired, startDate remains null.
- If the record transitions from InProgress to ClosedRetired, the existing startDate must be preserved.
- Maintenance history must be preserved.
- Retired equipment cannot be borrowed.

The equipment retirement and maintenance record closure must be performed in one atomic transaction. If any operation fails, all changes must be rolled back.

## 7. Maintenance Status Diagram

```mermaid
stateDiagram-v2
    [*] --> Open
    Open --> InProgress : Start maintenance
    InProgress --> Completed : Confirm readiness
    Open --> ClosedRetired : Retire equipment
    InProgress --> ClosedRetired : Retire equipment
    Completed --> [*]
    ClosedRetired --> [*]
```

## 8. Authorized Roles

| Role | Maintenance Permissions |
|---|---|
| Borrower | Cannot create, update, or view internal maintenance records and notes. Can only view the equipment's Maintenance status. |
| Maintenance Technician | Can manually create maintenance records, start maintenance, update maintenance information, and confirm equipment readiness. |
| Laboratory Manager | Can confirm damaged returns and retire unrepairable equipment, triggering the corresponding automatic maintenance operations. Can view maintenance records and maintenance history. |
| System | Automatically creates or closes maintenance records and updates related equipment and loan statuses when authorized operations are performed. |

## 9. General Rules

- Maintenance status and equipment status must be managed separately.
- Equipment under maintenance cannot be borrowed.
- Each equipment item can have at most one ongoing maintenance record (Open or InProgress) at any given time.
- The system must enforce this restriction even under simultaneous maintenance creation requests.
- Unauthorized operations and invalid status transitions must be rejected.
- Rejected operations must not modify existing records.
- Maintenance history must be preserved.
- The completionDate must remain null until the maintenance record reaches Completed or ClosedRetired.
- The updatedAt attribute must reflect the latest maintenance record update.

## 10. Related Requirements

### User Requirements

- UR-MT-01: Viewing equipment requiring maintenance and associated records.
- UR-MT-02: Manual maintenance record creation.
- UR-MT-03: Starting and updating maintenance activities.
- UR-MT-04: Recording maintenance findings and activities.
- UR-MT-05: Maintenance completion and equipment readiness confirmation.
- UR-MT-06: Viewing maintenance records and history.
- UR-MT-07: Monitoring equipment under maintenance.

### System Requirements

- SR-LN-10: Atomic damaged return processing (D1).
- SR-MT-01–SR-MT-05: Maintenance record creation.
- SR-MT-06–SR-MT-08: Maintenance record viewing.
- SR-MT-09–SR-MT-13: Maintenance updating and completion.
- SR-MT-14–SR-MT-17: Equipment retirement and maintenance history.
- SR-MT-18–SR-MT-22: Validation, access control, and atomic rollback.

### Business Rules

- BR-02: Equipment availability restrictions.
- BR-07: Authorized status transitions.
- BR-13: Equipment retirement (D3).
- BR-EQ-03: Prevention of permanent deletion of equipment with maintenance history.
- BR-19: Atomic damaged return operation (D1).
- BR-24–BR-27: Maintenance record creation.
- BR-28–BR-34: Maintenance status and workflow rules.
- BR-35–BR-37: Equipment retirement and maintenance history.
- BR-38–BR-40: Role-based permissions.

## 11. Review Decisions

The following decisions were confirmed during the pull request review:

- Manual maintenance creation is restricted to Available equipment.
- Only one Open or InProgress maintenance record is permitted per equipment item at any given time.
- A direct transition from Open to Completed is not permitted. Maintenance must first enter InProgress.
