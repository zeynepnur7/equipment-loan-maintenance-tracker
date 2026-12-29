
# Equipment Attributes

This document defines the attributes required to represent equipment items in the Equipment Loan and Maintenance Tracker.

## 1. Equipment Attributes Table

| Attribute | Data Type | Required | Description |
|---|---|---|---|
| equipmentId | String | Yes | Unique identifier of the equipment item, entered by the Laboratory Manager when the record is created (decision OD-EQ-01). Trimmed, at most 64 characters |
| name | String | Yes | Name of the equipment |
| category | String | Yes | Category of the equipment |
| description | String | No | Additional information about the equipment |
| status | Enum | Yes | Current status of the equipment |
| location | String | Yes | Physical location of the equipment |
| serialNumber | String | No | Manufacturer's serial number |
| createdAt | DateTime | Yes | Date and time when the equipment was registered |
| updatedAt | DateTime | Yes | Date and time of the last update |

## 2. Equipment Status Values

Each equipment item must have one of the following statuses:

| Status | Description |
|---|---|
| Available | Equipment is available for borrowing |
| Loaned | Equipment is currently borrowed |
| Maintenance | Equipment is undergoing maintenance |
| Retired | Equipment is no longer available for use |

## 3. Equipment Categories

**Status: DECIDED (OD-EQ-02, change CHG-03).** The category is free text (required, at most 100 characters) and there is no fixed list. Student and Staff are borrower categories, not equipment categories.

Suggested examples (not enforced by the system):

| Category | Description |
|---|---|
| Electronics | Electronic devices and components |
| Computing | Computers and computer peripherals |
| Laboratory Equipment | General laboratory tools and equipment |
| Measurement Instruments | Devices used for measurement and testing |
| Other | Equipment that does not fit into the defined categories |

- Each equipment item must belong to exactly one category.
- The category list becomes final only after team approval.

## 4. Example Equipment Record

- Equipment ID: EQ-001
- Name: Arduino Uno Kit
- Category: Electronics
- Description: Arduino Uno development kit
- Status: Available
- Location: Laboratory 2
- Serial Number: ARD-2026-001

## 5. Equipment Relationships

| Related Entity | Relationship | Rule |
|---|---|---|
| Loan | One equipment item can have many loans over time, but at most one Active loan at any time. | BR-04 |
| Maintenance Record | One equipment item can have many maintenance records over time. A Damaged return creates an Open record automatically (D1); a manual record can be created for Available equipment. | BR-11, BR-07 |

- Equipment status Loaned indicates that an active loan exists.
- Equipment status Maintenance indicates that an open maintenance record exists.
- Equipment records with loan or maintenance history are not permanently deleted (BR-EQ-03).

## 6. Notes

- Each equipment item must have a unique identifier.
- Equipment status must always contain one of the defined status values.
- Equipment under Maintenance or marked Retired cannot be borrowed.
- The equipment status Loaned indicates that an active loan exists.
- Loan status and equipment status are managed separately.
