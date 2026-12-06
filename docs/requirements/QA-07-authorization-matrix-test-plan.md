# QA-07 — Authorization Matrix Test Plan

**Project:** Equipment Loan and Maintenance Tracker  
**Task:** QA-07 — Authorization Matrix Test Suite  
**TDD Contribution:** TDD-05 — Authorization Matrix (SR-17)  
**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Status:** Test design prepared; automated execution pending implementation  
**Source:** Project Plan v2.0, §4 — Authorization Matrix

## 1. Objective

Translate the authorization matrix in §4 into a test suite covering every role and every operation.

The tests will verify that:
- Authorized roles can perform permitted operations.
- Unauthorized roles receive HTTP 403 Forbidden.
- Rejected operations do not modify existing data.

## 2. Authorization Matrix

| Operation | Borrower | Manager | Technician |
|---|---|---|---|
| View equipment and availability | Allow | Allow | Allow |
| Create equipment | Deny | Allow | Deny |
| Update equipment | Deny | Allow | Deny |
| Retire equipment | Deny | Allow | Deny |
| Create loan | Allow | Deny | Deny |
| Renew own loan | Allow | Deny | Deny |
| Add own waiting request | Allow | Deny | Deny |
| View own loans | Allow (own only) | Allow (all loans) | Deny |
| View all loans | Deny | Allow | Deny |
| Request return of own loan | Allow | Deny | Deny |
| Confirm return and condition | Deny | Allow | Deny |
| Create manual maintenance record (equipment Available) | Deny | Deny | Allow |
| Update maintenance record / confirm ready | Deny | Deny | Allow |
| View maintenance records | Deny | Allow | Allow |
| View overdue list | Deny | Allow | Deny |

**Note:** "View own loans" for Borrowers is restricted to their own records. The Manager can view all loans.

## 3. Test Cases

Each denied role-operation combination must have a separate test case. The test suite must not assume that testing one role is sufficient to establish authorization for the others.

| Test ID | Operation | Role | Expected result |
|---|---|---|---|
| AUTH-001 | Create equipment | Borrower | 403; no data change |
| AUTH-002 | Create equipment | Technician | 403; no data change |
| AUTH-003 | Update equipment | Borrower | 403; no data change |
| AUTH-004 | Update equipment | Technician | 403; no data change |
| AUTH-005 | Retire equipment | Borrower | 403; no data change |
| AUTH-006 | Retire equipment | Technician | 403; no data change |
| AUTH-007 | Create loan | Manager | 403; no data change |
| AUTH-008 | Create loan | Technician | 403; no data change |
| AUTH-009 | Renew own loan | Manager | 403; no data change |
| AUTH-010 | Renew own loan | Technician | 403; no data change |
| AUTH-011 | Add own waiting request | Manager | 403; no data change |
| AUTH-012 | Add own waiting request | Technician | 403; no data change |
| AUTH-013 | View own loans | Technician | 403 |
| AUTH-014 | View all loans | Borrower | 403 |
| AUTH-015 | View all loans | Technician | 403 |
| AUTH-016 | Request return of own loan | Manager | 403; no data change |
| AUTH-017 | Request return of own loan | Technician | 403; no data change |
| AUTH-018 | Confirm return and condition | Borrower | 403; no data change |
| AUTH-019 | Confirm return and condition | Technician | 403; no data change |
| AUTH-020 | Create maintenance record | Borrower | 403; no data change |
| AUTH-021 | Create maintenance record | Manager | 403; no data change |
| AUTH-022 | Update maintenance record / confirm ready | Borrower | 403; no data change |
| AUTH-023 | Update maintenance record / confirm ready | Manager | 403; no data change |
| AUTH-024 | View maintenance records | Borrower | 403 |
| AUTH-025 | View overdue list | Borrower | 403 |
| AUTH-026 | View overdue list | Technician | 403 |

## 4. Additional Access-Control Tests

| Test ID | Scenario | Expected result |
|---|---|---|
| AUTH-027 | Borrower attempts to view another Borrower's loan | Access denied; no private loan data exposed |
| AUTH-028 | Borrower views their own loan | Access allowed |
| AUTH-029 | Manager views all loans | Access allowed |
| AUTH-030 | Unauthenticated request attempts a protected operation | Authentication rejection (expected 401) |

## 5. Test Data Structure

The automated tests will use synthetic test data.

### Users

| Test user | Role | Purpose |
|---|---|---|
| borrower1 | Borrower | Test Borrower permissions |
| borrower2 | Borrower | Test ownership restrictions |
| manager1 | Manager | Test Manager permissions |
| technician1 | Technician | Test Technician permissions |

### Equipment

Prepare:
- At least one equipment item with Available status.
- At least one equipment item with Maintenance status.
- An equipment item associated with an existing loan.

### Loans

Prepare:
- One active loan belonging to borrower1.
- One active loan belonging to borrower2.
- One overdue loan for overdue-list tests.

### Maintenance

Prepare:
- One existing maintenance record.
- One equipment item eligible for a manual maintenance record.

All test records must be synthetic and isolated from real user data.

## 6. Test Execution Procedure

For each denied operation:

1. Authenticate as the relevant test user.
2. Record the initial state of the affected data.
3. Send the request to the relevant protected endpoint.
4. Verify that the response status is HTTP 403.
5. Retrieve the affected record again.
6. Compare its state with the initial state.
7. Verify that no data was created, updated, deleted, or otherwise changed.

For read restrictions, verify that the protected information is not returned.

## 7. Acceptance Criteria

QA-07 is accepted when:

- Every denied role-operation combination in the authorization matrix has a corresponding test.
- Every denied operation returns HTTP 403.
- Rejected operations leave existing data unchanged.
- Borrower ownership restrictions are tested.
- Authorized operations are also covered by positive control tests.
- Test results and evidence are recorded.

## 8. Implementation Dependencies

Automated endpoint tests cannot be completed until the relevant application components are available:

- Authentication mechanism and seeded test users.
- Role and permission implementation.
- REST endpoints for equipment, loans, waiting requests, returns and maintenance.
- Test database and test-data setup.

**Current status:** Test cases and test-data structure are designed. Automated execution is pending implementation of the required endpoints and authentication mechanism.

## 9. Traceability

| Requirement | Related test work |
|---|---|
| SR-17 — Authorization matrix enforcement | AUTH-001 to AUTH-030 |
| NFR-04 — Authorization correctness | Verify 100% of denied operations return 403 and cause no data change |
| TDD-05 — Authorization Matrix | This test plan and its future automated test suite |
| QA-07 — Authorization matrix test suite | Test cases, execution evidence and results |
