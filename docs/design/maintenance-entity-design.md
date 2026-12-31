
# Maintenance Entity Design

## 1. Purpose

This document defines the technical design of the MaintenanceRecord entity for the Equipment Loan and Maintenance Tracker.

The design is based on the maintenance attributes, maintenance workflow, system requirements, business rules, and class diagram.

The backend uses Java, Spring Boot, JPA, and PostgreSQL.

## 2. Maintenance Entity Structure (MT-02.1)

### 2.1. Entity Attributes

| Attribute | Java Type | Required | Description |
|---|---|---|---|
| maintenanceId | String | Yes | Unique system-generated maintenance identifier |
| equipmentId | String | Yes | Identifier of the associated equipment |
| description | String | Yes | Description of the maintenance issue |
| status | MaintenanceStatus | Yes | Current maintenance status |
| origin | MaintenanceOrigin | Yes | Source of the maintenance record |
| loanId | String | Conditional | Identifier of the related loan for damaged returns |
| technicianId | String | No | Identifier of the assigned technician |
| startDate | LocalDateTime | Conditional | Date and time when maintenance begins |
| completionDate | LocalDateTime | Conditional | Date and time when maintenance is completed or closed due to retirement |
| notes | String | No | Additional maintenance findings and activities |
| createdAt | LocalDateTime | Yes | Record creation timestamp |
| updatedAt | LocalDateTime | Yes | Last modification timestamp |

The identifier types represent the logical design. JPA relationship mappings will be defined in MT-02.2.

### 2.2. MaintenanceStatus Enum

```java
public enum MaintenanceStatus {
    OPEN,
    IN_PROGRESS,
    COMPLETED,
    CLOSED_RETIRED
}
```

| Enum Value | Business Meaning |
|---|---|
| OPEN | Maintenance record is created but work has not started |
| IN_PROGRESS | Maintenance activities are being performed |
| COMPLETED | Equipment readiness has been confirmed |
| CLOSED_RETIRED | Maintenance is closed because the equipment has been retired |

The initial status of a maintenance record must be OPEN.

### 2.3. MaintenanceOrigin Enum

```java
public enum MaintenanceOrigin {
    MANUAL,
    DAMAGED_RETURN
}
```

| Enum Value | Business Meaning |
|---|---|
| MANUAL | Record created manually by an authorized Maintenance Technician |
| DAMAGED_RETURN | Record automatically created following a confirmed damaged return |

Both enums will be stored using string-based JPA enum mapping (EnumType.STRING) rather than ordinal values.

### 2.4. Attribute Requirements

- maintenanceId must be unique and automatically generated.
- equipmentId must reference an existing equipment item.
- description must not be empty.
- loanId is required when origin is DAMAGED_RETURN.
- loanId must be null when origin is MANUAL.
- technicianId may remain null until a technician is assigned.
- startDate must be recorded when maintenance starts.
- completionDate must be recorded when the record reaches COMPLETED or CLOSED_RETIRED.
- createdAt must remain unchanged after record creation.
- updatedAt must reflect the latest record modification.

### 2.5. Design Decisions

- Java enum naming conventions are used without changing the business meanings defined in the requirements.
- LocalDateTime is proposed for timestamp attributes, pending agreement on a shared team-wide date and time standard.
- The identifier generation strategy must be coordinated with the other modules.
- Maintenance status and equipment status remain separate.
- Entity implementation will be performed in MT-03.


## 3. Entity Relationships (MT-02.2)

### 3.1. Equipment Relationship

- Each MaintenanceRecord must reference exactly one existing Equipment item.
- Each Equipment item may have zero or more maintenance records over time.
- Proposed JPA mapping: @ManyToOne(fetch = FetchType.LAZY, optional = false).
- Foreign key column: equipment_id.
- The foreign key must not be null.
- Equipment deletion must not remove associated maintenance records.
- CascadeType.REMOVE must not be used.

### 3.2. Loan Relationship

- A MaintenanceRecord may reference zero or one Loan.
- A Loan may trigger at most one MaintenanceRecord following a damaged return.
- Proposed JPA mapping: @OneToOne(fetch = FetchType.LAZY, optional = true).
- Foreign key column: loan_id.
- The foreign key must be unique when present.
- loan_id must be present for DAMAGED_RETURN records.
- loan_id must be null for MANUAL records.
- The referenced Loan must belong to the same Equipment item.
- The referenced Loan must have the Returned status and Damaged return condition.
- CascadeType.REMOVE must not be used.

### 3.3. Technician Reference

- technicianId identifies the assigned Maintenance Technician.
- The reference is optional until a technician is assigned.
- The assigned user must have the Maintenance Technician role.
- The final JPA mapping and foreign key definition depend on the shared User entity design.

### 3.4. Relationship Mapping Summary

| Related Entity | JPA Mapping | Foreign Key | Nullable | Unique |
|---|---|---|---|---|
| Equipment | ManyToOne | equipment_id | No | No |
| Loan | OneToOne | loan_id | Yes | Yes |
| User (Technician) | Pending team agreement | technician_id (proposed) | Yes | No |

### 3.5. History Preservation

- Completed and ClosedRetired maintenance records must retain their entity associations.
- Equipment with maintenance history must not be permanently deleted.
- Referenced loan records must be preserved.
- Maintenance history must not be removed through cascading deletion or orphan removal.

### 3.6. Integration Decisions

- Equipment and Loan associations will be represented as entity references in the JPA implementation rather than duplicate persistent ID fields.
- Foreign key types must match the referenced entity identifiers.
- Unidirectional relationships from MaintenanceRecord are proposed to minimize coupling between modules.
- Final entity names, package structure, identifier types, and mappings must be coordinated with the Equipment, Loan, and User modules before implementation.


## 4. Database Constraints and Validation (MT-02.3)

### 4.1. Database Constraints

| Constraint | Field | Rule |
|---|---|---|
| Primary Key | maintenance_id | Unique and not null |
| Foreign Key | equipment_id | References existing Equipment |
| Foreign Key | loan_id | References existing Loan when present |
| Unique | loan_id | At most one maintenance record per related loan |
| Not Null | equipment_id | Equipment association is mandatory |
| Not Null | description | Maintenance issue is required |
| Not Null | status | Maintenance status is required |
| Not Null | origin | Maintenance origin is required |
| Not Null | created_at | Creation timestamp is required |
| Not Null | updated_at | Last modification timestamp is required |

The technician_id foreign key definition remains pending until the shared User entity design is finalized.

### 4.2. Single Ongoing Maintenance Record

An equipment item must not have more than one ongoing maintenance record at the same time.

Ongoing statuses are OPEN and IN_PROGRESS.

A PostgreSQL partial unique index is proposed to enforce this rule, including simultaneous maintenance creation requests.

Proposed SQL:

```sql
CREATE UNIQUE INDEX uq_maintenance_ongoing_equipment
ON maintenance_record (equipment_id)
WHERE status IN ('OPEN', 'IN_PROGRESS');
```

Completed and ClosedRetired records are excluded from this index to preserve maintenance history.

The final table and column names must follow the shared database naming conventions.

### 4.3. Origin Validation

- MANUAL records must have a null loan_id.
- DAMAGED_RETURN records must have a non-null loan_id.
- A related loan must belong to the same equipment.
- A related loan must have the Returned status and Damaged return condition.
- Origin and loan association consistency should be enforced through database check constraints.
- Cross-entity conditions must be validated at the service layer.

### 4.4. Status and Date Validation

| Status | startDate | completionDate |
|---|---|---|
| OPEN | Null | Null |
| IN_PROGRESS | Required | Null |
| COMPLETED | Required | Required |
| CLOSED_RETIRED | Conditional | Required |

- CLOSED_RETIRED records retain startDate if maintenance had already started.
- startDate must remain null if an OPEN record is closed directly due to retirement.
- startDate must not precede createdAt.
- completionDate must not precede createdAt or startDate when present.
- updatedAt must not precede createdAt.
- Invalid maintenance status transitions must be rejected.
- Terminal maintenance records must not be reopened.

### 4.5. Application-Level Validation

The service layer must validate the following rules:

- Only authorized Maintenance Technicians can manually create maintenance records.
- Manual maintenance creation is permitted only for Available equipment.
- Required descriptions must not be blank.
- Duplicate ongoing maintenance records must be rejected.
- Only authorized Maintenance Technicians can start, update, and complete maintenance activities.
- Equipment readiness can only be confirmed from IN_PROGRESS.
- Only authorized Laboratory Managers can retire equipment.
- Invalid or unauthorized operations must leave affected records unchanged.

### 4.6. Transactional Integrity

The following operations must execute within atomic transactions:

- Manual maintenance creation and equipment status update.
- Damaged return confirmation, maintenance record creation, and equipment status update (D1).
- Maintenance completion and equipment readiness confirmation (D2).
- Equipment retirement and maintenance record closure (D3).

If any operation fails, all related changes must be rolled back.

Spring service-layer transaction management is proposed for these operations.

### 4.7. Maintenance History Preservation

- Maintenance records must retain their equipment and loan associations.
- Equipment with maintenance history must not be permanently deleted.
- Cascading deletion and orphan removal must not delete maintenance history.
- Completed and ClosedRetired records must remain available for authorized historical queries.

### 4.8. Implementation Considerations

- JPA and Bean Validation will support entity-level validation.
- PostgreSQL constraints will enforce database integrity.
- Service-layer validation will enforce authorization and cross-entity business rules.
- Database constraints and transaction handling must protect against concurrent requests.
- The database migration strategy must be coordinated with the team.
- Implementation and automated verification will be performed in subsequent development tasks.

## 5. Final Implementation Decisions

Verified against main revision b088788 on 2026-12-30.

The regression tests were executed against revision `256994f` on 2026-12-29. Changes between `256994f` and `b088788` affected documentation only; no application code or database migrations were modified.

The preceding sections preserve the original MT-02 design.
The final implementation includes the following decisions:

| Design Area | Final Implementation |
|---|---|
| Maintenance identifier | System-generated UUID stored as String |
| Equipment reference | Scalar equipmentId stored as VARCHAR(64) |
| Loan relationship | Nullable, unique OneToOne association with LAZY fetching |
| Technician reference | Scalar technicianId obtained from the authenticated user |
| Database table | maintenance_records |
| Enum persistence | EnumType.STRING |
| Lifecycle timestamps | LocalDateTime with shared Clock in start and completion operations |
| Audit timestamps | JPA PrePersist and PreUpdate callbacks |
| Concurrency control | Pessimistic equipment locking and partial unique index |
| Transaction management | Spring service-layer transactions |

### 5.1. Database Integrity

Flyway V2 implements the maintenance table, loan foreign key,
origin consistency checks, status and date constraints, and
the partial unique index for ongoing maintenance records.

Equipment and technician references are scalar identifiers
rather than JPA entity associations. The current schema does
not enforce foreign keys for these two references.

Equipment existence is validated through application workflows.
Technician identity and permissions are managed through the
authentication and authorization layer.

The database enforces completion-date ordering relative to
startDate and audit-date ordering. Not all timestamp constraints
proposed in the original design are enforced independently
by the database.

### 5.2. Integration and History Preservation

Manual maintenance creation and readiness confirmation use
transactional equipment status updates.

Damaged-return integration is handled through the Loan module
(D1), while retirement and maintenance closure are handled
through the Equipment module (D3).

Maintenance history is preserved through application-level
deletion restrictions and the existing loan foreign key.

### 5.3. Remaining Limitations

- Equipment and technician foreign keys are not implemented.
- Persistent user profiles are outside the current implementation.
- Full UI-level acceptance verification is outside the backend
  verification scope.
