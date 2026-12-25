# Requirements Table

Owner: Product Owner (Batuhan Tunç). Jira item: SRR-3.
Course minimum: 6 user requirements, 12 system requirements, 4 measurable non-functional requirements (the sets may overlap).

Classification uses two separate dimensions:
- **Level:** User (U) or System (S)
- **Type:** Functional (F) or Non-functional (NF)

Status values: Candidate, Approved, Implemented, Verified, Changed, Deferred.
UR, SR and NFR rows were approved by the client in the review of 3 December 2026 (`docs/requirements/reviews/2026-12-03-mehmet-balci.md`).

**Version 1** (3 December 2026). Sources:
- **CI-1125:** client interview of 25 November 2026 (`docs/meetings/2026-11-25-client-interview.md`)
- **CF-1203:** client feedback session of 3 December 2026 (`docs/meetings/2026-12-03-client-feedback.md`)
- **CR-1203:** client review of 3 December 2026 (`docs/requirements/reviews/2026-12-03-mehmet-balci.md`)
- **CF-1208:** client feedback session of 8 December 2026 (`docs/meetings/2026-12-08-client-feedback.md`)
- **CF-1215:** client feedback session of 15 December 2026 (`docs/meetings/2026-12-15-client-feedback.md`)
- **CF-1222:** client feedback session of 22 December 2026 (`docs/meetings/2026-12-22-client-feedback.md`)
- **OQ:** `docs/requirements/open-questions.md`
- **Course guide:** course project guide (organisational requirements)

Terms: a *user* is a student or an academic staff member; a *resource* is a study room or a laboratory; an *active* reservation is one that has not been cancelled.

## User requirements

| ID | Statement | Level (U/S) | Type (F/NF) | Source | Rationale | Priority | Dependencies | Status | Version | Verification method |
|---|---|---|---|---|---|---|---|---|---|---|
| UR-1 | A user shall be able to see the resources they may reserve and when each one is free on a selected day. | U | F | CI-1125 §4.1–4.2 | Users need to find a free slot before reserving. | Must | SR-15, SR-10 | Approved | 1 | Acceptance test |
| UR-2 | A student shall be able to reserve a free study room for their own use. | U | F | CI-1125 §2; CF-1203 §2 (Q4) | Core reservation flow for students. | Must | SR-1–SR-10, SR-17, SR-18 | Approved | 1 | Acceptance test |
| UR-3 | An academic staff member shall be able to reserve a free laboratory or study room for their own use. | U | F | CI-1125 §2; CF-1203 §2, §4 (Q4, Q5) | Laboratories are reserved by academic staff. | Must | SR-1–SR-10 | Approved | 1 | Acceptance test |
| UR-4 | A user shall be able to cancel their own reservation until 30 minutes before it starts. | U | F | CI-1125 §3.3 | Frees resources the user no longer needs. | Must | SR-12, SR-13 | Approved | 1 | Acceptance test |
| UR-5 | The administrator shall be able to view all reservations, cancel any of them and create reservations under the same rules as other users. | U | F | CI-1125 §2, §3.3; CR-1203 | The administrator manages fair use of resources. | Must | SR-14, SR-19 | Approved | 1 | Acceptance test |
| UR-6 | A user whose request is rejected shall be told why, in Turkish. | U | F | CF-1203 §4 | Users must understand which rule they broke. | Should | NFR-4 | Approved | 1 | Acceptance test |
| UR-7 | A user shall never be given a resource for a time that is already reserved by someone else. | U | F | CI-1125 §3.4, §4.9; CR-1203 (wording) | Double booking is the main problem the client wants to avoid. | Must | SR-6, SR-9 | Approved | 1 | Acceptance test |

## System requirements

| ID | Statement | Level (U/S) | Type (F/NF) | Source | Rationale | Priority | Dependencies | Status | Version | Verification method |
|---|---|---|---|---|---|---|---|---|---|---|
| SR-1 | The system shall reject a reservation request whose start time is not before its end time; no reservation shall be created. | S | F | CI-1125 §3.1 | A reservation must cover a positive time interval. | Must | — | Approved | 1 | Unit test (TDD) |
| SR-2 | The system shall reject a reservation request that starts before 08:00 or ends after 23:00; a reservation starting at 08:00 or ending at 23:00 shall be allowed. | S | F | CI-1125 §3.1; CF-1203 §3 | Resources are only open 08:00–23:00. | Must | SR-1 | Approved | 1 | Unit test (TDD) |
| SR-3 | The system shall reject a reservation request longer than 4 hours; a reservation of exactly 4 hours shall be allowed. | S | F | CI-1125 §3.2; CF-1203 §3 | Fair use of resources. | Must | SR-1 | Approved | 1 | Unit test (TDD) |
| SR-4 | The system shall reject a reservation request shorter than 1 hour; a reservation of exactly 1 hour shall be allowed. | S | F | CF-1203 §4 | Prevents very short bookings that fragment the schedule. | Must | SR-1 | Approved | 1 | Unit test (TDD) |
| SR-5 | The system shall reject a reservation request that starts in the past or more than 7 days after the time of the request; a reservation starting exactly 7 days after the request shall be allowed. | S | F | CF-1203 §4; CR-1203 (7-day boundary) | Limits booking ahead to one week. | Should | SR-1 | Approved | 1 | Unit test (TDD) |
| SR-6 | The system shall reject a reservation request that overlaps an active reservation for the same resource; the existing reservation shall be kept and no new reservation shall be created. | S | F | CI-1125 §3.4; course guide user story example | Prevents double booking. | Must | SR-1 | Approved | 1 | Unit test (TDD) + integration test |
| SR-7 | The system shall accept a reservation that starts exactly when another active reservation for the same resource ends (adjacent intervals). | S | F | CI-1125 §3.4; CF-1203 §3 | Back-to-back use of a resource is allowed. | Must | SR-6 | Approved | 1 | Unit test (TDD) |
| SR-8 | A cancelled reservation shall not block new reservations for its time slot. | S | F | CI-1125 §3.3–3.4 | Cancelled slots become available again. | Must | SR-6, SR-12 | Approved | 1 | Unit test (TDD) |
| SR-9 | When two requests for the same resource and an overlapping time slot are processed at the same time, the system shall create at most one active reservation and reject the other request. | S | F | CI-1125 §3.4; CF-1203 §3; CF-1215 (first request wins) | Concurrency must not cause double booking. | Must | SR-6 | Approved | 1 | Integration test (concurrent requests against the database) |
| SR-10 | The system shall allow students to reserve study rooms only, and academic staff and the administrator to reserve study rooms and laboratories; a student's request for a laboratory shall be rejected. | S | F | CF-1203 §2, §4 (Q4, Q5); CF-1208 (Q13) | Laboratories are for academic staff and the administrator. | Must | — | Changed | 2 | Unit test (TDD) |
| SR-11 | The system shall apply the same duration, opening-hour and cancellation rules to students and academic staff. | S | F | CI-1125 §2.1; CF-1203 §3 | Rules stay simple and testable for everyone. | Must | SR-2–SR-4, SR-12 | Approved | 1 | Unit test (TDD) |
| SR-12 | The system shall accept a user's cancellation of their own reservation if it is made at least 30 minutes before the start; otherwise the cancellation shall be rejected and the reservation shall stay active. | S | F | CI-1125 §3.3; CF-1203 §3 | Late cancellations leave resources unused. | Must | — | Approved | 1 | Unit test (TDD) |
| SR-13 | The system shall reject a regular user's attempt to cancel a reservation owned by another user. | S | F | CI-1125 §2 | Users manage only their own reservations. | Must | SR-12 | Approved | 1 | Unit test (TDD) |
| SR-14 | The system shall allow the administrator to list all reservations and to cancel any reservation at any time, without the 30-minute limit. | S | F | CI-1125 §2, §3.3; CF-1203 §3 | Administrator authority over all reservations. | Must | SR-12 | Approved | 1 | Unit test + API test |
| SR-15 | For a selected day, the system shall list each reservable resource with its free intervals between 08:00 and 23:00, excluding active reservations. | S | F | CI-1125 §4.2 | Supports UR-1. | Must | SR-2, SR-8 | Approved | 1 | Integration test |
| SR-16 | A valid reservation request shall create an active reservation immediately, without a separate approval step, for study rooms and laboratories. | S | F | CI-1125 §2.2; CF-1203 §3 | No approval workflow in the MVP. | Must | SR-1–SR-10 | Approved | 1 | Unit test |
| SR-17 | The system shall accept reservations on every day of the week, including weekends and public holidays, within the opening hours of SR-2. | S | F | CR-1203 | Resources are open every day. | Must | SR-2 | Approved | 1 | Unit test (TDD) |
| SR-18 | The system shall reject a reservation request whose start or end time is not on a full or half hour (e.g. 11:00 or 11:30 is allowed, 11:17 is rejected). | S | F | CR-1203 | Reservations use 30-minute slots. | Must | SR-1 | Approved | 1 | Unit test (TDD) |
| SR-19 | The system shall allow the administrator to create reservations for study rooms and laboratories; the same rules (SR-1–SR-9, SR-17, SR-18) shall apply to them. | S | F | CR-1203; CF-1208 (Q13) | The administrator may book on behalf of the library or laboratory. | Should | SR-1–SR-9, SR-10 | Changed | 2 | Unit test |
| SR-20 | The system shall use a fixed list of study rooms and laboratories; adding or removing resources through the system is not required in the MVP. | S | F | CR-1203 | Keeps the MVP small; the resource list rarely changes. | Should | — | Approved | 1 | Review of seed data |
| SR-21 | The system shall reject a reservation request from a user who already has an active reservation that has not ended yet. | S | F | CF-1215 (Q14), CF-1222 (Q15) | Fair use: one reservation per user at a time. | Must | SR-6, SR-8 | Approved | 1 | Unit test (TDD) |

## Non-functional requirements

| ID | Statement | Level (U/S) | Type (F/NF) | Source | Rationale | Priority | Dependencies | Status | Version | Verification method |
|---|---|---|---|---|---|---|---|---|---|---|
| NFR-1 | **Performance.** With 50 simulated users sending reservation requests at the same time, the system shall answer each create-reservation request within 2 seconds (95th percentile). Conditions: test deployment, database with at least 100 existing reservations. | S | NF | CF-1203 §4 (threshold and workload); team (database size, environment) | Users should not wait for a booking result. | Should | SR-1–SR-9 | Approved | 1 | Load test with recorded results |
| NFR-2 | **Availability.** In the test deployment, the health check shall report UP for every hourly check between 08:00 and 23:00 over one test week. | S | NF | CF-1203 §4 | Resources can be booked during opening hours. | Should | — | Approved | 1 | Health check log |
| NFR-3 | **Usability.** At least 4 of 5 first-time student participants (not team members) shall reserve a given study room for a given slot without help within 2 minutes. | U | NF | CF-1203 §4 (task, threshold); team (number of participants) | The system must be easy to use without training. | Should | UR-2 | Approved | 1 | Usability test with recorded results |
| NFR-4 | **Error messages.** Every rejected reservation or cancellation request shall return a Turkish message that names the rule that was broken (e.g. opening hours, maximum duration, overlap). | S | NF | CF-1203 §4 | Users need to know how to correct their request. | Should | SR-1–SR-14 | Approved | 1 | API test per rejection rule |

## Organisational development requirements

| ID | Statement | Level (U/S) | Type (F/NF) | Source | Rationale | Priority | Dependencies | Status | Version | Verification method |
|---|---|---|---|---|---|---|---|---|---|---|
| DR-1 | Every change to `main` shall go through a pull request with at least one approval that includes a comment, and a green `build-and-test` check. | S | NF | Course guide; Sprint 1 Planning | Review and automated verification of every shared change. | Must | — | Candidate | 1 | Branch protection settings + PR history |
| DR-2 | Every business rule (SR-1–SR-14) shall be covered by automated tests that run in CI, written test-first. | S | NF | Course guide | Rules are verified on every change. | Must | — | Candidate | 1 | CI runs + `docs/tdd-evidence.md` |

## Form-based specifications (minimum 2)

### FS-1: Create reservation

| Field | Specification |
|---|---|
| **Function** | Create a reservation |
| **Description** | Creates an active reservation for one resource and one time interval if every reservation rule holds; otherwise rejects the request and creates nothing. |
| **Inputs** | Requesting user (identifier and role: student, academic staff or administrator), resource (identifier and type: study room or laboratory), start date-time, end date-time |
| **Source** | REST API request from the client application or a test |
| **Outputs** | On success: the created reservation (resource, user, start, end, status = active). On rejection: an error that names the broken rule, in Turkish (NFR-4). |
| **Destination** | The caller; on success the reservation is stored in the database |
| **Action** | Check, in order: start before end (SR-1); start and end on a full or half hour (SR-18); within 08:00–23:00 on the same day, every day of the week (SR-2, SR-17); length at least 1 hour (SR-4) and at most 4 hours (SR-3); not in the past and at most 7 days after the request (SR-5); the role may reserve this resource type (SR-10); no overlap with an active reservation of the same resource, adjacent intervals allowed (SR-6, SR-7); the requesting user has no active reservation that has not ended yet (SR-21). If all checks pass, create the reservation as active with no approval step (SR-16). |
| **Requires** | A fixed list of resources (SR-20); the requesting user and role are known (synthetic test data) |
| **Pre-condition** | The resource exists in the resource list. |
| **Post-condition** | Success: exactly one new active reservation exists for the interval; existing reservations are unchanged. Rejection: no reservation is created and existing reservations are unchanged. |
| **Side effects** | When two requests for the same resource and an overlapping interval arrive at the same time, at most one succeeds (SR-9). |

### FS-2: Cancel reservation

| Field | Specification |
|---|---|
| **Function** | Cancel a reservation |
| **Description** | Changes an active reservation to cancelled if the requester has the authority and the time limit allows it. |
| **Inputs** | Requesting user (identifier and role), reservation identifier, time of the request |
| **Source** | REST API request from the client application or a test |
| **Outputs** | On success: the reservation with status = cancelled. On rejection: an error that names the reason, in Turkish (NFR-4). |
| **Destination** | The caller; the status change is stored in the database |
| **Action** | If the requester is the administrator, cancel (SR-14). Otherwise, if the requester is not the owner, reject (SR-13). Otherwise, if the request is at least 30 minutes before the start, cancel; else reject (SR-12). See DT-1. |
| **Requires** | The reservation exists and is active |
| **Pre-condition** | The reservation is active. |
| **Post-condition** | Success: the reservation is cancelled and its time slot is free for new reservations (SR-8). Rejection: the reservation stays active. |
| **Side effects** | None. |

## Decision table (minimum 1)

### DT-1: Cancellation of a reservation (SR-12, SR-13, SR-14)

| Condition / action | R1 | R2 | R3 | R4 |
|---|---|---|---|---|
| Requester is the administrator | Y | N | N | N |
| Requester owns the reservation | – | N | Y | Y |
| Request is at least 30 minutes before the start | – | – | Y | N |
| **Cancel the reservation** | X | | X | |
| **Reject; reservation stays active** | | X | | X |

"–" means the condition does not affect the outcome. Example values: a reservation starting at 14:00 can be cancelled by its owner until 13:30 (R3) but not at 13:40 (R4); the administrator can cancel it at 13:55 (R1).

## Scenarios (minimum 3)

### SC-1: A student reserves a study room

- **Initial conditions:** Study room A is in the resource list and has no active reservation on the selected day. The student is known to the system. The request is made on a day before the reservation date, within the 7-day window.
- **Normal flow:**
  1. The student asks for the free intervals of study room A on the selected day (SR-15).
  2. The system lists the free intervals between 08:00 and 23:00.
  3. The student requests study room A from 10:00 to 12:00.
  4. The system checks the rules (FS-1) and creates an active reservation.
- **Exceptions:**
  - The student requests a laboratory → rejected, laboratories are for academic staff and the administrator (SR-10).
  - 10:00–14:30 → rejected, longer than 4 hours (SR-3). 10:00–10:30 → rejected, shorter than 1 hour (SR-4). 10:15–11:15 → rejected, not on a full or half hour (SR-18). 07:30–08:30 → rejected, outside opening hours (SR-2). More than 7 days ahead or in the past → rejected (SR-5).
  - In every exception the system shows the reason in Turkish and creates no reservation (NFR-4).
- **Concurrent activities:** another user may reserve study room A at an adjacent interval (12:00–13:00) at the same time; both succeed (SR-7).
- **Final state:** one active reservation for study room A, 10:00–12:00, owned by the student.

### SC-2: Two users request the same slot at the same time

- **Initial conditions:** Laboratory L1 has no active reservation from 14:00 to 16:00. Two academic staff members are known to the system.
- **Normal flow:**
  1. Both users send a request for laboratory L1, 14:00–16:00, at the same moment.
  2. The system processes the requests so that the overlap check and the creation of the reservation cannot interleave.
  3. The first request to complete creates an active reservation.
  4. The second request is rejected because it overlaps the new active reservation (SR-6, SR-9).
- **Exceptions:** if one of the requests also breaks another rule (e.g. longer than 4 hours), it is rejected for that rule and the other request succeeds.
- **Concurrent activities:** this scenario is the concurrent case; it is verified with an integration test against the database (SRR-21).
- **Final state:** exactly one active reservation for laboratory L1, 14:00–16:00; the other user receives a rejection naming the overlap.

### SC-3: Cancelling a reservation

- **Initial conditions:** A student owns an active reservation for study room A from 14:00 to 15:00 today.
- **Normal flow:**
  1. At 13:20 the student cancels the reservation.
  2. The request is at least 30 minutes before the start, so the system cancels it (DT-1, R3).
  3. Study room A from 14:00 to 15:00 is shown as free again (SR-8, SR-15).
- **Exceptions:**
  - At 13:40 the student tries to cancel → rejected, less than 30 minutes before the start; the reservation stays active (DT-1, R4).
  - Another student tries to cancel it → rejected, not the owner (DT-1, R2).
  - At 13:55 the administrator cancels it → accepted (DT-1, R1).
- **Concurrent activities:** right after the cancellation another user may reserve study room A from 14:00 to 15:00; the request succeeds because the cancelled reservation does not block the slot (SR-8).
- **Final state:** the student's reservation is cancelled and the slot is free (or reserved by the next user).
