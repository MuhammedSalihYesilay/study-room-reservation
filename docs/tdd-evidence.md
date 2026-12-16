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
| 10 | Şekip Yaman Arslan | SRR-31 | `ActiveReservationLimitRuleTest` (reservation still running, later reservation, ended, ends exactly at the request time, none) | `tdd/SRR-31-red-1` | Green, refactored; PR pending |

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

### Cycle 10 — One active reservation per user (SR-21)

- **Developer(s):** Şekip Yaman Arslan
- **Requirement / Jira ID:** SRR-31, SR-21 (client feedback 2026-12-15, CF-1215 Q14; change request CR-2 in #34)
- **Test description:** `edu.mcbu.srr.domain.ActiveReservationLimitRuleTest` — the request time is fixed at 17 December 2026 10:00 (Europe/Istanbul) with `Clock.fixed`. The rule gets the end times of the same user's **active** reservations. A reservation that is still running (ends 11:00) or a later one (18 Dec, ends 15:00) throws `IllegalArgumentException`; a reservation that ended at 09:00, one that ends exactly at 10:00, and no reservation are accepted. The administrator case is not tested yet because Q15 is open.
- **Design note:** a separate domain rule, `ActiveReservationLimitRule.requireNoUnfinishedReservation(activeReservationEnds)`, in the same style as `ResourceAccessRule` (SRR-16) and `BookingWindowRule` (SRR-15). A cancelled reservation does not count because the caller passes only active reservations (the repository query by status). Calling the rule from `ReservationService.book` and a service-level test (cancelled reservation not counted, no reservation created) follow after #35 (SRR-7) is merged, because `book` is introduced there.
- **Red:** commit [1cfecc5](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/1cfecc5543cb889c4c2c96fab29a01ead28d8e27), tag `tdd/SRR-31-red-1`, failure output: [CI run 49883138553](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49883138553) and [`docs/tdd/SRR-31-red-1.txt`](tdd/SRR-31-red-1.txt). Compilable skeleton before it: [9f71a48](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/9f71a4822847e414fa3c2c52c27ac9f7018c07a3) ([CI run 49883054833](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49883054833), green).
- **Why the failure shows missing behavior:** the build compiled; the three accepted cases passed and the two rejection cases failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.`, because the rule was empty.
- **Green:** commit [d5fe32e](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/d5fe32e6799c600681ce6be9d8ddc1e2e6ba3c16), passing output [CI run 49883521521](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49883521521) — the rule reads the request time from the clock and rejects the request if any active reservation ends after it.
- **Refactor:** commit [73e470a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/73e470aefd00c0519f7cea6321d05afaf8dca85c), [CI run 49883883518](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/49883883518) green — the request time is named `requestTime`, the boundary is a private method `hasNotEnded` (a reservation that ends exactly at the request time has ended), and the message names SR-21. Tests unchanged.
- **Numbering:** cycles 6–9 are SRR-16 (#27), SRR-18 (#29), SRR-15 (#33) and SRR-7 (#35), which are still in the merge queue; this cycle takes number 10.

