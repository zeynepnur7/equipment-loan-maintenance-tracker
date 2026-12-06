# Non-Functional Requirements (NFRs)

**Project:** Equipment Loan and Maintenance Tracker  
**Owner:** Fatma Alsaghir – Integration & Quality Lead  
**Status:** Proposed – Pending Team Approval

## NFR-01: Performance

The system shall respond to at least 95% of normal user requests within 2 seconds under the agreed performance test conditions.

**Verification Method:** Performance testing.

## NFR-02: Security and Access Control

100% of protected system functions shall reject requests from unauthenticated users. Authenticated users shall only be able to perform actions permitted by their assigned roles.

**Verification Method:** Authentication and role-based authorization tests.

## NFR-03: Testability and Code Coverage

The core business logic shall achieve at least 80% line coverage through automated tests.

**Verification Method:** Automated test coverage report.

## NFR-04: Reliability and Data Integrity

The system shall not create incomplete or inconsistent records when an operation fails because of a database connection problem. Failed operations shall be reported clearly, and the system shall preserve existing valid data.

**Verification Method:** Database failure and recovery testing.

---

## Review Notes

- These requirements are initial proposals and must be reviewed and approved by the team.
- The performance test conditions, including the test environment and expected workload, must be agreed upon before testing.
- The 80% coverage target applies to core business logic.
- Each requirement should be connected to its relevant Jira task and test case in the requirements traceability matrix.
