# Class Diagram (Core Domain)

Jira item: SRR-12 (version 1), SRR-20 (version 2). Owner: Şekip Yaman Arslan.
Scope: the core domain in `edu.mcbu.srr.domain` (resource, reservation, user). It is an analysis-level model: attributes are limited to what requirements table v1 (`docs/requirements/requirements.md`) needs. The code grows into it test-first, one Jira item at a time (SRR-9 introduced `Reservation` with `start` and `end`).

```mermaid
classDiagram
    direction LR

    class Resource {
        -Long id
        -String name
        -ResourceType type
    }

    class ResourceType {
        <<enumeration>>
        STUDY_ROOM
        LABORATORY
    }

    class User {
        -Long id
        -String name
        -Role role
    }

    class Role {
        <<enumeration>>
        STUDENT
        ACADEMIC_STAFF
        ADMINISTRATOR
    }

    class Reservation {
        -Long id
        -LocalDateTime start
        -LocalDateTime end
        -ReservationStatus status
        +Reservation(start, end)
        +cancel(by: User, now: LocalDateTime)
        +overlaps(other: Reservation) boolean
    }

    class ReservationStatus {
        <<enumeration>>
        ACTIVE
        CANCELLED
    }

    Resource "1" <-- "0..*" Reservation : reserves
    User "1" <-- "0..*" Reservation : owned by
    Resource --> "1" ResourceType
    User --> "1" Role
    Reservation --> "1" ReservationStatus

    note for Role "SR-10 v2: STUDENT reserves study rooms only; ACADEMIC_STAFF and ADMINISTRATOR reserve study rooms and laboratories. SR-19: ADMINISTRATOR creates reservations under the same rules"
    note for Resource "SR-20: fixed list (seed data)"
```

## Multiplicities

| Association | Multiplicity | Meaning |
|---|---|---|
| Reservation → Resource | each reservation has exactly **1** resource; a resource has **0..\*** reservations | A reservation is always for one study room or laboratory. |
| Reservation → User (owner) | each reservation has exactly **1** owner; a user has **0..\*** reservations | Users cancel only their own reservations (unless administrator). |
| Resource → ResourceType | exactly **1** | Study room or laboratory. |
| User → Role | exactly **1** | Student, academic staff or administrator. |
| Reservation → ReservationStatus | exactly **1** | Cancelled reservations do not block the slot. |

## Reservation rules and where they are checked

Rule values come only from the client (requirements table v1). "Checked in" for rules that are not implemented yet is the design proposal; the owner of the Jira item confirms it in the PR.

| Rule | Requirement | Jira item | Checked in | Status |
|---|---|---|---|---|
| Start must be before end | SR-1 | SRR-9 | `Reservation` constructor | Implemented (PR #11) |
| Within opening hours 08:00–23:00 | SR-2 | SRR-6 | `Reservation` constructor | Implemented (PR #18) |
| At most 4 hours; exactly 4 hours allowed | SR-3 | SRR-8 | `Reservation` constructor | Implemented (PR #17) |
| At least 1 hour; exactly 1 hour allowed | SR-4 | SRR-14 | `Reservation` constructor (needs only start and end) | Implemented (PR #24) |
| Start and end on a full or half hour | SR-18 | SRR-18 | `Reservation` constructor (needs only start and end) | Implemented (PR #29) |
| Every day of the week, including weekends and public holidays | SR-17 | SRR-17 | No separate check: no rule rejects a day; a test shows that a weekend reservation is accepted | Implemented (PR #19) |
| Not in the past; at most 7 days after the request (exactly 7 days allowed) | SR-5 | SRR-15 | `BookingWindowRule.requireWithinBookingWindow(start)`, called by `ReservationService.book` before a `Reservation` is created; the request time comes from the `Clock` bean in `ClockConfig` (Europe/Istanbul) | Implemented (PR #33; used in `book` since PR #38) |
| Students reserve study rooms only; academic staff and the administrator reserve study rooms and laboratories (SR-10 v2, CR-1) | SR-10 | SRR-16 | Needs the owner's `Role` and the resource's `ResourceType`; a separate rule `ResourceAccessRule.requireAllowed(role, type)` is called before a `Reservation` is created | Implemented as a rule (PR #27); not called from `ReservationService.book` yet |
| Administrator creates reservations under the same rules, including laboratories | SR-19 | SRR-19 | Same checks as above (the administrator may reserve laboratories, client feedback 2026-12-08, CR-1) | Planned |
| No overlap with an active reservation of the same resource; adjacent intervals allowed; cancelled reservations do not block | SR-6, SR-7, SR-8 | SRR-7 | `ReservationService.book` loads the active reservations of the requested room and applies `OverlapRule` before saving. | Implemented (PR #35) |
| At most one active reservation per user until it has ended; a reservation that ends exactly at the request time has ended; cancelled reservations do not count | SR-21 | SRR-31 | `ActiveReservationLimitRule.requireNoUnfinishedReservation(activeReservationEnds)`, called by `ReservationService.book` after the overlap check with the end times of the user's active reservations; the request time comes from the `Clock` bean in `ClockConfig` (Europe/Istanbul) | Implemented (PR #36) |
| At most one active reservation for simultaneous overlapping requests | SR-9 | SRR-21 | `ReservationService.book` runs the checks and the insert in one transaction inside one application lock and commits before releasing it (decision 0002) | Implemented (PR #40) |
| User cancels own reservation at least 30 minutes before the start; not another user's | SR-12, SR-13 | — (no Jira item yet) | `cancel` | Planned |
| Administrator cancels any reservation at any time | SR-14 | — (no Jira item yet) | `cancel` | Planned |

The same rules apply to students and academic staff (SR-11). `OverlapRule` owns the overlap comparison. The `cancel` operation is planned. The reservation lifecycle (active, cancelled) is shown in `docs/srs/state-diagram.md`.

Change from version 1: rule table now uses requirement IDs and covers the rules added on 3 December 2026 (SR-4, SR-5, SR-10, SR-17–SR-20); notes for role / resource-type access and the fixed resource list. Update of 11 December 2026: SR-10 v2 / SR-19 (administrator may reserve laboratories, CR-1) and current status of each rule.
