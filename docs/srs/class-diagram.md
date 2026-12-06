# Class Diagram (Core Domain)

Jira item: SRR-12. Owner: Şekip Yaman Arslan.
Scope: the core domain in `edu.mcbu.srr.domain` (resource, reservation, user). It is an analysis-level model: attributes are limited to what the client interview and the backlog need. The code grows into it test-first, one Jira item at a time (SRR-9 introduced `Reservation` with `start` and `end`).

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

| Rule | Value (client interview §3) | Jira item | Checked in |
|---|---|---|---|
| Start must be before end | — | SRR-9 | `Reservation` constructor |
| Within opening hours | 08:00–23:00 | SRR-6 | `Reservation` constructor |
| Maximum duration | 4 hours, exactly 4 hours allowed | SRR-8 | `Reservation` constructor |
| No overlap with an active reservation of the same resource; adjacent intervals allowed | — | SRR-7 (Sprint 2) | Not in the constructor: the check needs the other active reservations of the same resource. `overlaps` compares two reservations; checking a new request against all of them belongs where reservations are created and stored (decided in SRR-7). |
| User cancellation | at least 30 minutes before the start; administrator at any time | later Sprint | `cancel` |

`overlaps` and `cancel` are planned operations from the backlog; they are not implemented yet.
