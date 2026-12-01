# Backlog Draft (for Jira)

Text to paste into the Jira items of the `SRR` project. Jira is the source of truth; this file is the initial draft.
Rule values come from the client interview of 25 November 2026 (`docs/meetings/2026-11-25-client-interview.md`):
opening 08:00, closing 23:00, maximum duration 4 hours, user cancellation at least 30 minutes before the start.

Sprint 1: 23 Nov – 6 Dec 2026 · Sprint 2: 7 – 20 Dec 2026 · Sprint 3: 21 Dec 2026 – 3 Jan 2027.
SRR-7, SRR-10 and SRR-11 were moved from Sprint 1 to Sprint 2 on 1 December 2026 (scope narrowed; tools set up late).

---

## Sprint 1

### SRR-1 — Maven/Spring Boot skeleton + GitHub Actions CI
- **Owner:** Muhammed · **Sprint:** 1
- **Description:** Shared Java 21 / Spring Boot project with a Maven Wrapper, package structure (domain, application, infrastructure, api), a smoke test, JaCoCo coverage report and a GitHub Actions pipeline running `mvn verify` on every push and PR.
- **Acceptance criteria:**
  - Given a fresh clone, when a member runs `./mvnw verify`, then the build succeeds and a JaCoCo report is produced.
  - Given a push to any branch or a PR, when GitHub Actions runs, then job `build-and-test` builds and tests the project and uploads test and coverage reports even if tests fail.

### SRR-2 — Branch protection on `main`
- **Owner:** Muhammed · **Sprint:** 1
- **Description:** `main` accepts changes only through PRs with one approval and a green CI check.
- **Acceptance criteria:**
  - Given a PR whose `build-and-test` check failed, when a member tries to merge, then GitHub blocks the merge.
  - Given a PR without an approval, when a member tries to merge, then GitHub blocks the merge.
  - Given any member, when they push directly to `main`, then the push is rejected.

### SRR-3 — Client interview + requirements table v1
- **Owner:** Batuhan · **Sprint:** 1
- **Description:** Record the client interview and create requirements table v1 (at least 6 user requirements, 12 system requirements and 4 measurable non-functional requirements), each with ID, statement, classification, source, rationale, priority, dependencies, status, version and verification method.
- **Acceptance criteria:**
  - Given the interview of 25 November, when the record is added, then it is in `docs/meetings/` in English with date, participants, findings and decisions.
  - Given requirements table v1, when it is reviewed, then every requirement has a source and a verification method, and the minimum counts are met.

### SRR-4 — Stakeholders, scope, MVP and deferred features
- **Owner:** Batuhan · **Sprint:** 1
- **Description:** Stakeholder document (at least three roles, goals, conflicts, decision authority, contact), system boundary, MVP and deferred / out-of-scope features.
- **Acceptance criteria:**
  - Given `docs/stakeholders.md`, when it is read, then it names the client role-player and lists at least one role that operates the system and one that is affected without using it.
  - Given the scope document, when it is read, then MVP capabilities and at least two deferred features are listed.

### SRR-5 — Risk register v1
- **Owner:** Muhammed · **Sprint:** 1
- **Description:** Risk register with owner, likelihood, impact, mitigation, status and last reviewed date.
- **Acceptance criteria:**
  - Given `docs/risk-register.md`, when it is read, then it contains the risks from Sprint 1 Planning with all columns filled.

### SRR-6 — Reject reservation outside opening hours (TDD)
- **Owner:** Umut · **Sprint:** 1
- **Acceptance criteria:**
  - Given opening hours 08:00–23:00, when a user requests a reservation starting at 07:30, then the request is rejected and no reservation is created.
  - Given opening hours 08:00–23:00, when a user requests a reservation ending at 23:30, then the request is rejected and no reservation is created.
  - Given opening hours 08:00–23:00, when a user requests 08:00–09:00 or 22:00–23:00, then the request is accepted if all other rules hold.

### SRR-7 — Reject overlapping reservations, allow adjacent intervals (TDD, pair)
- **Owner:** Umut + İbrahim · **Sprint:** 2 (moved from Sprint 1)
- **Acceptance criteria:**
  - Given an active reservation for Room A from 10:00 to 11:00, when another user requests Room A from 10:30 to 11:30, then the request is rejected, the existing reservation is preserved and no new reservation is created.
  - Given an active reservation for Room A from 10:00 to 11:00, when a user requests Room A from 11:00 to 12:00, then the request is accepted.
  - Given a cancelled reservation for Room A from 10:00 to 11:00, when a user requests Room A from 10:00 to 11:00, then the request is accepted.

### SRR-8 — Reject invalid duration / maximum duration exceeded (TDD)
- **Owner:** Batuhan · **Sprint:** 1 · **Reviewer:** a member other than Batuhan
- **Acceptance criteria:**
  - Given a maximum duration of 4 hours, when a user requests exactly 4 hours (e.g. 10:00–14:00), then the request is accepted if all other rules hold.
  - Given a maximum duration of 4 hours, when a user requests more than 4 hours (e.g. 10:00–14:30), then the request is rejected and no reservation is created.
  - Given a student and an academic staff member, when either requests more than 4 hours, then the request is rejected for both roles.

### SRR-9 — Reject reservation whose start is not before its end (TDD)
- **Owner:** Şekip · **Sprint:** 1 · **Note:** first TDD item; it introduces the `Reservation` domain class that the other rule items build on.
- **Acceptance criteria:**
  - Given a request with start 10:00 and end 10:00, when it is submitted, then it is rejected and no reservation is created.
  - Given a request with start 11:00 and end 10:00, when it is submitted, then it is rejected and no reservation is created.

### SRR-10 — Reservation persistence + first integration test (TDD)
- **Owner:** İbrahim · **Sprint:** 2 (moved from Sprint 1)
- **Acceptance criteria:**
  - Given a valid reservation, when it is saved, then it can be read back from the database with the same resource, user, start, end and status.
  - Given an integration test against the database, when the suite runs in CI, then it passes using the H2 test profile.

### SRR-11 — Create reservation API endpoint with validation errors (TDD)
- **Owner:** Muhammed · **Sprint:** 2 (moved from Sprint 1)
- **Acceptance criteria:**
  - Given a valid request, when the client calls the create reservation endpoint, then the API returns 201 with the created reservation.
  - Given a request that breaks a rule (opening hours, duration, start/end, overlap), when the client calls the endpoint, then the API returns a 4xx error with a readable message and no reservation is created.

### SRR-12 — Use case diagram, class diagram and SRS skeleton
- **Owner:** Şekip · **Sprint:** 1
- **Acceptance criteria:**
  - Given the use case diagram, when it is read, then it shows the system boundary and the student, academic staff and administrator actors.
  - Given the class diagram, when it is read, then it shows the core domain (resource, reservation, user) with multiplicities.
  - Given the SRS skeleton, when it is read, then it follows the Chapter 4 structure (introduction, scope, stakeholders, glossary, user and system requirements, interfaces, models, non-functional constraints, assumptions, change history).

### SRR-13 — Traceability matrix v1
- **Owner:** İbrahim · **Sprint:** 1
- **Description:** `docs/requirements/traceability.md` linking requirement ID → Jira item → test → commit / PR.
- **Acceptance criteria:**
  - Given requirements table v1, when the matrix is read, then every requirement planned for Sprint 1 has a row with its Jira item, and implemented ones link to their tests and PRs.

---

## Product Backlog for later Sprints (SRR-14 onwards, keys assigned in Jira)

### List rooms and their availability for a given day
- **Owner:** to be assigned at Sprint 2 Planning
- **Acceptance criteria:**
  - Given rooms and laboratories with reservations on a day, when a user asks for that day's availability, then each resource shows its free intervals within 08:00–23:00.

### Cancel own reservation
- **Acceptance criteria:**
  - Given a reservation starting in 45 minutes, when its owner cancels it, then it becomes cancelled.
  - Given a reservation starting in 20 minutes, when its owner cancels it, then the cancellation is rejected and the reservation stays active.
  - Given a reservation owned by another user, when a regular user tries to cancel it, then the cancellation is rejected.

### A cancelled reservation no longer blocks its time slot
- **Acceptance criteria:**
  - Given a cancelled reservation for Room A 10:00–11:00, when availability is listed, then 10:00–11:00 is shown as free.

### Administrator view and cancellation of any reservation
- **Acceptance criteria:**
  - Given reservations from several users, when the administrator lists reservations, then all of them are shown.
  - Given a reservation starting in 10 minutes, when the administrator cancels it, then it becomes cancelled.

### Consistent handling of two simultaneous requests for the same slot
- **Acceptance criteria:**
  - Given two simultaneous requests for Room A 10:00–11:00, when both are processed, then exactly one active reservation exists and the other request is rejected.

### Instructor change challenge
- To be added when the instructor issues it.

### Docker image, Docker Compose, test deployment, health check and rollback
- **Acceptance criteria:**
  - Given a tagged release, when it is deployed with Docker Compose, then the health check returns UP.
  - Given a failed deployment, when the team rolls back, then the previous release runs and its health check returns UP.
