# Scope, MVP and Deferred Features

Owner: Product Owner (Batuhan Tunç). Jira item: SRR-4.
Sources: client interview of 25 November 2026 (`docs/meetings/2026-11-25-client-interview.md`), client feedback and review of 3 December 2026 (`docs/meetings/2026-12-03-client-feedback.md`, `docs/requirements/reviews/2026-12-03-mehmet-balci.md`), requirements table v1 (`docs/requirements/requirements.md`).

## 1. Problem and intended outcome

Students and academic staff need a simple way to find a free study room or laboratory and reserve it, without two people getting the same resource at the same time. The library / laboratory administrator needs to see and manage all reservations.

**Intended outcome:** users can see which resources are free, reserve one under clear rules, and cancel their own reservations; the administrator can view, create and cancel any reservation. Double booking does not happen.

## 2. System boundary and interfaces

| Inside the system | Outside the system |
|---|---|
| Reservation rules (opening hours, duration, 30-minute slots, advance window, overlap, simultaneous requests, cancellation) | Real university authentication (users and roles are synthetic test data) |
| Fixed list of study rooms and laboratories (seed data) | Managing the resource list through the system |
| Reservations and their lifecycle (active, cancelled) | External calendars, e-mail and SMS |
| Administrator view and actions | Payments, physical doors and access control |

**Interfaces:**
- **REST API** (JSON over HTTP) used by clients and tests; rejected requests return a Turkish message that names the broken rule (NFR-4).
- **Database:** PostgreSQL at runtime, H2 in tests.
- **Health check** (Spring Boot Actuator) for the test deployment (NFR-2).

**Actors:** student, academic staff, administrator (see `docs/stakeholders.md`).

## 3. MVP capabilities

| # | Capability | Requirements |
|---|---|---|
| 1 | List reservable resources and their free intervals for a selected day | UR-1, SR-15, SR-20 |
| 2 | Create a reservation that follows the time rules (08:00–23:00 every day, 1–4 hours, full or half hours, up to 7 days ahead, not in the past) | UR-2, UR-3, SR-1–SR-5, SR-17, SR-18 |
| 3 | Prevent conflicts: no overlapping active reservations, adjacent intervals allowed, at most one winner for simultaneous requests | UR-7, SR-6, SR-7, SR-9 |
| 4 | Role-based access: students reserve study rooms; academic staff reserve study rooms and laboratories | UR-2, UR-3, SR-10, SR-11 |
| 5 | Cancel own reservation at least 30 minutes before the start; cancelled slots become free | UR-4, SR-8, SR-12, SR-13 |
| 6 | Administrator view: list all reservations, create and cancel any reservation | UR-5, SR-14, SR-19 |

These six capabilities form one usable workflow: find a free slot → reserve → (cancel) → administrator oversight.

## 4. Deferred features (possible later versions)

| Feature | Why deferred | Source |
|---|---|---|
| Approval workflow for controlled laboratories (safety, equipment or departmental permission) | Not needed for standard reservations; to be handled as a change request if required | Client interview §2.2, §6 |
| Recurring or weekly reservations | Adds complex rules; not needed for the first version | Client interview §6 |
| E-mail and SMS notifications | Needs an external service; not needed for the first version | Client interview §6 |

## 5. Out of scope

- Integration with external calendar applications.
- Integration with the real university authentication system.
- Payments and physical door / access control.
- Book lending, book returns and catalogue management (the project is about reservations, not the library catalogue).

## 6. Feasibility

| Aspect | Assessment |
|---|---|
| Technology | Java 21, Spring Boot, Maven, PostgreSQL / H2 and GitHub Actions are familiar, free and already set up (SRR-1). |
| Team capability | Five developers; TDD and CI are new for some members, mitigated by pairing and the setup guide (risk R3). |
| Data | Synthetic users, roles and resources only; no personal data. |
| Infrastructure | Local development and a Docker-based test deployment; no paid services. |
| Time | Six weeks in three Sprints; scope narrowed in Sprint 1 (risk R6), deferred features above keep the MVP achievable. |
| External systems | None required; authentication and notifications are simulated or out of scope. |

## 7. Assumptions

- Users and their roles come from synthetic seed data; the system trusts the role given for a test user.
- The list of study rooms and laboratories is fixed seed data (client review, 3 December 2026).
