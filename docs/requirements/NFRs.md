# Non-Functional Requirements (NFRs)

**Project:** Equipment Loan and Maintenance Tracker  
**Owner:** Fatma Alsaghir – Integration and Quality Lead  
**Version:** 0.1  
**Status:** Draft – Not yet validated

## NFR-01: Performance

The system shall achieve a 95th-percentile API response time of no more than 500 ms for loan creation.

**Measurement Conditions:**
- 1,000 equipment records.
- 200 loan records.
- 20 concurrent users.
- CI/Docker test environment.
- Load test script executed three times.

**Verification Method:** Performance testing and recording the 95th-percentile response time.

## NFR-02: Concurrency Integrity

When multiple users simultaneously attempt to borrow the same available equipment item, the system shall allow exactly one successful loan creation and prevent duplicate active loans.

**Measurement Conditions:**
- 20 simultaneous requests for one available equipment item.
- Test repeated 10 times.

**Verification Method:** Automated concurrency testing and verification of active loan records.

## NFR-03: Usability

At least 80% of tasks shall be completed without assistance within three minutes.

**Measurement Conditions:**
- At least four participants who are not team members.
- Five tasks:
  1. Find an equipment item.
  2. Borrow an equipment item.
  3. Confirm a return.
  4. Start and complete maintenance.
  5. View the overdue list.

**Verification Method:** Usability testing and recording task completion rates and times.

## NFR-04: Authorization Correctness

100% of operations denied by the authorization matrix shall return HTTP 403 and make no changes to system data.

**Measurement Conditions:**
- Automated authorization matrix test suite.
- Tests executed on every CI build.

**Verification Method:** Automated authorization testing and verification that rejected operations do not modify data.

## NFR-05: Atomicity of Automatic Transitions

Zero out of 20 injected failures shall leave the system in an invalid partial state during automatic transitions.

The system shall not:
- Close a loan without creating its required maintenance record.
- Complete a maintenance record without returning the equipment item to Available status.

**Measurement Conditions:**
- Fault injection between the steps of SR-09 and SR-11.
- Tests performed in the test environment.
- 20 injected failures.

**Verification Method:** Fault-injection testing and verification of database state after each failure.

## Review Notes

- These requirements are based on Project Plan v2.0 DRAFT and have not yet been validated.
- NFR-03 usability test participants are still to be confirmed.
- Performance and other measurement results must be recorded with their test conditions and limitations.
- Each requirement should be linked to its relevant Jira task, automated or manual test case, and evidence in the requirements traceability matrix.
- The 80% core business logic line coverage target is specified separately under DEV-03, not NFR-03.
