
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
