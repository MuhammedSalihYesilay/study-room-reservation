# Sequence Diagrams

Jira item: SRR-20. Owner: Şekip Yaman Arslan.
Sources: requirements table v1 (`docs/requirements/requirements.md`), use case diagram (`docs/srs/use-case-diagram.md`), class diagram (`docs/srs/class-diagram.md`) and decision record `docs/decisions/0001-rest-api-spring-boot.md` (REST API with Spring Boot).

The participants follow the existing packages: `api` (REST controller), `application` (service), `domain` (`Reservation`) and `infrastructure` (repository, database). Class names other than `Reservation` are the planned design; they are confirmed when the REST API (SRR-11) and persistence (SRR-10) are implemented. HTTP status codes are decided in SRR-11, so the diagrams only say "success" or "rejection".

## SD-1: Create a reservation (UC3a / UC3b)

Normal flow: a user reserves a free resource. Failure paths: a rule is broken, or the slot overlaps an active reservation of the same resource.

```mermaid
sequenceDiagram
    autonumber
    actor U as User (student / academic staff / administrator)
    participant C as ReservationController (api)
    participant S as ReservationService (application)
    participant R as Reservation (domain)
    participant Repo as ReservationRepository (infrastructure)
    participant DB as Database

    U->>C: Create reservation (resource, start, end)
    C->>S: create(user, resource, start, end)
    S->>S: Check role may reserve resource type (SR-10, SR-19)
    S->>S: Check start not in the past and at most 7 days ahead (SR-5)
    S->>R: new Reservation(start, end)
    Note over R: Constructor rules SR-1, SR-2, SR-3, SR-4, SR-18
    alt A rule is broken
        R-->>S: IllegalArgumentException (rule)
        S-->>C: Rejected (broken rule)
        C-->>U: Rejection with a Turkish message naming the rule (NFR-4)
        Note over U,DB: No reservation is created
    else All rules hold
        R-->>S: reservation
        S->>Repo: Find active reservations of the resource overlapping start to end
        Repo->>DB: Query (in the same transaction as the save, SR-9)
        DB-->>Repo: Result
        Repo-->>S: Overlapping active reservations
        alt An active reservation overlaps (SR-6)
            S-->>C: Rejected (overlap)
            C-->>U: Rejection with a Turkish message (NFR-4)
            Note over U,DB: Existing reservation is kept, no new reservation is created
        else No overlap (adjacent intervals allowed, SR-7, cancelled ones ignored, SR-8)
            S->>Repo: save(reservation as ACTIVE)
            Repo->>DB: Insert
            DB-->>Repo: Saved
            Repo-->>S: Saved reservation
            S-->>C: Created (no approval step, SR-16)
            C-->>U: Success with the reservation details
        end
    end
```

| Step | Requirements |
|---|---|
| Role and resource type (3) | SR-10 v2, SR-19 (students: study rooms only; academic staff and the administrator: study rooms and laboratories, CR-1) |
| Time window (4) | SR-5 |
| Constructor rules (5) | SR-1, SR-2, SR-3, SR-4, SR-18; same rules for every role (SR-11); every day accepted (SR-17) |
| Overlap check and save (10–21) | SR-6, SR-7, SR-8, SR-9, SR-16 |
| Rejection messages | UR-6, NFR-4 |

How simultaneous requests are kept to one winner (SR-9), for example a lock or a database constraint, is decided in SRR-7 and SRR-10; the diagram only shows that the overlap check and the save happen in one transaction.

## SD-2: Cancel own reservation (UC4)

Normal flow: a user cancels their own reservation at least 30 minutes before it starts. Failure paths: the reservation belongs to another user, or it is too late to cancel. The administrator's cancellation (UC6, SR-14) follows the same messages without the owner and 30-minute checks.

```mermaid
sequenceDiagram
    autonumber
    actor U as User (student / academic staff)
    participant C as ReservationController (api)
    participant S as ReservationService (application)
    participant Repo as ReservationRepository (infrastructure)
    participant R as Reservation (domain)
    participant DB as Database

    U->>C: Cancel reservation (reservation id)
    C->>S: cancel(user, reservationId, now)
    S->>Repo: findById(reservationId)
    Repo->>DB: Query
    DB-->>Repo: Reservation
    Repo-->>S: reservation (ACTIVE)
    S->>R: cancel(by user, now)
    alt User is not the owner (SR-13)
        R-->>S: Rejected (not the owner)
        S-->>C: Rejected
        C-->>U: Rejection with a Turkish message (NFR-4)
        Note over U,DB: Reservation stays ACTIVE
    else Less than 30 minutes before the start (SR-12)
        R-->>S: Rejected (too late)
        S-->>C: Rejected
        C-->>U: Rejection with a Turkish message (NFR-4)
        Note over U,DB: Reservation stays ACTIVE
    else Owner and at least 30 minutes before the start
        R-->>S: status = CANCELLED
        S->>Repo: save(reservation)
        Repo->>DB: Update
        DB-->>Repo: Saved
        S-->>C: Cancelled
        C-->>U: Success
        Note over U,DB: The time slot is free again (SR-8)
    end
```

| Step | Requirements |
|---|---|
| Owner check | SR-13 |
| 30-minute limit | UR-4, SR-12 (exactly 30 minutes before the start is allowed) |
| Cancelled slot is free again | SR-8 |
| Administrator variant | UR-5, SR-14 |
| Rejection messages | UR-6, NFR-4 |

Cancelling a reservation that does not exist or is already cancelled is not specified in requirements table v1; it is left to the REST API design (SRR-11).
