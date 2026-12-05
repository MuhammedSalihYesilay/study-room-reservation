# Stakeholders

Owner: Product Owner (Batuhan Tunç). Jira item: SRR-4.
Initial table taken from the Sprint 1 Planning meeting of 23 November 2026; the Product Owner keeps it up to date.

## Client

- **Client (simulated):** University library and laboratory administrator.
- **Role-player:** Mehmet Balcı, a student from Group 20 of the same course. The client role is simulated; statements recorded from this person are simulated client statements.
- **Contact arrangement:** weekly feedback with the Product Owner on **Tuesdays**, arranged during the day or one day before by message (agreed on 3 December 2026). Every session is recorded (date, participants, findings, decisions) in `docs/meetings/` and `docs/requirements/reviews/`.
- **Independent requirement reviewer:** the client role-player (another team) and/or the course instructor.

## Stakeholder roles

| Role | Relation to the system | Goal | Possible conflict | Decision authority | Contact |
|---|---|---|---|---|---|
| Student | Uses the system to reserve and cancel study rooms (not laboratories) | Find and reserve a free room quickly | Wants long bookings; conflicts with maximum duration and fair use | None over rules; owns own reservations | Through the Product Owner |
| Academic / lab staff | Uses the system to reserve laboratories and study rooms | Reserve labs for sessions reliably | Competes with students for the same resources | None over rules; owns own reservations | Through the Product Owner |
| Library / lab administrator | Operates the system: views, creates and cancels any reservation (client) | Fair use, no double booking, simple management | Strict rules vs. user flexibility | Final say on rules (opening hours, duration, cancellation) | Weekly feedback slot with the Product Owner (role-player: Mehmet Balcı) |
| Security / cleaning staff | Affected by room usage times without using the system | Rooms empty outside opening hours | Late bookings would delay closing and cleaning | None; represented by the administrator | Represented by the administrator |

Role permissions were confirmed by the client on 3 December 2026 (`docs/meetings/2026-12-03-client-feedback.md`, open questions Q4, Q5 and Q11). Scope, MVP and deferred features: `docs/scope.md`.
