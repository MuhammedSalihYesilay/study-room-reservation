# Usability Test (NFR-3)

Jira: SRR-44. Requirement NFR-3 (`docs/requirements/requirements.md`): *at least 4 of 5 first-time student participants (not team members) shall reserve a given study room for a given slot without help within 2 minutes.*

## How it was done

| Item | Record |
|---|---|
| Date | 30 December 2026, about 14:24–14:37 |
| Facilitator | Muhammed Salih Yeşilay |
| Participants | 5 students, not team members, using the system for the first time. They are listed as P1–P5; no names or student numbers are recorded. |
| Version | Source code of `v1.0.0`, run on the facilitator's computer with `spring-boot:test-run`, the `test` profile and an in-memory H2 database with the synthetic seed data. Docker was not running, so PostgreSQL was not used. |
| Interface | Postman, because the product has no user interface (Sprint 2 Review, decision 11). The request `POST /api/reservations` was already open with an example body. |
| Task | Change the example body to study room 1, the given user id and the given one-hour slot on 2 January 2027, and send the request. |
| Success | The API answers 201 Created for the given room, user and slot. Time was measured by the facilitator by hand. |

## Results

| Participant | User id | Slot | Time | Result |
|---|---|---|---|---|
| P1 | 4 | 10:00–11:00 | 30 s | 201, reservation 2 |
| P2 | 6 | 12:00–13:00 | about 2 min | 201, reservation 3 |
| P3 | 7 | 13:00–14:00 | 30 s | 201, reservation 4 |
| P4 | 8 | 14:00–15:00 | 20 s | 201, reservation 5 |
| P5 | 5 | 11:00–12:00 | 27 s | 201, reservation 6 |

All 5 participants made the reservation. Four of them were clearly under 2 minutes, so the threshold (4 of 5) was reached under the conditions above. P2 needed about 2 minutes because the first task instructions were confusing. Reservation 1 was a trial request by the facilitator.

The Postman history shows 15 requests in total: 6 were accepted and 9 were not, for example an unchanged example body for a slot that was already taken (409 with the Turkish message).

## Limitations

- The participants were told which value belongs to which field, so the test does not show that a first-time user understands the request without an explanation.
- Postman is a developer tool. The result says little about how easy a real user interface would be; a user interface is future work and needs its own test.
- The group is small and the times were taken by hand.
