# Project Decisions

## 1. Project Information

**Project Name:** Equipment Loan and Maintenance Tracker

**Project Type:** Web-based University Laboratory Equipment Management System

**Client:** Simulated University Laboratory Manager

The system is designed for a university laboratory where students and staff can borrow equipment. The Laboratory Manager acts as the client and oversees equipment, loans, returns, maintenance and overdue items.

## 2. Stakeholders

| Stakeholder | Responsibilities |
|---|---|
| Borrower | Views available equipment, requests loans, views personal active loans and submits return requests. |
| Laboratory Manager | Manages equipment, oversees loans, confirms returns and monitors overdue items. |
| Maintenance Technician | Creates maintenance records, updates maintenance progress and manages maintenance activities. |


## 3. MVP Scope

The first version of the application will include five main functionalities:

- Equipment Management: Add, edit, view and manage equipment records.
- Loan Management: Borrow available equipment and enforce borrowing limits.
- Return Management: Record equipment returns and update equipment availability.
- Maintenance Management: Record maintenance activities and update equipment status.
- Overdue Tracking: Identify overdue loans and display them to the Laboratory Manager.

### Out of Scope

The following functionalities are excluded from the first version:

- QR code scanning.
- Real email or SMS notifications.
- Payment or fine processing.
- Physical hardware integration.
- Complex external integrations.

## 4. Technology Stack

| Component | Technology |
|---|---|
| Frontend | React |
| Backend | Java Spring Boot |
| Database | PostgreSQL |
| Unit Testing | JUnit 5 |
| Integration Testing | Spring Boot Test |
| Version Control | Git and GitHub |
| Project Management | Jira |
| CI/CD | GitHub Actions |
| Containerization | Docker |

### Technology Selection Rationale

Java is one of the default technology choices recommended in the course guidelines. Spring Boot provides a structured backend development environment and works with JUnit 5 and Spring Boot Test for automated unit and integration testing. React supports the development of the web interface, while PostgreSQL provides relational database management.


## 5. Business Rules

| ID | Business Rule |
|---|---|
| BR-01 | Only equipment with Available status can be borrowed. |
| BR-02 | Equipment under Maintenance or marked Retired cannot be borrowed. |
| BR-03 | Each user has a maximum number of active loans depending on their category. |
| BR-04 | An equipment item cannot have more than one active loan at the same time. |
| BR-05 | A loan becomes overdue when its due date passes without being returned. |
| BR-06 | Returning equipment closes its active loan. |
| BR-07 | Only authorized roles can change equipment and maintenance statuses. |
| BR-08 | Valid equipment statuses are Available, Loaned, Maintenance and Retired. |
| BR-09 | Loan renewal must be rejected when another borrower is waiting for the same equipment. |

## 6. Loan Settings

The system uses the following borrowing limits:

| User Category | Maximum Active Loans | Loan Duration |
|---|---:|---:|
| Student | 2 | 7 days |
| Staff | 5 | 14 days |
| Researcher | 5 | 14 days |

These limits determine how many active loans a user can have and how long each loan can remain active.


## 7. Loan Workflow

1. The Borrower selects available equipment.
2. The system checks equipment availability.
3. The system checks whether the Borrower has reached their active loan limit.
4. If all conditions are satisfied, the loan is automatically approved and recorded.
5. The equipment status changes to Loaned.

## 8. Return Workflow

1. The Borrower submits a return request.
2. The Laboratory Manager checks the returned equipment and its physical condition.
3. The Laboratory Manager confirms the return.
4. The active loan is closed.
5. The equipment status changes to Available or Maintenance depending on its condition.

## 9. Requirement Change Challenge

Initially, a Borrower may renew an active loan if the renewal conditions are satisfied.

After the requirement change, loan renewal must be rejected if another Borrower is waiting for the same equipment.

The team will update the related requirements, implementation and regression tests to demonstrate the impact of this change.
