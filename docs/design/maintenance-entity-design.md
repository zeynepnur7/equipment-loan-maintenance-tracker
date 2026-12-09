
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
