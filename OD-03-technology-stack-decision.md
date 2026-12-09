# OD-03 — Technology Stack Decision

**Decision ID:** OD-03  
**Status:** Proposed — pending team confirmation

## Decision

The team proposes using:

- Frontend: React
- Backend: Java with Spring Boot
- API: REST API
- Database: PostgreSQL
- Build tool: Maven
- CI: GitHub Actions
- Test environment: Docker Compose

## Rationale

React is selected as the proposed frontend because it integrates naturally with the existing REST API architecture. It separates the browser interface from backend business logic and allows the frontend and backend to be developed independently.

The existing Java, Spring Boot, PostgreSQL, Maven and GitHub Actions setup will be retained.

## Consequences

- The frontend communicates with Spring Boot through REST endpoints.
- Backend and frontend can be developed independently against agreed API contracts.
- The architecture diagram may need updating to identify React explicitly.

**Approval:** Pending team confirmation.
