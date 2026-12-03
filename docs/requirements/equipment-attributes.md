
# Equipment Attributes

This document defines the attributes required to represent equipment items in the Equipment Loan and Maintenance Tracker.

## 1. Equipment Attributes Table

| Attribute | Data Type | Required | Description |
|---|---|---|---|
| equipmentId | String | Yes | Unique identifier assigned to each equipment item |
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

## 3. Example Equipment Record

- Equipment ID: EQ-001
- Name: Arduino Uno Kit
- Category: Electronics
- Description: Arduino Uno development kit
- Status: Available
- Location: Laboratory 2
- Serial Number: ARD-2026-001

## 4. Notes

- Each equipment item must have a unique identifier.
- Equipment status must always contain one of the defined status values.
- Equipment under Maintenance or marked Retired cannot be borrowed.
- The equipment status Loaned indicates that an active loan exists.
- Loan status and equipment status are managed separately.
