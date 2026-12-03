# Equipment Management – User Requirements

This document defines the user requirements for the Equipment Management module of the Equipment Loan and Maintenance Tracker. It describes the needs and expectations of Borrowers, Laboratory Managers and Maintenance Technician from the end-user perspective.

## 1. Borrower Requirements

| ID | User Requirement |
|---|---|
| UR-EQ-01 | As a Borrower, I want to view the list of available equipment so that I can find equipment I may borrow. |
| UR-EQ-02 | As a Borrower, I want to view equipment details, including its name, category, description, and location, so that I can make an informed borrowing decision. |
| UR-EQ-03 | As a Borrower, I want to check the current availability status of equipment so that I know whether it can be borrowed. |

## 2. Laboratory Manager Requirements

| ID | User Requirement |
|---|---|
| UR-EQ-04 | As a Laboratory Manager, I want to add new equipment so that newly acquired items can be registered in the system. |
| UR-EQ-05 | As a Laboratory Manager, I want to view equipment information so that I can monitor the laboratory inventory. |
| UR-EQ-06 | As a Laboratory Manager, I want to update equipment information so that inventory records remain accurate. |
| UR-EQ-07 | As a Laboratory Manager, I want to change equipment statuses when authorized so that the system reflects the actual condition and availability of equipment. |
| UR-EQ-08 | As a Laboratory Manager, I want to retire equipment that is no longer usable so that it cannot be borrowed. |
| UR-EQ-09 | As a Laboratory Manager, I want to track equipment availability and current statuses so that I can manage laboratory resources effectively. |

## 3. Maintenance Technician Requirements

| ID | User Requirement |
|---|---|
| UR-EQ-10 | As a Maintenance Technician, I want to view equipment assigned for maintenance so that I can identify items requiring repair or inspection. |
| UR-EQ-11 | As a Maintenance Technician, I want to view equipment details so that I can understand which item requires maintenance. |
| UR-EQ-12 | As a Maintenance Technician, I want to update the maintenance status of assigned equipment so that the equipment records reflect the progress of maintenance work. |

## 4. Notes

- User requirements describe what users need from the system rather than how the system implements these needs.
- Only authorized roles can perform equipment status changes.
- Equipment with Maintenance or Retired status cannot be borrowed.
- These requirements are limited to the agreed MVP scope of the Equipment Management module.
- Loan limits, loan durations, and return confirmation workflows are covered by the relevant Loan Management and Return Management requirements.