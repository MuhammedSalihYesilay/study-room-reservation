# Traceability Matrix

Owner: İbrahim Özel. Jira item: SRR-13.
Links each requirement to its Jira item, tests and the commits / PRs that implemented it. Updated as part of the Definition of Done.

Version 1 (2 December 2026) covers the requirements planned for Sprint 1 (23 November – 6 December 2026).

## How to read and update this table

- **Requirement ID:** comes from requirements table v1 (`docs/requirements/requirements.md`, SRR-3). Until SRR-3 assigns IDs, the cell says `TBD (SRR-3)` and names the section of the client interview record (`docs/meetings/2026-11-25-client-interview.md`) that the requirement comes from.
- **Test(s), Red, Green, PR:** filled when the TDD cycle is committed. Red tags follow `tdd/SRR-<id>-red-<n>`. A dash (—) means the work has not started.
- **Status:** Planned (Jira To Do) → In progress → In review (PR open) → Implemented (PR merged, CI green) → Verified.
- The PR author updates their row in the same PR, or the SRR-13 owner updates it after the merge.

## Sprint 1 requirements

| Requirement ID | Jira item | Test(s) | Red commit / tag | Green commit | PR | Status |
|---|---|---|---|---|---|---|
| TBD (SRR-3). Interview §3.1: the start of a reservation must be before its end | [SRR-9](https://muhammedsalihyesilay.atlassian.net/browse/SRR-9) | [`ReservationStartBeforeEndTest`](../../src/test/java/edu/mcbu/srr/domain/ReservationStartBeforeEndTest.java) (10:00–10:00 and 11:00–10:00 rejected) | [bfdea34](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/bfdea3466984cac27dd9560a8ea28017ac29dba0), tag [`tdd/SRR-9-red-1`](https://github.com/MuhammedSalihYesilay/study-room-reservation/tree/tdd/SRR-9-red-1) | [982743a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/982743a7079f4356126aff5c8244fc01ff33bcff) (refactor [e2c00d8](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/e2c00d8b03679ce4bb4bdb7f5ff9acb9d4a30a0e)) | [#11](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/11) | In review |
| TBD (SRR-3). Interview §3.1: a reservation cannot start before 08:00 or end after 23:00 | [SRR-6](https://muhammedsalihyesilay.atlassian.net/browse/SRR-6) | — | — | — | — | Planned (blocked by SRR-9) |
| TBD (SRR-3). Interview §3.2: a single reservation cannot be longer than 4 hours | [SRR-8](https://muhammedsalihyesilay.atlassian.net/browse/SRR-8) | — | — | — | — | Planned (builds on SRR-9) |

## Sprint 1 items without a requirement row

These Sprint 1 items are setup or documentation work. They do not implement a requirement, so they have no row above.

| Jira item | Work | PR(s) |
|---|---|---|
| [SRR-1](https://muhammedsalihyesilay.atlassian.net/browse/SRR-1) | Maven / Spring Boot skeleton and GitHub Actions CI | [#1](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/1), [#2](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/2), [#3](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/3), [#6](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/6), [#7](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/7), [#8](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/8), [#10](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/10) |
| [SRR-2](https://muhammedsalihyesilay.atlassian.net/browse/SRR-2) | Branch protection on `main` | — (GitHub setting) |
| [SRR-3](https://muhammedsalihyesilay.atlassian.net/browse/SRR-3) | Client interview record and requirements table v1 (source of the requirement IDs) | [#4](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/4) |
| [SRR-4](https://muhammedsalihyesilay.atlassian.net/browse/SRR-4) | Stakeholders, scope, MVP and deferred features | — |
| [SRR-5](https://muhammedsalihyesilay.atlassian.net/browse/SRR-5) | Risk register v1 | [#5](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/5) |
| [SRR-12](https://muhammedsalihyesilay.atlassian.net/browse/SRR-12) | Use case diagram, class diagram and SRS skeleton | [#12](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/12) |
| [SRR-13](https://muhammedsalihyesilay.atlassian.net/browse/SRR-13) | This traceability matrix | this PR |

## Open points

- Requirement IDs are replaced with the IDs from requirements table v1 when SRR-3 is merged.
- The SRR-9 row changes to Implemented when PR #11 is merged with green CI.
