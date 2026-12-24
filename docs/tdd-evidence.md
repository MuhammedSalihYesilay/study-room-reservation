# TDD Evidence

At least max(5, team size) = **5** representative Red–Green–Refactor cycles; **every student contributes at least one** identifiable cycle.

## Rules

- Red commits are tagged `tdd/SRR-<id>-red-<n>`; no rebase/amend/force push on branches with open PRs.
- The Red failure must show missing behavior (an assertion failure), not an environment or compilation problem.
- Red failure output is kept: a CI run link for the Red commit or saved output in `docs/tdd/`.
- Red revisions may stay on feature branches; `main` must always pass.

## Cycle template

```markdown
### Cycle <n> — <short title>

- **Developer(s):**
- **Requirement / Jira ID:**
- **Test description:**
- **Red:** commit <link>, tag `tdd/SRR-<id>-red-<n>`, failure output <CI run link or docs/tdd/ file>
- **Why the failure shows missing behavior:**
- **Green:** commit <link>, passing output <CI run link>
- **Refactor:** commit <link>, or why no useful refactoring was needed
```

## Cycles

| # | Developer | Jira ID | Test | Red tag | Status |
|---|---|---|---|---|---|
| 1 | Şekip Yaman Arslan | SRR-9 | `ReservationStartBeforeEndTest` (start = end, start > end) | `tdd/SRR-9-red-1` | Green, refactored; PR [#11](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/11) |
| 2 | Batuhan Tunç | SRR-8 | `ReservationMaxDurationTest` (exactly 4 hours, longer than 4 hours) | `tdd/SRR-8-red-1` | Green, refactored |
| 3 | Umut Şahin | SRR-6 | `ReservationOpeningHoursTest` | `tdd/SRR-6-red-1` | Green locally; PR [#18](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/18) |
| 4 | İbrahim Özel | SRR-10 | `ReservationPersistenceTest` (save and read back from the H2 test database) | `tdd/SRR-10-red-1` | Green, no refactor needed |
| 5 | Batuhan Tunç | SRR-14 | `ReservationMinDurationTest` (exactly 1 hour, shorter than 1 hour) | `tdd/SRR-14-red-1` | Green, refactored |
| 6 | İbrahim Özel | SRR-16 | `ResourceAccessRuleTest` (student and laboratory rejected; student and study room, academic staff and administrator and laboratory allowed) | `tdd/SRR-16-red-1` | Green, no refactor needed |
| 7 | Şekip Yaman Arslan | SRR-18 | `ReservationHalfHourSlotTest` (start or end off the 30-minute grid, full/half hour accepted) | `tdd/SRR-18-red-1` | Green, refactored; PR [#29](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/29) |
| 8 | Muhammed Salih Yeşilay | SRR-15 | `BookingWindowRuleTest` (start in the past, more than 7 days ahead, one day and exactly 7 days ahead accepted) | `tdd/SRR-15-red-1` | Green, refactored; PR [#33](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/33) |
| 9 | Umut Şahin (driver), İbrahim Özel (pair review) | SRR-7 | `ReservationOverlapTest` | `tdd/SRR-7-red-1` | Red verified in CI, Green verified locally, pair review completed |
| 10 | Şekip Yaman Arslan | SRR-31 | `ActiveReservationLimitRuleTest` (reservation still running, later reservation, ended, ends exactly at the request time, none); `ReservationActiveLimitTest` (through `ReservationService.book`: running or later reservation rejected and nothing stored; ended, cancelled, or another user's reservation accepted) | `tdd/SRR-31-red-1`, `tdd/SRR-31-red-2` | Green, refactored; PR [#36](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/36) |
| 11 | Muhammed Salih Yeşilay | SRR-11 | `ReservationApiTest` (201 with id, missing field, longer than 4 hours, overlap, start outside the booking window) | `tdd/SRR-11-red-1`, `tdd/SRR-11-red-2` | Green locally, no refactor needed |
| 12 | Batuhan Tunç (Red), İbrahim Özel (Green), pair | SRR-21 | `ReservationConcurrencyTest` (20 rounds of two simultaneous requests for the same room and slot: one stored, one accepted, one rejected) | `tdd/SRR-21-red-1` | Green in CI, no refactor needed |
| 13 | Şekip Yaman Arslan | SRR-36 | `FreeSlotCalculatorTest` (no reservation, one reservation, reservations at opening and closing, adjacent, unsorted, another day, fully booked); `RoomFreeSlotsApiTest` (free slots of a room with an active, a cancelled and another room's reservation; missing date) | `tdd/SRR-36-red-1`, `tdd/SRR-36-red-2` | Green, refactored; PR pending |
| 14 | İbrahim Özel | SRR-33 | `ReservationRoleRuleTest` (through `ReservationService.book`: student and laboratory rejected and nothing stored; student and study room, academic staff and laboratory, administrator and laboratory accepted; unknown resource or user rejected); `SeedDataTest` (study rooms, laboratories and a user for every role exist at startup) | `tdd/SRR-33-red-1` | Green in CI, no refactor needed |
| 15 | Umut Şahin | SRR-34 | `ReservationCancellationTest`, `CancellationRuleTest` (owner, cutoff, status and slot reuse) | `tdd/SRR-34-red-1` | [Green in CI (69/69)](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50803151083) |
| 16 | Batuhan Tunç | SRR-35 | `ReservationApiTest` (overlap and the loser of two simultaneous requests: 409; second active reservation of a user: 400); `ReservationErrorMessagesTest` (Turkish message for every rejected reservation request) | `tdd/SRR-35-red-1`, `tdd/SRR-35-red-2` | Green in CI (101/101), refactor inside Green |
| 17 | Batuhan Tunç | SRR-32 | `ReservationCancellationTest` (administrator cancels another user's reservation at its start time and after it started; not twice; academic staff cannot) | `tdd/SRR-32-red-1` | Green in CI (105/105), no refactor needed |
| 18 | Batuhan Tunç | SRR-46 | `ReservationListApiTest` (administrator sees active and cancelled reservations of all users in start order; academic staff, a student and an unknown user are rejected) | `tdd/SRR-46-red-1` | Green in CI (109/109), no refactor needed |

### Cycle 1 — Reject a reservation whose start is not before its end

- **Developer(s):** Şekip Yaman Arslan
- **Requirement / Jira ID:** SRR-9 (client interview 2026-11-25, §3.1 "The start time of a reservation must be before its end time"; requirement ID to be assigned in requirements table v1, SRR-3)
- **Test description:** `edu.mcbu.srr.domain.ReservationStartBeforeEndTest` — creating a `Reservation` with 10:00–10:00 or 11:00–10:00 throws `IllegalArgumentException`, so no reservation is created.
- **Preparation:** commit [4cdcd88](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/4cdcd8863953f3ac96b058fe9fbb12c7b1c86c00) added an empty `Reservation` skeleton (constructor and getters, no rule) so that the Red test compiles.
- **Red:** commit [bfdea34](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/bfdea3466984cac27dd9560a8ea28017ac29dba0), tag `tdd/SRR-9-red-1`, failure output: [CI run 46899986864](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/46899986864) and `docs/tdd/SRR-9-red-1.txt`
- **Why the failure shows missing behavior:** the build compiled and both tests failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` The skeleton accepted any interval because the rule did not exist yet.
- **Green:** commit [982743a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/982743a7079f4356126aff5c8244fc01ff33bcff), passing output [CI run](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/46900604234)
- **Refactor:** commit [e2c00d8](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/e2c00d8b03679ce4bb4bdb7f5ff9acb9d4a30a0e), passing output [CI run](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/46904994880) — the check moved into its own private method `requireStartBeforeEnd` and the error message names the rejected values. This gives SRR-6 and SRR-8 a clear place for their own check methods. Tests unchanged.

### Cycle 2 — Reject a reservation longer than 4 hours

- **Developer(s):** Batuhan Tunç
- **Requirement / Jira ID:** SRR-8, SR-3 (client interview 2026-11-25, §3.2; confirmed in the client feedback of 2026-12-03)
- **Test description:** `edu.mcbu.srr.domain.ReservationMaxDurationTest` — 10:00–14:00 (exactly 4 hours) creates a `Reservation`; 10:00–14:30 throws `IllegalArgumentException`, so no reservation is created.
- **Red:** commit [c7dac92](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/c7dac922e7e5121e8193a953d0e0ee361002ace2), tag `tdd/SRR-8-red-1`, failure output: [CI run 47544732349](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/47544732349) and `docs/tdd/SRR-8-red-1.txt` (commit [275c81a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/275c81ae2d470d200660c3bf44443364ab2ae17c))
- **Why the failure shows missing behavior:** the build compiled; the 4-hour test passed and the 4.5-hour test failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` The class accepted any length because the rule did not exist yet.
- **Green:** commit [c62a826](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/c62a82678c57052aecfb9f00257aff32f18f3cf4) — new private check `requireMaxDuration`, called from the constructor after `requireStartBeforeEnd`. All tests pass.
- **Refactor:** commit [d9e88f8](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/d9e88f8f22cc0d50af991a8cce63e2afa4cd7908) — the limit is named `MAX_DURATION` and the error message uses it. Tests unchanged.
- **Acceptance criterion on roles:** the rule does not depend on the user's role (the `Reservation` class has no role yet), so it applies to students and academic staff in the same way. A role-specific test is added when roles enter the domain (SRR-16, Sprint 2).

### Cycle 3 — Enforce daily opening hours

- **Developer:** Umut Şahin
- **Requirement / Jira ID:** SR-2 / SRR-6
- **Test description:** Reject early starts, late ends, and intervals spanning the overnight closure. Accept opening and closing boundaries.
- **Red:** [0ac5782](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/0ac578289a4bf627c4b4302e62b2af913e49b535), [`tdd/SRR-6-red-1`](https://github.com/MuhammedSalihYesilay/study-room-reservation/tree/tdd/SRR-6-red-1), [failure output](tdd/SRR-6-red-1.txt). Three rejection tests failed because no exception was thrown.
- **Green:** [6a61be4](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/6a61be47e76087905a778bb06b5f3b4c794f5e74). Local `mvnw.cmd -B verify` passed with eight tests and zero failures.
- **Refactor:** The Green implementation already follows the constructor's existing private-check pattern.

### Cycle 4 — Store a reservation and read it back from the database

- **Developer(s):** İbrahim Özel
- **Requirement / Jira ID:** SRR-10 (backlog: "Given a valid reservation, when it is saved, then it can be read back from the database with the same resource, user, start, end and status"; integration test runs in CI with the H2 test profile)
- **Test description:** `edu.mcbu.srr.infrastructure.ReservationPersistenceTest` (`@DataJpaTest`, `test` profile) — a `Reservation` from 10:00 to 11:00 for resource 1 and user 7 is saved through `ReservationJpaRepository`, the persistence context is cleared, and the row read back has the same resource, user, start, end and status `ACTIVE`.
- **Design note:** `Resource` and `User` do not exist in the domain yet, so the row stores them as ids (`resourceId`, `ownerId`). The domain `Reservation` is unchanged and stays free of framework dependencies; the JPA mapping is in `edu.mcbu.srr.infrastructure.ReservationEntity`. When `Resource` and `User` are added (e.g. SRR-16, SRR-21), the id columns can become real associations.
- **Preparation:** commit [b3cf428](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/b3cf428) added `ReservationStatus`, an empty `ReservationEntity` (columns declared, constructor does not fill them) and `ReservationJpaRepository`, so that the Red test compiles.
- **Red:** commit [10eb966](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/10eb966afde57e232d6b5fa3162d50c7d84f8d91), tag `tdd/SRR-10-red-1`, failure output: [CI run 47823307869](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/47823307869) and `docs/tdd/SRR-10-red-1.txt`
- **Why the failure shows missing behavior:** the build compiled and the row was saved and read back, but all five assertions failed (`expected: <1> but was: <null>` and so on), because the entity did not store the reservation's values yet.
- **Green:** commit [0981041](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/0981041966ed022109dcf6b068842b5809ff913f), passing output [CI run 47823535677](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/47823535677) — the constructor fills the columns from the domain `Reservation` and marks a new reservation `ACTIVE`.
- **Refactor:** none needed; the Green change is five assignments in one constructor. Two corrections were made before the Red commit: the status is stored as text (`EnumType.STRING`) because H2 in PostgreSQL mode rejected the default `TINYINT` column, and the test is named `*Test` (not `*IT`) because the build has no failsafe plugin, so an `*IT` class would not run in CI.

### Cycle 5 — Reject a reservation shorter than 1 hour

- **Developer(s):** Batuhan Tunç
- **Requirement / Jira ID:** SRR-14, SR-4 (client feedback 2026-12-03, §4)
- **Test description:** `edu.mcbu.srr.domain.ReservationMinDurationTest` — 10:00–11:00 (exactly 1 hour) creates a `Reservation`; 10:00–10:30 throws `IllegalArgumentException`, so no reservation is created.
- **Red:** commit [de94e6c](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/de94e6c156a1a7113a4f3fed31dcccfdf6691d4c), tag `tdd/SRR-14-red-1`, failure output: [CI run 48604193515](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/48604193515) and `docs/tdd/SRR-14-red-1.txt` (commit [df8ab6c](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/df8ab6ccdd23e7ae3ef5926f97447ece76ebdbfe))
- **Why the failure shows missing behavior:** the build compiled; the 1-hour test passed and the 30-minute test failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` The class accepted any positive length up to 4 hours because the minimum rule did not exist yet.
- **Green:** commit [500aba2](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/500aba2a28aca717951aafc5d4091b6dd4af0536) — new private check `requireMinDuration`, called from the constructor after `requireMaxDuration`. All tests pass.
- **Refactor:** commit [0801edb](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/0801edb1ddb75d3b1f2ae69603d1511684ae2785) — the limit is named `MIN_DURATION` next to `MAX_DURATION` and the error message uses it. Tests unchanged.

### Cycle 6 — Restrict laboratories to academic staff and the administrator

- **Developer(s):** İbrahim Özel
- **Requirement / Jira ID:** SRR-16, SR-10 v2 (client feedback 2026-12-03, Q4 and Q5; 2026-12-08, Q13: the administrator may also reserve laboratories, see #25)
- **Test description:** `edu.mcbu.srr.domain.ResourceAccessRuleTest` — a student's request for a laboratory throws `IllegalArgumentException`; a student and a study room, academic staff and a laboratory, and the administrator and a laboratory are allowed.
- **Design note:** the roles (`Role`: student, academic staff, administrator) and resource types (`ResourceType`: study room, laboratory) come from the class diagram. The check is a separate domain rule, `ResourceAccessRule.requireAllowed(role, type)`, called before a `Reservation` is created (order in FS-1, SRR-26), so a rejected request never creates a reservation. `Reservation` itself is unchanged and does not know the user or the resource yet; SRR-19 (administrator reservations) uses the same `Role.ADMINISTRATOR`.
- **Preparation:** commit [9307e2e](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/9307e2e18a0b0708868fc331690f68d784729f10) added `Role`, `ResourceType` and an empty `ResourceAccessRule`, so that the Red test compiles.
- **Red:** commit [9b0c6be](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/9b0c6be9f615b40fa76a4f54ad7f9b69583d209e), tag `tdd/SRR-16-red-1`, failure output: [CI run 48608916937](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/48608916937) and `docs/tdd/SRR-16-red-1.txt`
- **Why the failure shows missing behavior:** the build compiled; the three "allowed" tests passed and the student-laboratory test failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.`, because the rule did not exist yet.
- **Green:** commit [601a20f](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/601a20f051c989566be12f6ca0b261a5014344f1), passing output [CI run 48609065035](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/48609065035) — `requireAllowed` rejects a student and a laboratory.
- **Refactor:** none needed; the Green change is a single condition.
- **Numbering:** cycle 4 is SRR-10 (#22) and cycle 5 is SRR-14 (#24); both were merged before this cycle.

### Cycle 7 — Reject a start or end that is not on a full or half hour

- **Developer(s):** Şekip Yaman Arslan
- **Requirement / Jira ID:** SRR-18, SR-18 (client review of the requirements table, 2026-12-03, CR-1203)
- **Test description:** `edu.mcbu.srr.domain.ReservationHalfHourSlotTest` — 11:17–12:17 (both off the grid), 11:15–12:30 (start off the grid), 11:00–12:15 (end off the grid) and 11:00–12:00:30 (end 30 seconds past the half hour) throw `IllegalArgumentException`, so no reservation is created; 11:00–12:30 and 11:30–12:30 are accepted. Every example is 1–4 hours long and inside 08:00–23:00, so only the slot rule can reject it.
- **Red:** commit [9cdc1c6](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/9cdc1c671cd7b3d32391dcf6a3b216003401e2e1), tag `tdd/SRR-18-red-1`, failure output: [CI run 48671039537](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/48671039537) and [`docs/tdd/SRR-18-red-1.txt`](tdd/SRR-18-red-1.txt)
- **Why the failure shows missing behavior:** the build compiled; the two accepted cases passed and the four rejected cases failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.`, because `Reservation` accepted any minute.
- **Green:** commit [b19b6f1](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/b19b6f18468b0855e4cc34189b0ce54836d19a9d), passing output [CI run 48671365358](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/48671365358) — new private check `requireHalfHourSlots`, called from the constructor after `requireMaxDuration` (same structure as SRR-6/8/9); after the update from main it runs after `requireMinDuration` (SRR-14).
- **Refactor:** commit [df05b7b](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/df05b7b986dc3b0d2810f46190a2938fcc6a51b7) — the slot length is named `SLOT_LENGTH` (30 minutes) next to `MAX_DURATION`, and the repeated minute/second/nanosecond checks moved into one helper, `isOnSlotBoundary`. Tests unchanged.
- **Numbering:** cycles 4–6 are SRR-10 (#22), SRR-14 (#24) and SRR-16 (#27); all three were merged before this cycle. This cycle is number 7.

### Cycle 8 — Booking window (SR-5)

- **Developer(s):** Muhammed Salih Yeşilay
- **Requirement / Jira ID:** SRR-15, SR-5 (client feedback 2026-12-03, CF-1203 §4 "Can a reservation start in the past? No"; 7-day boundary CR-1203)
- **Test description:** `edu.mcbu.srr.domain.BookingWindowRuleTest` — the request time is fixed at 15 December 2026 10:00 (Europe/Istanbul) with `Clock.fixed`. A start at 15 Dec 09:00 (in the past) and at 22 Dec 10:30 (more than 7 days ahead) throws `IllegalArgumentException`; a start at 16 Dec 10:00 and at 22 Dec 10:00 (exactly 7 days) is allowed.
- **Design note:** the check is a separate domain rule, `BookingWindowRule.requireWithinBookingWindow(start)`, in the same style as `ResourceAccessRule` (SRR-16). It is called before a `Reservation` is created, so a rejected request never creates a reservation. The time of the request comes from a `java.time.Clock` given to the constructor, so tests do not depend on the real time. `Reservation` is unchanged, to avoid conflicts with the open PRs.
- **Red:** commit [e2c7485](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/e2c74858700b040aaf03cffa8e93a66af7711507), tag `tdd/SRR-15-red-1`, failure output: [CI run 49484428135](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49484428135) and `docs/tdd/SRR-15-red-1.txt`
- **Why the failure shows missing behavior:** the build compiled (the Red commit contains `BookingWindowRule` with an empty `requireWithinBookingWindow`); the two "allowed" tests passed and the two rejection tests failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.`, because the rule did not exist yet.
- **Green:** commit [a696bfe](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/a696bfe25c07a441c2da5f3f91f7e7f2ad80cd48) — `requireWithinBookingWindow` reads the current time from the clock and rejects a start before it or after it plus 7 days. Local `mvnw.cmd -B verify`: 18 tests, 0 failures.
- **Refactor:** commit [22d9e89](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/22d9e8957d203c24cb83222df4cdd8d9c7a50122) — the limit is named `MAX_DAYS_AHEAD` and the two checks moved into private methods `requireNotInPast` and `requireNotTooFarAhead`, the same private-check style as `Reservation`. Tests unchanged; local `mvnw.cmd -B verify`: 18 tests, 0 failures.

### Cycle 9 — Reject overlapping reservations for the same room

- **Developer(s):** Umut Şahin (driver), İbrahim Özel (pair review).
- **Requirement / Jira ID:** SRR-7. Active reservations for the same room cannot overlap. Adjacent slots and slots released by cancellation are available.
- **Test description:** `ReservationOverlapTest` exercises the booking service and H2 persistence. The Red test expects a conflicting request to fail without changing the existing reservation. The three additional Green scenarios protect against rejecting adjacent, cancelled-slot, or different-room bookings. They also pass against the Red skeleton, where only the overlap assertion fails.
- **Preparation:** `dc1ce4c` introduced the service skeleton so the Red test could compile and exercise the booking path.
- **Red:** [2990b1c](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/2990b1c332d0467caf6c4593efe3d436a3aa7437), tag `tdd/SRR-7-red-1`, [CI run](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49647984755), [failure output](tdd/SRR-7-red-1.txt).
- **Why the failure shows missing behavior:** CI ran 15 tests and reported one assertion failure and zero errors. The booking service accepted the overlapping request instead of throwing `IllegalArgumentException`.
- **Green:** `30f2ade` filters by room and active status and checks `OverlapRule` before saving a request. [Passing Maven output](tdd/SRR-7-green.txt).
- **Refactor and follow-up:** The rule stays in a separate domain class. Commit `9bdda32` adds three regression tests after Green for reverse adjacency, a surrounding interval, and an identical interval. All passed on their first run.

### Cycle 10 — One active reservation per user (SR-21)

- **Developer(s):** Şekip Yaman Arslan
- **Requirement / Jira ID:** SRR-31, SR-21 (client feedback 2026-12-15, CF-1215 Q14; change request CR-2 in #34)
- **Test description:** `edu.mcbu.srr.domain.ActiveReservationLimitRuleTest` — the request time is fixed at 17 December 2026 10:00 (Europe/Istanbul) with `Clock.fixed`. The rule gets the end times of the same user's **active** reservations. A reservation that is still running (ends 11:00) or a later one (18 Dec, ends 15:00) throws `IllegalArgumentException`; a reservation that ended at 09:00, one that ends exactly at 10:00, and no reservation are accepted. The administrator case is not tested yet because Q15 is open.
- **Design note:** a separate domain rule, `ActiveReservationLimitRule.requireNoUnfinishedReservation(activeReservationEnds)`, in the same style as `ResourceAccessRule` (SRR-16) and `BookingWindowRule` (SRR-15). A cancelled reservation does not count because the caller passes only active reservations (the repository query by status). `ReservationService.book` calls the rule after the overlap check and before saving (the order of FS-1), with the end times of the requesting user's active reservations (`ReservationJpaRepository.findByOwnerIdAndStatus`). The request time comes from the `Clock` bean in `ClockConfig` (SRR-11, #38); no second `Clock` bean was added.
- **Red:** commit [1cfecc5](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/1cfecc5543cb889c4c2c96fab29a01ead28d8e27), tag `tdd/SRR-31-red-1`, failure output: [CI run 49883138553](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49883138553) and [`docs/tdd/SRR-31-red-1.txt`](tdd/SRR-31-red-1.txt). Compilable skeleton before it: [9f71a48](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/9f71a4822847e414fa3c2c52c27ac9f7018c07a3) ([CI run 49883054833](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49883054833), green).
- **Why the failure shows missing behavior:** the build compiled; the three accepted cases passed and the two rejection cases failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.`, because the rule was empty.
- **Green:** commit [d5fe32e](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/d5fe32e6799c600681ce6be9d8ddc1e2e6ba3c16), passing output [CI run 49883521521](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49883521521) — the rule reads the request time from the clock and rejects the request if any active reservation ends after it.
- **Refactor:** commit [73e470a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/73e470aefd00c0519f7cea6321d05afaf8dca85c), [CI run 49883883518](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49883883518) green — the request time is named `requestTime`, the boundary is a private method `hasNotEnded` (a reservation that ends exactly at the request time has ended), and the message names SR-21. Tests unchanged.
- **Red 2 (service):** after #38 was merged and #36 was updated from `main` (merge commit [3c7d5d8](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/3c7d5d867bd62f19d6075586f46655c792abb583), CI green), commit [64d2f83](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/64d2f83c1b1997d04d5d48bd09a2ced94d62cff9), tag `tdd/SRR-31-red-2`, adds `edu.mcbu.srr.application.ReservationActiveLimitTest` (`@DataJpaTest`, fixed clock 17 December 2026 10:00 Europe/Istanbul). Failure output: [CI run 50322860407](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50322860407) and [`docs/tdd/SRR-31-red-2.txt`](tdd/SRR-31-red-2.txt) — 53 tests, 2 failures, 0 errors. The build compiled; the two rejection cases failed with `Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` because `book` did not call the rule yet, and the three accepted cases passed.
- **Green 2:** commits [2691f05](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/2691f05fed4ad0650ec300c69f2e07433ea3eec5) (repository query `findByOwnerIdAndStatus`; [CI run 50323305670](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50323305670) still 2 failures, as expected) and [0abbbff](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/0abbbffbfb0847bd31077cbb325c70306c3c9f69) (`book` calls `ActiveReservationLimitRule.requireNoUnfinishedReservation`), passing output [CI run 50323358865](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50323358865) — 53 tests, 0 failures, 0 errors. A rejected request stores nothing, because the check runs before `save`. The existing overlap and API tests use a different owner for every new reservation, so they did not change.
- **Refactor 2:** none needed; the change is one constructor line, one repository query and one rule call in the style of the `BookingWindowRule` and `OverlapRule` calls.
- **Numbering:** cycles 6–9 are SRR-16 (#27), SRR-18 (#29), SRR-15 (#33) and SRR-7 (#35), and cycle 11 is SRR-11 (#38); all of them were merged before this PR, and this cycle keeps number 10.

### Cycle 11 — Reservation API endpoint (POST /api/reservations)

- **Developer(s):** Muhammed Salih Yeşilay
- **Requirement / Jira ID:** SRR-11 (reservation API through `ReservationService.book`); the second step connects SR-5 (SRR-15, `BookingWindowRule`) to the booking flow.
- **Test description:** `edu.mcbu.srr.api.ReservationApiTest` (`@SpringBootTest`, MockMvc, `test` profile) — a valid request returns 201 with an id; a missing `resourceId`, a request longer than 4 hours and an overlapping request for the same room return 400 with a JSON message. Red 2 adds: a request that starts yesterday and a request that starts more than 7 days ahead return 400, and no row is stored. Dates are computed from tomorrow in Europe/Istanbul.
- **Red 1:** commit [087a436](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/087a4362425bb26f005067f64f8aa673bc8776fb), tag `tdd/SRR-11-red-1`, failure output [`docs/tdd/SRR-11-red-1.txt`](tdd/SRR-11-red-1.txt) — 4 tests, 4 failures, 0 errors: the endpoint did not exist, so every request returned 404 instead of 201 or 400.
- **Red 2:** commit [d76703c](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/d76703c47adc5a0cdc1258d2c1c9965d0a61402e), tag `tdd/SRR-11-red-2`, failure output [`docs/tdd/SRR-11-red-2.txt`](tdd/SRR-11-red-2.txt) — 43 tests, 1 failure, 0 errors: `Status expected:<400> but was:<201>`.
- **Why the failure shows missing behavior:** both builds compiled and the tests failed on assertions. In Red 1 the endpoint was missing; in Red 2 `book` did not call `BookingWindowRule`, so a reservation starting yesterday was created and stored.
- **Green 1:** commit [ea28331](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/ea28331e8a0703459e82ec51663a1844c85c38ee) — `ReservationController`, `ApiExceptionHandler` (400 with a JSON body) and `ClockConfig` (Europe/Istanbul `Clock` bean).
- **Green 2:** commit [68eb5b2](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/68eb5b26842fa35c66235127a7df7f88951bb8af) — `ReservationService` takes the `Clock` bean and calls `BookingWindowRule.requireWithinBookingWindow(start)` before a `Reservation` is created and saved, so a rejected request stores nothing. The overlap check and saving are unchanged. `ReservationOverlapTest` gets a fixed clock (17 December 2026 08:00, Istanbul) so its fixed dates stay inside the booking window; its test cases are unchanged. Local `./mvnw -B verify`: 43 tests, 0 failures, 0 errors.
- **Refactor:** none needed; the Green 2 change is one constructor parameter and one rule call, in the same style as the `OverlapRule` call.
- **Numbering:** cycle 10 (Şekip Yaman Arslan, #36) is recorded in its own PR, so its row is left out here.

### Cycle 12 — Simultaneous requests for the same slot (SR-9)

- **Developer(s):** Batuhan Tunç (Red, navigator in Green), İbrahim Özel (Green, driver), pair.
- **Requirement / Jira ID:** SRR-21, SR-9, scenario SC-2 (client feedback 2026-12-15, CF-1215: the first request gets the slot).
- **Test description:** `edu.mcbu.srr.application.ReservationConcurrencyTest` (`@SpringBootTest`, `test` profile, no test transaction, so both requests commit to the H2 database). In 20 rounds two threads start together with a `CountDownLatch` and call `ReservationService.book` for the same room and slot (tomorrow 10:00–11:00, Europe/Istanbul) with two different owners. Each round uses its own room and owner ids. Expected: one active reservation stored, one request accepted, one rejected.
- **Red:** commit [b7e7211](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/b7e7211cef9e61e489cf73da1f1b17358a4a4b94), tag `tdd/SRR-21-red-1`, failure output [CI run 50349832827](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50349832827) and [`docs/tdd/SRR-21-red-1.txt`](tdd/SRR-21-red-1.txt) — 60 tests, 1 failure, 0 errors.
- **Why the failure shows missing behavior:** the build compiled and the test used only the existing `book`. It failed on assertions (`expected: <1> but was: <2>` stored and accepted, `0` rejected): `book` read the active reservations and then saved, and the check and the insert were not atomic, so both requests passed the overlap check.
- **Green:** commit [3d286e9](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/3d286e9), passing output [CI run 50351095300](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50351095300) and [`docs/tdd/SRR-21-green.txt`](tdd/SRR-21-green.txt) — 60 tests, 0 failures, 0 errors. `book` takes one `ReentrantLock` and runs the checks and the insert in a `TransactionTemplate` inside the lock. `@Transactional` was removed from `book` on purpose: with it the commit would happen after the lock is released, and the second request could still miss the first row. The test is unchanged.
- **Design note:** an application lock, not a database lock. See [decision 0002](decisions/0002-booking-lock-for-simultaneous-requests.md). There is no `Resource` row to lock with `SELECT ... FOR UPDATE` yet, and H2 (tests) and PostgreSQL (production) handle `SERIALIZABLE` inserts differently. `compose.yaml` runs one app container, so one lock per application instance is enough for the MVP; running several instances would need a database lock. One lock for all bookings also stops two simultaneous requests of the same user from both passing the SR-21 check.
- **Refactor:** none needed. Green is already small and readable: one lock, one `TransactionTemplate`, and the existing checks moved unchanged into the private method `checkAndSave`. The lock is a separate field with a comment that explains why the commit must happen inside it. Splitting it further (for example a separate locking class) would add a class without removing duplication.

### Cycle 13 — Free time slots of a room for a day (SR-15)

- **Developer(s):** Şekip Yaman Arslan
- **Requirement / Jira ID:** SRR-36, SR-15 and UR-1 (free intervals between 08:00 and 23:00 on a selected day, excluding active reservations); SR-8 (a cancelled reservation does not block its slot); SR-2 (opening hours).
- **Test description (Red 1, domain):** `edu.mcbu.srr.domain.FreeSlotCalculatorTest` — 7 tests on 24 December 2026: no reservation gives 08:00–23:00; 10:00–12:00 gives 08:00–10:00 and 12:00–23:00; reservations at 08:00–09:00 and 22:00–23:00 leave 09:00–22:00; adjacent reservations leave no empty interval between them; unsorted reservations give free intervals in time order; a reservation on another day does not count; a fully booked day has no free interval.
- **Red 1:** commit [5069c02](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/5069c02972e27ca81e8f6aaefbf7b44b740c6ed9), tag `tdd/SRR-36-red-1`, failure output [CI run 50771549030](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50771549030) and [`docs/tdd/SRR-36-red-1.txt`](tdd/SRR-36-red-1.txt) — 67 tests, 6 failures, 0 errors. Compilable skeleton before it: [2e904dd](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/2e904ddc34cb252f2522cb00eb44633c9b5f374c) (`freeSlots` returns an empty list; [CI run 50771483047](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50771483047) green, 60 tests).
- **Why the failure shows missing behavior:** the build compiled; six tests failed on `assertEquals` with `but was: <[]>` because the calculator returned no free interval. The fully booked day passed, because its expected result is the empty list.
- **Green 1:** commit [23ab81f](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/23ab81f798ac707824bdf3ce48764171ce893260), [CI run 50771853890](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50771853890) — 67 tests, 0 failures. The reservations of the day are sorted by start; the free interval before each one is added, and the rest of the day after the last one.
- **Refactor 1:** commit [3b1c9c0](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/3b1c9c0dbe10d3b18e90e6eb70683467330e59fc), [CI run 50772049107](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50772049107) green — the opening hours come from `Reservation.OPENING_TIME` / `CLOSING_TIME` (now package-private) instead of a second copy of 08:00 and 23:00, and the day filter is a named private method. Tests unchanged.
- **Test description (Red 2, API):** `edu.mcbu.srr.api.RoomFreeSlotsApiTest` (`@SpringBootTest`, MockMvc, `test` profile, each test rolled back) — room 21 has an active reservation 10:00–12:00 and a cancelled one 14:00–15:00, room 22 has 16:00–17:00; `GET /api/rooms/21/free-slots?date=2026-12-24` returns 200 with `08:00–10:00` and `12:00–23:00` (the cancelled slot and the other room do not block); without `date` the answer is 400.
- **Red 2:** commit [309b958](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/309b958ecf7360ebacac4ca410193d6f7fab36ab), tag `tdd/SRR-36-red-2`, failure output [CI run 50772268853](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50772268853) and [`docs/tdd/SRR-36-red-2.txt`](tdd/SRR-36-red-2.txt) — 69 tests, 2 failures, 0 errors: `Status expected:<200> but was:<404>` and `Status expected:<400> but was:<404>`, because the endpoint did not exist.
- **Green 2:** commits [0849d27](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/0849d277d89460738defae216b4c0d7f08f19f5e) (`RoomAvailabilityService` loads the room's **active** reservations and calls `FreeSlotCalculator`; CI still 2 failures, as expected) and [68854d6](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/68854d6beccacc1b6f1844cd39a76e3cf8d70c4e) (`RoomAvailabilityController`, `GET /api/rooms/{roomId}/free-slots?date=YYYY-MM-DD`, times as `HH:mm`), [CI run 50772622650](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50772622650) — 69 tests, 0 failures.
- **Refactor 2:** none needed; the service is one query and one call, and the controller only maps the result. New classes are used so that `ReservationService` and `ReservationController`, which other Sprint 3 items change, are not touched.
- **Not in this cycle:** listing **all** reservable resources for a day (SR-15 says "each reservable resource") needs the resource list from SRR-33 (seed data and roles); this cycle lists one room by id.
- **Numbering:** cycle 12 is SRR-21 (#40); this cycle takes number 13. If another Sprint 3 cycle is merged first, the number is adjusted when this branch is updated from `main`.

### Cycle 14 — Seeded rooms and users, role rule in the booking flow (SR-10)

- **Developer(s):** İbrahim Özel
- **Requirement / Jira ID:** SRR-33, SR-10 (v2: students reserve study rooms only; academic staff and the administrator also reserve laboratories; client feedback 2026-12-03 and 2026-12-08) and Q12 (a fixed list of rooms and laboratories is enough for the MVP). Cycle 6 (SRR-16) added `ResourceAccessRule`; this cycle connects it to `book`, as agreed at the Sprint 2 Review (20 December).
- **Test description:** `edu.mcbu.srr.application.ReservationRoleRuleTest` (`@DataJpaTest`, `test` profile, fixed clock 17 December 2026 08:00 Europe/Istanbul). The test stores one study room, one laboratory and one user per role with its own ids (3301–3302, 33001–33003) and calls `ReservationService.book`: a student's laboratory request is rejected and nothing is stored; a student's study room request and laboratory requests from academic staff and the administrator are stored; a resource id or a user id that does not exist is rejected and nothing is stored. `edu.mcbu.srr.infrastructure.SeedDataTest` (`@SpringBootTest`) checks that at least one study room, one laboratory and one user for every role exist when the application starts.
- **Skeleton:** commit [083fb9a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/083fb9a) adds the `resource` and `app_user` tables (`ResourceEntity`, `UserEntity`) and their repositories, without behavior, so the Red tests compile.
- **Red:** commit [4253a67](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/4253a672446ebaa13bf5fc75a1ea7d06716ac5bd), tag `tdd/SRR-33-red-1`, failure output [CI run 50784615505](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50784615505) and [`docs/tdd/SRR-33-red-1.txt`](tdd/SRR-33-red-1.txt) — 67 tests, 4 failures, 0 errors.
- **Why the failure shows missing behavior:** the build compiled and the tests used only the existing `book` and the repositories. They failed on assertions: `book` accepted the student's laboratory request and the unknown ids because it did not read the role or the resource type, and `SeedDataTest` found an empty database. The three "accepted" tests passed, as expected.
- **Green:** commit [d0fbc2d](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/d0fbc2d), passing output [CI run 50785025643](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50785025643) — 67 tests, 0 failures, 0 errors. `book` first loads the resource and the owner (unknown id → `IllegalArgumentException`, reported as 400 by `ApiExceptionHandler`) and calls `ResourceAccessRule.requireAllowed(role, type)`, inside the existing booking lock and transaction. `SeedData` (an `ApplicationRunner`) inserts 3 study rooms, 2 laboratories and 8 synthetic users (1 administrator, 2 academic staff, 5 students), only for ids that are missing.
- **Design notes:**
  - The role is read from the stored user, never from the request body: a client cannot claim a role. There is no login yet, so `ownerId` still identifies the user.
  - Ids are assigned, not generated, so the seeded rooms and users have the same ids in every environment (tests, Docker Compose, test deployment). The numbers of rooms and users are a team choice for the demo and the tests, not a client rule; all names are synthetic.
  - Unknown ids are rejected instead of skipping the rule: skipping it would let any request with an unknown room or user bypass SR-10.
  - Existing booking tests (`ReservationOverlapTest`, `ReservationActiveLimitTest`, `ReservationConcurrencyTest`, `ReservationApiTest`) used ids that did not exist. In Green they store their rooms and owners through the test helper `DirectoryFixtures`; their assertions did not change. `ReservationApiTest` uses the seeded study rooms 1–3.
  - Cycle number 14 follows #43 (SRR-36, cycle 13); it is renumbered if the merge order changes.
- **Refactor:** none needed. The new check is one private method in `ReservationService`; the fixture code that four test classes need is already in one helper (`DirectoryFixtures`) instead of being repeated.

### Cycle 15 — Owner cancellation

- **Developer(s):** Umut Şahin
- **Requirement / Jira ID:** SRR-34, UR-4, SR-12, SR-13, SR-8, NFR-4. Cycles 13 and 14 are reserved by #43 and #45.
- **Test description:** With a fixed Europe/Istanbul clock at 09:30, the owner of a 10:00 reservation calls `POST /api/reservations/{id}/cancel?userId=7`. Expect HTTP 200, the cancellation status and a persisted CANCELLED row.
- **Red:** [8a70c7f](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/8a70c7f627cc34aad3696a0b965204a8bd46dafb), tag `tdd/SRR-34-red-1`, [Red CI](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50802808021), [local output](tdd/SRR-34-red-1.txt), 61 tests, one failed assertion and no errors. The request returned 404 instead of 200 because there was no cancellation handler.
- **Green:** [7b4bc01](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/7b4bc019a0bbb02aeb2914e60e300c8d7466f4dc), [Green CI](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50803035381), [local output](tdd/SRR-34-green.txt), 61 passed. The server reads the request time from its Clock. The service locks the row for update and checks ownership and notice before changing its status inside the transaction.
- **Regression tests added after Green:** [69 passed](tdd/SRR-34-regression.txt). Covered 45 and 20 minutes, one second past the cutoff, cancellation at start, another user, unknown id, repeat cancellation and rebooking after cancellation. Seed-compatible IDs are room 1 and students 7 and 8.
- **Refactor:** Kept the policy separate from persistence. No further refactoring was needed. The caller supplies the user id as in the prototype booking API. Administrator cancellation is tracked in SRR-32.

### Cycle 16 — 409 for a reservation conflict and Turkish error messages

- **Developer(s):** Batuhan Tunç
- **Requirement / Jira ID:** SRR-35, SR-6, SR-9, NFR-4, UR-6. Status codes: Sprint 2 Review, decision 5 (20 December): 409 for a reservation conflict and for the losing simultaneous request, 400 for other rule violations, messages in Turkish.
- **Test description:** all tests send `POST /api/reservations` through MockMvc. Red 1 (`ReservationApiTest`): an overlapping request gets 409 with `status` 409 and `error` "Conflict"; in five rounds of two simultaneous requests for the same room and slot the statuses are 201 and 409. Red 2 (`ReservationErrorMessagesTest`): the exact Turkish message for each broken rule (SR-1–SR-6, SR-10, SR-18, SR-21), an unknown resource or user, a missing field and a malformed body.
- **Red 1:** commit [6e7784e](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/6e7784e583709e4c9b0131a58d6f3a09d47b0086), tag `tdd/SRR-35-red-1`, failure output [CI run 51595405812](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51595405812) and [`docs/tdd/SRR-35-red-1.txt`](tdd/SRR-35-red-1.txt) — 87 tests, 2 failures, 0 errors.
- **Why the failure shows missing behavior:** both requests were rejected, but as 400 like every other broken rule. The new test for SR-21 (stays 400) passed in Red; it guards that 409 is not given to other rules.
- **Green 1:** commit [c0ef01a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/c0ef01a), passing output [CI run 51595770406](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51595770406) (run on the next commit, which only adds the Red output) — 87 tests, 0 failures. `OverlapRule` throws `ReservationConflictException`, and `ApiExceptionHandler` maps it to 409.
- **Red 2:** commit [f1b0b19](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/f1b0b19fa4f1d7eb6396ac515efe227306c7ca2e), tag `tdd/SRR-35-red-2`, failure output [CI run 51596466669](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51596466669) and [`docs/tdd/SRR-35-red-2.txt`](tdd/SRR-35-red-2.txt) — 101 tests, 16 failures, 0 errors. The status codes were already right; only the messages were in English.
- **Green 2:** commit [870bfae](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/870bfae44a0daf62bd7830af2bd6ed3d85dd8616), passing output [CI run 51596727785](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51596727785) — 101 tests, 0 failures. The rules throw Turkish messages; the limits in the messages come from the existing constants, so a message cannot differ from the rule.
- **Design notes:**
  - `ReservationConflictException` extends `IllegalArgumentException`, so code and tests that expect the general exception still work, and Spring picks the more specific handler.
  - The losing simultaneous request needs no extra code: inside the booking lock (decision 0002) it sees the stored reservation and fails the overlap check.
  - Four older assertions on English texts (`ReservationApiTest`, `ReservationOpeningHoursTest`) were changed to the Turkish texts in Red 2; the rules they check did not change.
- **Refactor:** `ApiError.badRequest` became `ApiError.of(status, message)` in Green 1, so the 400 and 409 answers are built in one place. Nothing else was needed.

### Cycle 17 — The administrator cancels any reservation at any time

- **Developer(s):** Batuhan Tunç
- **Requirement / Jira ID:** SRR-32, SR-14 (cancellation part), UR-5, DT-1 (client interview 2026-11-25; client feedback 2026-12-03).
- **Test description:** `ReservationCancellationTest` (fixed Europe/Istanbul clock at 09:30), through `POST /api/reservations/{id}/cancel?userId=1` with the seeded administrator. The administrator cancels a student's reservation at its start time (09:30) and another one that started at 09:00; a reservation that is already cancelled is rejected with its own message. Academic staff still cannot cancel another user's reservation.
- **Red:** commit [051ff30](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/051ff30f87c425ad18591e1832fb50db78d01463), tag `tdd/SRR-32-red-1`, failure output [CI run 51599633220](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51599633220) and [`docs/tdd/SRR-32-red-1.txt`](tdd/SRR-32-red-1.txt) — 105 tests, 3 failures, 0 errors.
- **Why the failure shows missing behavior:** the administrator was treated like any other user who is not the owner. The test for academic staff passed in Red; it guards that only the administrator gets the authority.
- **Green:** commit [d8b5d5b](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/d8b5d5bfd9c8757453e2ea27ca2fcd7572dc43f8), passing output [CI run 51599832646](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51599832646) — 105 tests, 0 failures. `ReservationService.cancel` skips `CancellationRule` (owner and 30 minutes) when the stored role of the requester is `ADMINISTRATOR`. The row lock and the "already cancelled" check stay the same for everyone.
- **Design note:** the role is read from the stored user, never from the request (as in cycle 14). There is no login yet, so `userId` still identifies the requester.
- **Refactor:** none needed; the role check is one private method.

### Cycle 18 — The administrator lists all reservations

- **Developer(s):** Batuhan Tunç
- **Requirement / Jira ID:** SRR-46, SR-14 (listing part; cycle 17 covers the cancellation part), UR-5 (client interview 2026-11-25: only the administrator role can view all reservations).
- **Test description:** `ReservationListApiTest` calls `GET /api/reservations?userId=<id>` with its own database and the seeded users. The administrator gets the reservations of all users, active and cancelled, ordered by start time, each with id, resource, owner, start, end and status. Academic staff, a student and an unknown user get 400 with a Turkish message (NFR-4).
- **Red:** commit [c70e0c9](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/c70e0c9d09eec93ee0f1a8044c1bec4847e450d5), tag `tdd/SRR-46-red-1`, failure output [CI run 51600882331](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51600882331) and [`docs/tdd/SRR-46-red-1.txt`](tdd/SRR-46-red-1.txt) — 109 tests, 4 failures, 0 errors.
- **Why the failure shows missing behavior:** the answer was 405, because only `POST` used this path.
- **Green:** commit [05e77ed](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/05e77ed582ff21b82b449da4a5066836e380deab), passing output [CI run 51601070834](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51601070834) — 109 tests, 0 failures. `ReservationService.listAll` uses the same role check as `cancel` (cycle 17), then reads all rows in start order.
- **Design note:** cancelled reservations are included, because the requirement says "all reservations"; the `status` field tells them apart.
- **Refactor:** none needed; the role check from cycle 17 is reused.
