# Authentication and Authorization

**Owner:** Fatma Alsaghir — Integration and Quality Lead  
**Related requirements:** SR-17, SR-18, NFR-04  
**Status:** Loan endpoint implementation completed locally; review and CI verification pending.

## Implementation

The backend uses Spring Security, HTTP Basic authentication, BCrypt password hashing and role-based endpoint authorization.

The authenticated account determines the user's identity and role. Client-supplied X-User-Id and X-User-Role headers are no longer trusted.

## Synthetic User Accounts

| Username | Role | Password environment variable |
|---|---|---|
| BORROWER-1 | BORROWER | TRACKER_BORROWER_PASSWORD |
| MANAGER-1 | LAB_MANAGER | TRACKER_MANAGER_PASSWORD |
| TECHNICIAN-1 | TECHNICIAN | TRACKER_TECHNICIAN_PASSWORD |

Passwords must be configured through environment variables before starting the backend. Accounts without configured passwords are not created. Passwords must not be committed to the repository.

## CSRF Protection

Authenticated clients can retrieve a CSRF token through GET /api/csrf. Clients must retain the associated session cookie and supply the returned token using the specified header when making protected POST requests.

Authentication credentials must also accompany protected requests. Use HTTPS when deploying beyond local development.

## Loan Authorization Matrix

| Operation | Borrower | Manager | Technician |
|---|---|---|---|
| Create loan | Allowed | Denied | Denied |
| Request return | Allowed | Denied | Denied |
| Confirm return | Denied | Allowed | Denied |

Unspecified endpoints are denied by default until explicit authorization rules are implemented.

## TDD-05 Evidence

| Phase | Commit | Result |
|---|---|---|
| RED | cddf295 | Expected 401; actual 200 |
| GREEN | 33fb766 | 19 targeted tests passed |
| REFACTOR | b2a60b3 | 19 targeted tests passed |

## Authorization Matrix Testing

The LoanAuthorizationMatrixTest suite contains 13 passing controller-level test cases covering role permissions, invalid credentials, CSRF protection and forged identity headers.

Denied operations are verified not to invoke the loan service.

## QA-07 Review Follow-up Verification (2026-12-19)

Following the review of PR #39:

- Added optional demo-user password variables to `backend/.env.example`.
- Corrected indentation in `LoanController.java` and `pom.xml`.
- Standardized security-generated HTTP 401 and 403 responses using the SR-18 `code` and `message` structure.
- Preserved existing role permissions, CSRF protection and session policy.
- Extracted shared error-response writing logic.

### Security Error Responses

| Situation | HTTP Status | Error Code |
|---|---|---|
| Missing or invalid authentication | 401 | UNAUTHORIZED |
| Insufficient role permissions | 403 | FORBIDDEN |
| Rejected CSRF token | 403 | FORBIDDEN |

Security error responses use JSON content and generic messages.

### TDD Follow-up Evidence

| Stage | Tests | Passed | Failed |
|---|---:|---:|---:|
| RED | 13 | 10 | 3 |
| GREEN | 13 | 13 | 0 |
| Strengthened assertions | 13 | 13 | 0 |

The RED-stage failures demonstrated missing JSON error fields in
invalid-password, missing-CSRF-token and unauthenticated-CSRF-token
requests.

Additional assertions verified the six forbidden role combinations,
JSON content type, HTTP Basic authentication challenge headers and
the absence of loan-service interactions for denied operations.

### Final Regression Verification

Command: `mvn -f backend/pom.xml clean verify`

| Test suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| Surefire | 211 | 0 | 0 | 0 |
| Failsafe | 32 | 0 | 0 | 0 |
| Total | 243 | 0 | 0 | 0 |

- Build result: SUCCESS.
- Build duration: 37.571 seconds.
- Integration database: isolated local PostgreSQL verification database.
- Follow-up CI verification: Pending.

This improvement addresses security-generated error responses.
System-wide SR-18 compliance requires verification of other error paths.
The optional CSRF token storage redesign remains deferred.


## Limitations and Remaining Work

- Authentication uses simulated in-memory accounts and is not intended as a production identity-management system.
- Authorization rules must be extended when equipment and maintenance endpoints become available.
- Database-state verification and frontend integration remain pending. Initial QA-07 peer review and CI were completed in PR #39; follow-up review and CI verification remain pending.