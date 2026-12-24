# Sequence Diagrams

Jira item: SRR-20. Owner: Şekip Yaman Arslan.
Sources: requirements table v1 (`docs/requirements/requirements.md`), use case diagram (`docs/srs/use-case-diagram.md`), class diagram (`docs/srs/class-diagram.md`) and decision record `docs/decisions/0001-rest-api-spring-boot.md` (REST API with Spring Boot).

The participants follow the existing packages: `api` (REST controller), `application` (service), `domain` (`Reservation`) and `infrastructure` (repository, database). SD-1 uses the implemented names (`ReservationController`, `ReservationService.book`, `ReservationJpaRepository`; SRR-10, SRR-7, SRR-11). SD-2 still shows the planned `cancel` design. The REST API returns 201 on success and 400 on a rejection (SRR-11); the diagrams only say "success" or "rejection".

## SD-1: Create a reservation (UC3a / UC3b)

Normal flow: a user reserves a free resource. Failure paths: a rule is broken, the slot overlaps an active reservation of the same resource, or the user already has an active reservation that has not ended (SR-21).

```mermaid
sequenceDiagram
    autonumber
    actor U as User (student / academic staff / administrator)
    participant C as ReservationController (api)
    participant S as ReservationService (application)
    participant R as Reservation (domain)
    participant Repo as ReservationJpaRepository (infrastructure)
    participant DB as Database

    U->>C: Create reservation (resource, start, end)
    C->>S: book(resourceId, ownerId, start, end)
    Note over S: Booking lock taken, transaction started (SR-9, decision 0002)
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
        S->>Repo: findByResourceIdAndStatus(resourceId, ACTIVE)
        Repo->>DB: Query (in the same transaction as the save, SR-9)
        DB-->>Repo: Result
        Repo-->>S: Active reservations of the resource
        alt An active reservation overlaps (SR-6)
            S-->>C: Rejected (overlap)
            C-->>U: 409 Conflict with a Turkish message (NFR-4)
            Note over U,DB: Existing reservation is kept, no new reservation is created
        else No overlap (adjacent intervals allowed, SR-7, cancelled ones ignored, SR-8)
            S->>Repo: findByOwnerIdAndStatus(ownerId, ACTIVE)
            Repo->>DB: Query
            DB-->>Repo: Result
            Repo-->>S: Active reservations of the user
            alt An active reservation of the user has not ended (SR-21)
                S-->>C: Rejected (one active reservation per user)
                C-->>U: Rejection with a Turkish message (NFR-4)
                Note over U,DB: No new reservation is created
            else No unfinished active reservation (ended or cancelled ones do not count)
                S->>Repo: save(reservation as ACTIVE)
                Repo->>DB: Insert
                DB-->>Repo: Saved
                Repo-->>S: Saved reservation
                S-->>C: Created (no approval step, SR-16)
                C-->>U: Success with the reservation details
            end
        end
    end
    Note over S,DB: Transaction committed or rolled back, then the booking lock is released
```

| Step | Requirements |
|---|---|
| Role and resource type (3) | SR-10 v2, SR-19 (students: study rooms only; academic staff and the administrator: study rooms and laboratories, CR-1). `ResourceAccessRule` exists (SRR-16, #27) but is not called from `book` on `main` yet. |
| Time window (4) | SR-5 (`BookingWindowRule`, #33, called in `book` since #38) |
| Constructor rules (5) | SR-1, SR-2, SR-3, SR-4, SR-18; same rules for every role (SR-11); every day accepted (SR-17) |
| Overlap check (10–15) | SR-6, SR-7, SR-8 (`OverlapRule`, #35) |
| One active reservation per user (16–21) | SR-21, CR-2 (`ActiveReservationLimitRule`, #36) |
| Save (22–27) | SR-16; SR-9 because steps 3–27 run inside the booking lock (#40) |
| Rejection messages | UR-6, NFR-4 (SRR-35); 409 for an overlap, also for the losing simultaneous request (SR-9), 400 for the other rules |

Simultaneous requests (SR-9) are handled by one application lock (SRR-21, #40, decision `docs/decisions/0002-booking-lock-for-simultaneous-requests.md`): `book` takes the lock, runs the checks and the insert in one transaction and commits before it releases the lock, so a second request sees the first reservation. The lock holds within one application instance; the decision record says when it must be replaced by a database lock.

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
| Administrator variant | UR-5, SR-14 (SRR-32): `cancel` skips the owner check and the 30-minute limit when the stored role is administrator |
| Rejection messages | UR-6, NFR-4 |

Cancelling a reservation that does not exist or is already cancelled is not specified in requirements table v1; it is left to the REST API design (SRR-11).
