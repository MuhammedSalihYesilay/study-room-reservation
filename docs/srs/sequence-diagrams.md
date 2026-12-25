# Sequence Diagrams

Jira item: SRR-20 (version 1), SRR-39 (final version). Owner: Şekip Yaman Arslan.
Sources: requirements table v1 (`docs/requirements/requirements.md`), use case diagram (`docs/srs/use-case-diagram.md`), class diagram (`docs/srs/class-diagram.md`) and decision record `docs/decisions/0001-rest-api-spring-boot.md` (REST API with Spring Boot).

The participants are the classes on `main` in the packages `api` (REST controllers), `application` (services), `domain` (`Reservation` and the rule classes) and `infrastructure` (repositories, database); see the design model in `docs/srs/class-diagram.md`. HTTP answers: 201 when a reservation is created, 200 for a cancellation or a list, **409** when the requested time is already taken (SR-6, SR-9), **400** for every other broken rule or missing field. Every rejection carries a Turkish message that names the rule (NFR-4, SRR-35).

| Diagram | Use case | Endpoint |
|---|---|---|
| SD-1 Create a reservation | UC3a, UC3b | `POST /api/reservations` |
| SD-2 Cancel a reservation | UC4, UC6 | `POST /api/reservations/{id}/cancel?userId=…` |
| SD-3 Free intervals of a room | UC1 | `GET /api/rooms/{roomId}/free-slots?date=YYYY-MM-DD` |
| SD-4 Administrator lists all reservations | UC5 | `GET /api/reservations?userId=…` |
| SD-5 Free intervals of all rooms the user may reserve | UC1 | `GET /api/rooms/free-slots?date=YYYY-MM-DD&userId=…` |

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

    U->>C: POST /api/reservations {resourceId, ownerId, start, end}
    C->>S: book(resourceId, ownerId, start, end)
    Note over S: Booking lock taken, transaction started (SR-9, decision 0002)
    S->>S: Load stored user and resource, check role may reserve type (SR-10, SR-19)
    S->>S: Check start not in the past and at most 7 days ahead (SR-5)
    S->>R: new Reservation(start, end)
    Note over R: Constructor rules SR-1, SR-2, SR-3, SR-4, SR-18
    alt A rule is broken
        R-->>S: IllegalArgumentException (rule)
        S-->>C: Rejected (broken rule)
        C-->>U: 400 with a Turkish message naming the rule (NFR-4)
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
                C-->>U: 400 with a Turkish message (NFR-4)
                Note over U,DB: No new reservation is created
            else No unfinished active reservation (ended or cancelled ones do not count)
                S->>Repo: save(reservation as ACTIVE)
                Repo->>DB: Insert
                DB-->>Repo: Saved
                Repo-->>S: Saved reservation
                S-->>C: Created (no approval step, SR-16)
                C-->>U: 201 Created with the reservation id
            end
        end
    end
    Note over S,DB: Transaction committed or rolled back, then the booking lock is released
```

| Step | Requirements |
|---|---|
| Role and resource type (3) | SR-10 v2, SR-19 (students: study rooms only; academic staff and the administrator: study rooms and laboratories, CR-1). `ResourceAccessRule` with the role of the stored user and the type of the stored resource, never values from the request (SRR-33, #45). An unknown user or resource is rejected with 400. |
| Time window (4) | SR-5 (`BookingWindowRule`, #33, called in `book` since #38). Steps 3 and 4 reject with 400 before a `Reservation` is created, in the same way as the constructor rules. |
| Constructor rules (5) | SR-1, SR-2, SR-3, SR-4, SR-18; same rules for every role (SR-11); every day accepted (SR-17) |
| Overlap check (10–15) | SR-6, SR-7, SR-8 (`OverlapRule`, #35) |
| One active reservation per user (16–21) | SR-21, CR-2 (`ActiveReservationLimitRule`, #36); also for the administrator (Q15, #51) |
| Save (22–27) | SR-16; SR-9 because steps 3–27 run inside the booking lock (#40) |
| Rejection messages | UR-6, NFR-4 (SRR-35); 409 for an overlap, also for the losing simultaneous request (SR-9), 400 for the other rules |

Simultaneous requests (SR-9) are handled by one application lock (SRR-21, #40, decision `docs/decisions/0002-booking-lock-for-simultaneous-requests.md`): `book` takes the lock, runs the checks and the insert in one transaction and commits before it releases the lock, so a second request sees the first reservation. The lock holds within one application instance; the decision record says when it must be replaced by a database lock.

## SD-2: Cancel a reservation (UC4, UC6)

Normal flow: a user cancels their own active reservation at least 30 minutes before it starts, or the administrator cancels any active reservation at any time. Failure paths: the reservation does not exist, it belongs to another user, it is too late to cancel, or it is already cancelled.

```mermaid
sequenceDiagram
    autonumber
    actor U as User (student / academic staff / administrator)
    participant C as ReservationController (api)
    participant S as ReservationService (application)
    participant Rule as CancellationRule (domain)
    participant E as ReservationEntity (infrastructure)
    participant Repo as ReservationJpaRepository (infrastructure)
    participant DB as Database

    U->>C: POST /api/reservations/{id}/cancel?userId=...
    C->>S: cancel(reservationId, userId)
    Note over S: Request time from the Clock bean, one transaction
    S->>Repo: findForUpdateById(reservationId)
    Repo->>DB: Query with a write lock
    DB-->>Repo: Row
    Repo-->>S: Reservation row, or none
    alt No such reservation
        S-->>C: Rejected (not found)
        C-->>U: 400 with a Turkish message (NFR-4)
    else Found
        S->>S: Is the stored role of userId ADMINISTRATOR? (SR-14)
        opt Not the administrator
            S->>Rule: requireAllowed(userId, ownerId, start, now)
            alt Not the owner (SR-13) or less than 30 minutes before the start (SR-12)
                Rule-->>S: IllegalArgumentException
                S-->>C: Rejected
                C-->>U: 400 with a Turkish message (NFR-4)
                Note over U,DB: Reservation stays ACTIVE
            end
        end
        S->>E: cancel()
        alt Already CANCELLED
            E-->>S: IllegalArgumentException
            S-->>C: Rejected
            C-->>U: 400 with a Turkish message (NFR-4)
        else ACTIVE
            E-->>S: status = CANCELLED
            S->>DB: Commit (status updated)
            S-->>C: CANCELLED
            C-->>U: 200 {id, status: CANCELLED}
            Note over U,DB: The time slot is free again (SR-8)
        end
    end
```

| Part | Requirements |
|---|---|
| Write lock on the row (`findForUpdateById`) | Two cancellations of the same reservation run one after the other (SRR-34) |
| Owner check | SR-13 (`CancellationRule`, SRR-34, #48) |
| 30-minute limit | UR-4, SR-12; exactly 30 minutes before the start is allowed |
| Administrator | UR-5, SR-14 (SRR-32, #54): the rule is skipped when the **stored** role is administrator, so the role cannot be claimed in the request |
| Already cancelled, not found | API design (SRR-34): rejected with 400 |
| Cancelled slot is free again | SR-8: `book` and the free intervals (SD-3) load only active reservations |
| Rejection messages | UR-6, NFR-4 |

In the code, the rule and the state change are separate: `CancellationRule` decides whether the user may cancel, and `ReservationEntity.cancel()` changes the status. The change is written when the transaction commits; there is no separate `save` call.

## SD-3: Free intervals of a room for a day (UC1)

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant C as RoomAvailabilityController (api)
    participant S as RoomAvailabilityService (application)
    participant Repo as ReservationJpaRepository (infrastructure)
    participant F as FreeSlotCalculator (domain)

    U->>C: GET /api/rooms/{roomId}/free-slots?date=2026-12-24
    alt date missing
        C-->>U: 400 "Eksik alan: date"
    else date not in the form YYYY-MM-DD
        C-->>U: 400 (Spring's default error body)
    else valid date
        C->>S: freeSlots(roomId, day)
        S->>Repo: findByResourceIdAndStatus(roomId, ACTIVE)
        Repo-->>S: Active reservations of the room
        S->>F: freeSlots(day, activeReservations)
        F-->>S: Free intervals between 08:00 and 23:00, in time order
        S-->>C: Free intervals
        C-->>U: 200 {roomId, date, freeSlots: [{start: "08:00", end: "10:00"}, ...]}
    end
```

Requirements: UR-1, SR-15 (SRR-36, #43). Cancelled reservations are not loaded, so their time shows as free (SR-8); reservations of other days are ignored; adjacent reservations leave no empty interval. This endpoint answers for one room; SD-5 lists every room the user may reserve. The room ids and names are the fixed seed data (SR-20).

## SD-4: Administrator lists all reservations (UC5)

```mermaid
sequenceDiagram
    autonumber
    actor A as Administrator
    participant C as ReservationController (api)
    participant S as ReservationService (application)
    participant Repo as ReservationJpaRepository (infrastructure)

    A->>C: GET /api/reservations?userId=...
    C->>S: listAll(userId)
    S->>S: Is the stored role of userId ADMINISTRATOR? (SR-14)
    alt Not the administrator
        S-->>C: Rejected
        C-->>A: 400 with a Turkish message (NFR-4)
    else Administrator
        S->>Repo: findAllByOrderByStartTimeAscIdAsc()
        Repo-->>S: All reservations, active and cancelled
        S-->>C: Reservations
        C-->>A: 200 [{id, resourceId, ownerId, start, end, status}, ...]
    end
```

Requirements: UR-5, SR-14 (listing part, SRR-46, #56). The list is ordered by start time, then id.

## SD-5: Free intervals of all rooms the user may reserve (UC1)

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant C as RoomAvailabilityController (api)
    participant S as RoomAvailabilityService (application)
    participant Users as UserJpaRepository (infrastructure)
    participant Res as ResourceJpaRepository (infrastructure)
    participant R as ResourceAccessRule (domain)

    U->>C: GET /api/rooms/free-slots?date=2026-12-28&userId=...
    alt date or userId missing
        C-->>U: 400 "Eksik alan: ..."
    else request complete
        C->>S: freeSlotsOfAllRooms(userId, day)
        S->>Users: findById(userId)
        alt user not found
            S-->>C: Rejected
            C-->>U: 400 "Kullanıcı bulunamadı."
        else user found
            S->>Res: findAll(sorted by id)
            Res-->>S: Rooms 1–3 and laboratories 4–5
            loop each resource
                S->>R: mayReserve(role, type)
                R-->>S: false for a student and a laboratory (SR-10)
                opt the user may reserve it
                    S->>S: freeSlots(resourceId, day), as in SD-3
                end
            end
            S-->>C: Resources with their free intervals
            C-->>U: 200 {date, rooms: [{roomId, name, type, freeSlots: [{start, end}, ...]}, ...]}
        end
    end
```

Requirements: UR-1, SR-15, SR-10 (SRR-47). The role is read from the stored user, as in `book`: a student sees only study rooms, academic staff and the administrator also see laboratories. Each resource's free intervals are computed as in SD-3, from active reservations only (SR-8).

## Change history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-07 | SD-1 (create) and SD-2 (cancel own reservation) with failure paths (SRR-20). |
| 1.1 | 2026-12-18 – 2026-12-24 | SD-1 aligned with `book`, SR-21 path, booking lock (#39); 409 for conflicts (#52). |
| 2 | 2026-12-25 | Final version (SRR-39): HTTP answers and endpoints; SD-1 role check with stored user and resource (#45); SD-2 redrawn from the code (write lock, administrator, already cancelled, not found); new SD-3 (free intervals) and SD-4 (administrator list). |
| 2.1 | 2026-12-25 | SD-5: free intervals of all rooms the user may reserve (SRR-47). |
