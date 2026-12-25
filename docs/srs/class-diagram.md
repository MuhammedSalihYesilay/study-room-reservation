# Class Diagram

Jira item: SRR-12 (version 1), SRR-20 (version 2), SRR-39 (version 3, final). Owner: Şekip Yaman Arslan.
Sources: requirements table v1 (`docs/requirements/requirements.md`) and the code on `main` (`src/main/java/edu/mcbu/srr`).

The document has two views:

1. **Domain model**: the concepts of the problem (resource, user, reservation) and how they are related. It is the analysis model of version 1 and 2, kept up to date.
2. **Design model**: the classes that implement the model in the four packages `api`, `application`, `domain` and `infrastructure`, as they are on `main`.

## 1. Domain model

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
    note for Resource "SR-20: fixed list (seed data: rooms 1-3 study rooms, 4-5 laboratories)"
```

### Multiplicities

| Association | Multiplicity | Meaning |
|---|---|---|
| Reservation → Resource | each reservation has exactly **1** resource; a resource has **0..\*** reservations | A reservation is always for one study room or laboratory. |
| Reservation → User (owner) | each reservation has exactly **1** owner; a user has **0..\*** reservations | Users cancel only their own reservations (unless administrator). At most one of them is active and not yet ended (SR-21). |
| Resource → ResourceType | exactly **1** | Study room or laboratory. |
| User → Role | exactly **1** | Student, academic staff or administrator. |
| Reservation → ReservationStatus | exactly **1** | Cancelled reservations do not block the slot. |

## 2. Design model (code on `main`)

The rules are separate classes in `domain`, so each one is tested on its own (TDD) and `Reservation` only holds the rules that need nothing but its start and end. `ReservationService` loads what a rule needs (the stored role and resource type, the room's and the owner's active reservations, the request time from the `Clock` bean) and calls the rules. The database rows are in `infrastructure`; a reservation row refers to its resource and owner by id.

```mermaid
classDiagram
    direction TB

    namespace api {
        class ReservationController {
            +create(CreateReservationRequest) CreatedReservation
            +cancel(id, userId) CancelledReservation
            +listAll(userId) List~ReservationDetails~
        }
        class RoomAvailabilityController {
            +freeSlots(roomId, date) RoomFreeSlots
            +freeSlotsOfAllRooms(userId, date) AllRoomsFreeSlots
        }
        class ApiExceptionHandler {
            +handleRuleViolation(IllegalArgumentException) ApiError
            +handleConflict(ReservationConflictException) ApiError
        }
    }

    namespace application {
        class ReservationService {
            -ReentrantLock bookingLock
            +book(resourceId, ownerId, start, end) Long
            +cancel(reservationId, userId) ReservationStatus
            +listAll(userId) List~ReservationEntity~
        }
        class RoomAvailabilityService {
            +freeSlots(roomId, day) List~TimeSlot~
            +freeSlotsOfAllRooms(userId, day) List~ResourceFreeSlots~
        }
    }

    namespace domain {
        class Reservation {
            -LocalDateTime start
            -LocalDateTime end
            +Reservation(start, end)
        }
        class BookingWindowRule {
            +requireWithinBookingWindow(start)
        }
        class ResourceAccessRule {
            +requireAllowed(role, type)$
            +mayReserve(role, type)$ boolean
        }
        class OverlapRule {
            +requireNoOverlap(candidate, activeRoomSlots)
        }
        class ActiveReservationLimitRule {
            +requireNoUnfinishedReservation(activeReservationEnds)
        }
        class CancellationRule {
            +requireAllowed(requesterId, ownerId, start, now)
        }
        class FreeSlotCalculator {
            +freeSlots(day, activeReservations) List~TimeSlot~
        }
        class ReservationConflictException
    }

    namespace infrastructure {
        class ReservationEntity {
            -Long id
            -Long resourceId
            -Long ownerId
            -LocalDateTime startTime
            -LocalDateTime endTime
            -ReservationStatus status
            +cancel()
        }
        class ResourceEntity {
            -Long id
            -String name
            -ResourceType type
        }
        class UserEntity {
            -Long id
            -String name
            -Role role
        }
        class ReservationJpaRepository {
            +findForUpdateById(id)
            +findByResourceIdAndStatus(resourceId, status)
            +findByOwnerIdAndStatus(ownerId, status)
            +findAllByOrderByStartTimeAscIdAsc()
        }
        class SeedData {
            +run(args)
        }
    }

    ReservationController --> ReservationService
    RoomAvailabilityController --> RoomAvailabilityService
    ReservationService --> BookingWindowRule
    ReservationService --> ResourceAccessRule
    ReservationService --> Reservation : creates
    ReservationService --> OverlapRule
    ReservationService --> ActiveReservationLimitRule
    ReservationService --> CancellationRule
    ReservationService --> ReservationJpaRepository
    RoomAvailabilityService --> FreeSlotCalculator
    RoomAvailabilityService --> ResourceAccessRule
    RoomAvailabilityService --> ReservationJpaRepository
    OverlapRule ..> ReservationConflictException : throws
    ReservationJpaRepository --> ReservationEntity
    SeedData --> ResourceEntity
    SeedData --> UserEntity
```

`ResourceJpaRepository`, `UserJpaRepository`, `ClockConfig` (Europe/Istanbul `Clock` bean) and the request / response records are left out of the picture to keep it readable. `ReservationConflictException` extends `IllegalArgumentException`; every other broken rule throws a plain `IllegalArgumentException` with a Turkish message (NFR-4).

## 3. Reservation rules and where they are checked

Rule values come only from the client (requirements table v1 and the change requests in `docs/change-log.md`).

| Rule | Requirement | Jira item | Checked in | Status |
|---|---|---|---|---|
| Start must be before end | SR-1 | SRR-9 | `Reservation` constructor | Implemented (PR #11) |
| Within opening hours 08:00–23:00 | SR-2 | SRR-6 | `Reservation` constructor | Implemented (PR #18) |
| At most 4 hours; exactly 4 hours allowed | SR-3 | SRR-8 | `Reservation` constructor | Implemented (PR #17) |
| At least 1 hour; exactly 1 hour allowed | SR-4 | SRR-14 | `Reservation` constructor | Implemented (PR #24) |
| Start and end on a full or half hour | SR-18 | SRR-18 | `Reservation` constructor | Implemented (PR #29) |
| Every day of the week, including weekends and public holidays | SR-17 | SRR-17 | No separate check: no rule rejects a day; a test shows that a weekend reservation is accepted | Implemented (PR #19) |
| Not in the past; at most 7 days after the request (exactly 7 days allowed) | SR-5 | SRR-15 | `BookingWindowRule.requireWithinBookingWindow(start)`, called by `ReservationService.book`; the request time comes from the `Clock` bean in `ClockConfig` (Europe/Istanbul) | Implemented (PR #33; used in `book` since PR #38) |
| Students reserve study rooms only; academic staff and the administrator reserve study rooms and laboratories (SR-10 v2, CR-1) | SR-10 | SRR-16, SRR-33 | `ResourceAccessRule.requireAllowed(role, type)`, called first in `book`; the role comes from the stored user and the type from the stored resource, never from the request; an unknown user or resource is rejected | Implemented (rule PR #27, used in `book` since PR #45) |
| Administrator creates reservations under the same rules, including laboratories | SR-19 | SRR-19, SRR-33 | Same path as every other user in `book`; the administrator role passes `ResourceAccessRule` for laboratories | Verified (PR #37, PR #45) |
| No overlap with an active reservation of the same resource; adjacent intervals allowed; cancelled reservations do not block | SR-6, SR-7, SR-8 | SRR-7, SRR-35 | `OverlapRule.requireNoOverlap` with the active reservations of the requested room, in `book`; a conflict throws `ReservationConflictException` and the API answers **409** | Implemented (PR #35; 409 since PR #52) |
| At most one active reservation per user until it has ended; also for the administrator (Q15) | SR-21 | SRR-31, SRR-40 | `ActiveReservationLimitRule.requireNoUnfinishedReservation`, called in `book` after the overlap check with the end times of the user's active reservations | Implemented (PR #36; Q15 resolved in PR #51, no code change) |
| At most one active reservation for simultaneous overlapping requests | SR-9 | SRR-21 | `ReservationService.book` runs the checks and the insert in one transaction inside one application lock and commits before releasing it (decision 0002) | Implemented (PR #40) |
| User cancels own reservation at least 30 minutes before the start (exactly 30 minutes allowed); not another user's | SR-12, SR-13 | SRR-34 | `CancellationRule.requireAllowed(requesterId, ownerId, start, now)`, called by `ReservationService.cancel`; the row is read with a write lock (`findForUpdateById`) | Implemented (PR #48) |
| Administrator cancels any reservation at any time | SR-14 | SRR-32 | `ReservationService.cancel` skips `CancellationRule` when the stored role is `ADMINISTRATOR` | Implemented (PR #54) |
| Administrator lists all reservations | SR-14 | SRR-46 | `ReservationService.listAll(userId)`: only the stored administrator; all reservations, active and cancelled, ordered by start | Implemented (PR #56) |
| A reservation that is already cancelled cannot be cancelled again | — (API design) | SRR-34 | `ReservationEntity.cancel()` rejects a row that is not `ACTIVE` | Implemented (PR #48) |
| Free intervals of a room for a day, 08:00–23:00, active reservations only | SR-15 | SRR-36 | `FreeSlotCalculator.freeSlots(day, activeReservations)`, called by `RoomAvailabilityService` with the room's active reservations | Implemented (PR #43) |
| Free intervals of every resource the user may reserve, in id order; a student does not see laboratories | SR-15, UR-1, SR-10 | SRR-47 | `RoomAvailabilityService.freeSlotsOfAllRooms(userId, day)` keeps the resources for which `ResourceAccessRule.mayReserve(role, type)` is true (stored role); `requireAllowed` uses the same method | Implemented (SRR-47) |
| Rejected requests get a Turkish message naming the rule | NFR-4, UR-6 | SRR-35 | Message of each rule's exception; `ApiExceptionHandler` returns it as `{status, error, message}` | Implemented (PR #52) |

The same rules apply to students and academic staff (SR-11). The reservation lifecycle (active, cancelled) is shown in `docs/srs/state-diagram.md`.

## Change history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-02 | Core domain model (SRR-12). |
| 2 | 2026-12-07, 2026-12-11 | Rule table with requirement IDs and the rules added on 3 December (SR-4, SR-5, SR-10, SR-17–SR-20); SR-10 v2 / SR-19 v2 (CR-1) (SRR-20). |
| 3 | 2026-12-25 | Final version (SRR-39): `Reservation` keeps only its data (cancel and overlap are separate rule classes in the code); new design model of the four packages; rule table updated to the merged PRs, including cancellation (SR-12–SR-14), the role check in `book` (SR-10), 409 for conflicts, SR-21 for the administrator (Q15) and free intervals (SR-15). |
| 3.1 | 2026-12-25 | Free intervals of all rooms (SRR-47): `freeSlotsOfAllRooms` in the controller and service, `ResourceAccessRule.mayReserve`, new rule table row. |
