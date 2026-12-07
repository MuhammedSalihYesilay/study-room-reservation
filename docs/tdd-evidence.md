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

| 2 | Umut Şahin | SRR-6 | `ReservationOpeningHoursTest` | `tdd/SRR-6-red-1` | Green locally; PR [#18](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/18) |

### Cycle 1 — Reject a reservation whose start is not before its end

- **Developer(s):** Şekip Yaman Arslan
- **Requirement / Jira ID:** SRR-9 (client interview 2026-11-25, §3.1 "The start time of a reservation must be before its end time"; requirement ID to be assigned in requirements table v1, SRR-3)
- **Test description:** `edu.mcbu.srr.domain.ReservationStartBeforeEndTest` — creating a `Reservation` with 10:00–10:00 or 11:00–10:00 throws `IllegalArgumentException`, so no reservation is created.
- **Preparation:** commit [4cdcd88](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/4cdcd8863953f3ac96b058fe9fbb12c7b1c86c00) added an empty `Reservation` skeleton (constructor and getters, no rule) so that the Red test compiles.
- **Red:** commit [bfdea34](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/bfdea3466984cac27dd9560a8ea28017ac29dba0), tag `tdd/SRR-9-red-1`, failure output: [CI run 46899986864](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/46899986864) and `docs/tdd/SRR-9-red-1.txt`
- **Why the failure shows missing behavior:** the build compiled and both tests failed with `AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` The skeleton accepted any interval because the rule did not exist yet.
- **Green:** commit [982743a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/982743a7079f4356126aff5c8244fc01ff33bcff), passing output [CI run](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/46900604234)
- **Refactor:** commit [e2c00d8](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/e2c00d8b03679ce4bb4bdb7f5ff9acb9d4a30a0e), passing output [CI run](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/46904994880) — the check moved into its own private method `requireStartBeforeEnd` and the error message names the rejected values. This gives SRR-6 and SRR-8 a clear place for their own check methods. Tests unchanged.

### Cycle 2 — Enforce daily opening hours

- **Developer:** Umut Şahin
- **Requirement / Jira ID:** SR-2 / SRR-6
- **Test description:** Reject early starts, late ends, and intervals spanning the overnight closure. Accept opening and closing boundaries.
- **Red:** [0ac5782](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/0ac578289a4bf627c4b4302e62b2af913e49b535), [`tdd/SRR-6-red-1`](https://github.com/MuhammedSalihYesilay/study-room-reservation/tree/tdd/SRR-6-red-1), [failure output](tdd/SRR-6-red-1.txt). Three rejection tests failed because no exception was thrown.
- **Green:** [6a61be4](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/6a61be47e76087905a778bb06b5f3b4c794f5e74). Local `mvnw.cmd -B verify` passed with eight tests and zero failures.
- **Refactor:** The Green implementation already follows the constructor's existing private-check pattern.
