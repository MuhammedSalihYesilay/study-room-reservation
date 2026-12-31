# Software Requirements Specification (SRS)

**Study Room and Laboratory Reservation** — SE Fall 2026, Group 21
Jira items: SRR-12 (skeleton), SRR-20 (models), SRR-39 (final version). Owner: Şekip Yaman Arslan. Status: **version 1.0**, final for the submission on 1 January 2027.

The structure follows the requirements document chapter of the course textbook (Chapter 4). Where the content already exists in another file, this document gives a short summary and links to that file, so there is a single source of truth. If a summary here and the linked file ever differ, the linked file is correct.

---

## 1. Introduction

### 1.1 Purpose
This document specifies a REST API that lets students and academic staff see which study rooms and laboratories are free, reserve them without conflicts and cancel their own reservations, and lets an administrator view and manage all reservations. It states what the system must do (user and system requirements), how well it must do it (non-functional requirements), its interfaces and the models that describe it.

### 1.2 Intended readers
- **Client** (simulated: library / laboratory administrator, role-player Mehmet Balcı): checks that the requirements describe what was asked for; reads sections 2, 5, 7.1 and 9.
- **Development team** (Group 21): builds and tests the system from sections 6–8 and the linked requirements table.
- **Course instructor**: assesses the requirements work; section 11 and `docs/change-log.md` show how the requirements changed.

### 1.3 Document conventions
- Requirement IDs: **UR-n** user requirement, **SR-n** system requirement, **NFR-n** non-functional requirement, **DR-n** organisational development requirement; **CR-n** change request, **Qn** open question.
- "shall" marks a mandatory statement. Priority values: Must, Should (MoSCoW).
- Requirement status values: Candidate, Approved, Implemented, Verified, Changed, Deferred.
- Times are Europe/Istanbul (UTC+3). A reservation interval is [start, end): it starts at `start` and is free again at `end`.

## 2. Scope

**Product goal:** library and laboratory users can see available rooms, reserve a room without conflicts and cancel their own reservations, while an administrator can view and manage all reservations.

**MVP (all implemented):** list the free intervals of every room a user may reserve on a day; create a reservation that follows the time rules; prevent conflicts, also for simultaneous requests; role-based access to laboratories; cancel own reservations at least 30 minutes before the start; administrator list, create and cancel.

**Deferred:** approval workflow for controlled laboratories, recurring reservations, e-mail / SMS notifications. **Out of scope:** real university authentication, external calendars, payments and door control, the library catalogue, a graphical user interface (decision 0001).

Details: `docs/scope.md` (SRR-4).

## 3. Stakeholders

| Stakeholder | Relation to the system |
|---|---|
| Student | Reserves and cancels study rooms (not laboratories). |
| Academic / lab staff | Reserves and cancels laboratories and study rooms. |
| Library / lab administrator (client) | Views, creates and cancels any reservation; final say on the rules. Role-player: Mehmet Balcı (Group 20). |
| Security / cleaning staff | Affected by usage times; represented by the administrator, not a user. |

The client is contacted weekly through the Product Owner; every session is recorded in `docs/meetings/`. Details: `docs/stakeholders.md` (SRR-4).

## 4. Glossary

| Term | Definition |
|---|---|
| Resource | A study room or a reservable laboratory. The list is fixed seed data: rooms 1–3 are study rooms, 4–5 laboratories (SR-20). |
| User | A student, an academic staff member or the administrator. Users and roles are synthetic seed data: user 1 administrator, 2–3 academic staff, 4–8 students. |
| Reservation | A booking of one resource by one user for a time interval [start, end). |
| Active reservation | A reservation that has not been cancelled; it blocks its time slot. |
| Unfinished reservation | An active reservation whose end time is after the time of the request (SR-21). A reservation that ends exactly at the request time has ended. |
| Opening hours | 08:00–23:00, every day; a reservation cannot start before 08:00 or end after 23:00. |
| Slot | Reservations start and end on a full or half hour (30-minute slots, SR-18). |
| Booking window | From the time of the request up to 7 days ahead (SR-5). |
| Free interval | A part of 08:00–23:00 on a day in which a resource has no active reservation (SR-15). |
| Administrator | The library / laboratory administrator; views and cancels any reservation and reserves under the same rules (SR-14, SR-19). |
| Conflict | A request for a time that is already taken by an active reservation of the same resource; answered with HTTP 409. |
| Test environment | Docker Compose on a GitHub-hosted runner, started for every deployment and health check (`docs/deployment.md`). |

## 5. User requirements definition

Source of truth: `docs/requirements/requirements.md` (requirements table v1, approved by the client on 3 December 2026; changes in `docs/change-log.md`).

| ID | User requirement (short) | Priority |
|---|---|---|
| UR-1 | See the resources a user may reserve and when each is free on a selected day | Must |
| UR-2 | A student reserves a free study room | Must |
| UR-3 | An academic staff member reserves a free laboratory or study room | Must |
| UR-4 | A user cancels their own reservation until 30 minutes before it starts | Must |
| UR-5 | The administrator views all reservations, cancels any of them and creates reservations under the same rules | Must |
| UR-6 | A rejected user is told why, in Turkish | Should |
| UR-7 | A user is never given a resource for a time already reserved by someone else | Must |

## 6. System requirements specification

### 6.1 Functional system requirements

Source of truth: `docs/requirements/requirements.md` (SR-1–SR-21). Grouped summary:

| Area | Requirements |
|---|---|
| Interval and time rules | SR-1 start before end; SR-2 08:00–23:00; SR-3 at most 4 hours; SR-4 at least 1 hour; SR-5 not in the past, at most 7 days ahead; SR-17 every day of the week; SR-18 full or half hours |
| Conflicts | SR-6 no overlap with an active reservation of the same resource; SR-7 adjacent intervals allowed; SR-8 cancelled reservations do not block; SR-9 at most one winner for simultaneous requests; SR-21 one unfinished active reservation per user (CR-2, also for the administrator: Q15) |
| Roles and access | SR-10 students reserve study rooms only, academic staff and the administrator also laboratories (v2, CR-1); SR-11 same rules for students and staff; SR-19 the administrator reserves under the same rules (v2, CR-1) |
| Cancellation | SR-12 own reservation at least 30 minutes before the start; SR-13 not another user's; SR-14 the administrator lists all reservations and cancels any at any time |
| Availability and data | SR-15 free intervals of a day; SR-16 no approval step; SR-20 fixed resource list |

Where each rule is checked in the code, with its Jira item and PR: rule table in `docs/srs/class-diagram.md`, section 3. Requirement → test → PR links: `docs/requirements/traceability.md`.

### 6.2 Form-based specifications
FS-1 (create a reservation) and FS-2 (cancel a reservation) in `docs/requirements/requirements.md`.

### 6.3 Decision tables and scenarios
DT-1 (cancellation) and SC-1 (a student reserves a study room), SC-2 (two users request the same slot at the same time), SC-3 (cancelling a reservation) in `docs/requirements/requirements.md`.

## 7. Interfaces

### 7.1 REST API

JSON over HTTP, Spring Boot (decision `docs/decisions/0001-rest-api-spring-boot.md`). Times are ISO date-times (Europe/Istanbul) in requests and in the reservation list, for example `2026-12-28T10:00`, and `HH:MM` in free intervals.

| Method and path | Request | Success | Use case, requirements |
|---|---|---|---|
| `POST /api/reservations` | Body `{resourceId, ownerId, start, end}` | **201** `{id}` | UC3a, UC3b; SR-1–SR-10, SR-16–SR-19, SR-21 |
| `POST /api/reservations/{id}/cancel?userId=…` | — | **200** `{id, status: "CANCELLED"}` | UC4, UC6; SR-12–SR-14 |
| `GET /api/reservations?userId=…` | `userId` must be the administrator | **200** `[{id, resourceId, ownerId, start, end, status}, …]`, ordered by start | UC5; SR-14 |
| `GET /api/rooms/free-slots?date=YYYY-MM-DD&userId=…` | — | **200** `{date, rooms: [{roomId, name, type, freeSlots: [{start, end}, …]}, …]}`, rooms in id order; a student gets study rooms only | UC1; SR-15, SR-10 |
| `GET /api/rooms/{roomId}/free-slots?date=YYYY-MM-DD` | — | **200** `{roomId, date, freeSlots: [{start, end}, …]}` | UC1; SR-15 |
| `GET /actuator/health` | — | **200** `{"status":"UP"}` | NFR-2 |

**Errors:** every rejection has the body `{status, error, message}` with a Turkish `message` that names the broken rule (NFR-4, UR-6):
- **409 Conflict**: the requested time of the resource is taken by an active reservation (SR-6), also for the losing one of two simultaneous requests (SR-9).
- **400 Bad Request**: any other broken rule (for example opening hours, duration, booking window, role, one active reservation, 30-minute cancellation limit, another user's reservation), an unknown user, resource or reservation, a reservation that is already cancelled, or a missing field ("Eksik alan: …").

The user's role is never taken from the request: the API reads the stored user (SRR-33). There is no login, because real authentication is out of scope; `ownerId` / `userId` identify a seeded test user.

The sequence of calls behind each endpoint: `docs/srs/sequence-diagrams.md` (SD-1–SD-4).

### 7.2 Persistence

- **Database:** PostgreSQL 16 at runtime (Docker Compose, `compose.yaml`), H2 in memory for tests (`test` profile).
- **Tables:** `reservation` (id, resource id, owner id, start, end, status), `resource` (id, name, type), `app_user` (id, name, role). The schema is created by Hibernate (`SRR_DDL_AUTO`, `update` in the test deployment); there is no migration tool.
- **Seed data:** the fixed resources and synthetic users are inserted at start-up if they are missing (`SeedData`, SRR-33). No personal data is stored.
- **Concurrency:** creating a reservation runs in one transaction inside one application lock (decision `docs/decisions/0002-booking-lock-for-simultaneous-requests.md`); cancelling reads the row with a write lock. The lock holds for one application instance, which is how the system is deployed.
- Configuration (database URL, user, password) comes from environment variables; see `docs/setup-guide.md`.

### 7.3 User interface
Not part of the MVP (decision 0001, confirmed at the Sprint 2 Review). Clients and tests use the REST API directly.

## 8. System models

| Model | File | Content |
|---|---|---|
| Use case diagram | `docs/srs/use-case-diagram.md` | Actors student, academic staff, administrator; UC1–UC7 and the endpoint of each |
| Class diagram | `docs/srs/class-diagram.md` | Domain model, design model of the four packages, and where each rule is checked |
| Sequence diagrams | `docs/srs/sequence-diagrams.md` | SD-1 create, SD-2 cancel, SD-3 free intervals of a room, SD-4 administrator list, SD-5 free intervals of all rooms, with failure paths |
| State diagram | `docs/srs/state-diagram.md` | Reservation lifecycle: requested → active → cancelled |

## 9. Non-functional requirements and constraints

Source of truth: `docs/requirements/requirements.md` (NFR-1–NFR-4, DR-1, DR-2).

| ID | Measurable criterion | How it is verified | Result (25 December 2026) |
|---|---|---|---|
| NFR-1 Performance | With 50 simulated users at the same time and at least 100 existing reservations, the 95th percentile of create-reservation responses is under 2 seconds | k6 load test in the test environment (`docs/load-test.md`, SRR-37) | Met: v0.2.0, 500 requests all 201, p95 484 ms |
| NFR-2 Availability | The health check reports UP for every hourly check between 08:00 and 23:00 over one test week | Hourly health check (`docs/deployment.md`, SRR-24, SRR-45); test week 24–30 December 2026 | Met: 105 of 105 checks UP, 0 DOWN, 0 missing (24–30 December 2026, 08:17–22:17); the 7 additional checks at 23:17 were also UP |
| NFR-3 Usability | At least 4 of 5 first-time student participants reserve a given room for a given slot without help within 2 minutes | Tested through the API with Postman and five students, because no user interface is built (Sprint 2 Review, decision 11); result and limitations in `docs/usability-test.md` | Threshold reached under the recorded conditions (30 December 2026) |
| NFR-4 Error messages | Every rejected reservation or cancellation returns a Turkish message naming the broken rule | API tests per rejection rule (SRR-35) | Met (PR #52) |
| DR-1 | Every change to `main` goes through a pull request with an approval with a comment and a green `build-and-test` check | Branch protection on `main` | In place since Sprint 1 |
| DR-2 | Every business rule is covered by automated tests written test-first and run in CI | `docs/tdd-evidence.md`, CI runs | Rules are covered by tests that run in every CI build; their TDD cycles (Red and Green) are recorded in `docs/tdd-evidence.md`. SR-17 has a regression test without a Red step; the traceability table gives the reason |

**Constraints:** Java 21, Spring Boot 3, Maven wrapper, JUnit 5, PostgreSQL / H2, GitHub Actions CI, Docker Compose; no paid services; synthetic data only (`docs/toolchain.md`).

## 10. Assumptions and open questions

**Assumptions:**
- Users, roles and resources are synthetic seed data; the system trusts the stored role of a test user, and no real authentication is done.
- The resource list is fixed (SR-20); changing it needs a code change.
- The system runs as one application instance; the booking lock depends on this (decision 0002).
- All times are Europe/Istanbul, which has no daylight saving time.

**Open questions:** all fifteen questions (Q1–Q15) are resolved; answers and sources in `docs/requirements/open-questions.md`. Q13 and Q14 led to change requests CR-1 and CR-2 (`docs/change-log.md`); Q15 kept SR-21 unchanged.

## 11. Change history

### 11.1 Document history

| Version | Date | Author | Change |
|---|---|---|---|
| 0.1 | 2026-12-02 | Şekip Yaman Arslan | SRS skeleton (SRR-12) |
| 0.2 | 2026-12-07 | Şekip Yaman Arslan | SRR-20: section 2 links `docs/scope.md`; section 8: use case and class diagrams updated for requirements table v1; sequence and state diagrams added |
| 1.0 | 2026-12-25 | Şekip Yaman Arslan | SRR-39: all sections written; REST API, persistence and NFR results; models updated to the code on `main` (class diagram v3, SD-2 redrawn, SD-3 and SD-4 added, state diagram v2) |
| 1.1 | 2026-12-25 | Şekip Yaman Arslan | SRR-47: free intervals of all rooms the user may reserve (section 2, section 7.1, SD-5) |
| 1.2 | 2026-12-30 | Muhammed Salih Yeşilay | SRR-44: NFR-3 row updated with the usability test |
| 1.3 | 2026-12-31 | İbrahim Özel | SRR-38: NFR-2 row updated with the result of the test week |

### 11.2 Requirement changes
See `docs/change-log.md` (CR-1: administrator may reserve laboratories; CR-2: one active reservation per user).
