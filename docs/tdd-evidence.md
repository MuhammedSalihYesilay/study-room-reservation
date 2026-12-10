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
| 7 | Şekip Yaman Arslan | SRR-18 | `ReservationHalfHourSlotTest` (start or end off the 30-minute grid, full/half hour accepted) | `tdd/SRR-18-red-1` | Green, refactored; PR pending |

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

### Cycle 7 — Reject a start or end that is not on a full or half hour

- **Developer(s):** Şekip Yaman Arslan
- **Requirement / Jira ID:** SRR-18, SR-18 (client review of the requirements table, 2026-12-03, CR-1203)
- **Test description:** `edu.mcbu.srr.domain.ReservationHalfHourSlotTest` — 11:17–12:17 (both off the grid), 11:15–12:30 (start off the grid), 11:00–12:15 (end off the grid) and 11:00–12:00:30 (end 30 seconds past the half hour) throw `IllegalArgumentException`, so no reservation is created; 11:00–12:30 and 11:30–12:30 are accepted. Every example is 1–4 hours long and inside 08:00–23:00, so only the slot rule can reject it.
- **Red:** commit [9cdc1c6](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/9cdc1c671cd7b3d32391dcf6a3b216003401e2e1), tag `tdd/SRR-18-red-1`, failure output: [CI run 48671039537](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/48671039537) and [`docs/tdd/SRR-18-red-1.txt`](tdd/SRR-18-red-1.txt)
- **Why the failure shows missing behavior:** the build compiled; the two accepted cases passed and the four rejected cases failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.`, because `Reservation` accepted any minute.
- **Green:** commit [b19b6f1](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/b19b6f18468b0855e4cc34189b0ce54836d19a9d), passing output [CI run 48671365358](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/48671365358) — new private check `requireHalfHourSlots`, called from the constructor after `requireMaxDuration` (same structure as SRR-6/8/9).
- **Refactor:** commit [df05b7b](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/df05b7b986dc3b0d2810f46190a2938fcc6a51b7) — the slot length is named `SLOT_LENGTH` (30 minutes) next to `MAX_DURATION`, and the repeated minute/second/nanosecond checks moved into one helper, `isOnSlotBoundary`. Tests unchanged.
- **Numbering:** cycles 4–6 are SRR-10 (#22), SRR-14 (#24) and SRR-16 (#27), which are still in the merge queue; this cycle takes number 7.

