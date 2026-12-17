# Traceability Matrix

Owner: İbrahim Özel. Jira item: SRR-13.
Links each requirement to its Jira item, tests and the commits / PRs that implemented it. Updated as part of the Definition of Done.

Version 1 (2 December 2026, requirement IDs added 4 December 2026) covers the requirements planned for Sprint 1 (23 November – 6 December 2026).

## How to read and update this table

- **Requirement ID:** comes from requirements table v1 (`docs/requirements/requirements.md`, SRR-3). The statement, source and verification method of each ID are in that table.
- **Test(s), Red, Green, PR:** filled when the TDD cycle is committed. Red tags follow `tdd/SRR-<id>-red-<n>`. A dash (—) means the work has not started.
- **Status:** Planned (Jira To Do) → In progress → In review (PR open) → Implemented (PR merged, CI green) → Verified.
- The PR author updates their row in the same PR, or the SRR-13 owner updates it after the merge.

## Sprint 1 requirements

| Requirement ID | Jira item | Test(s) | Red commit / tag | Green commit | PR | Status |
|---|---|---|---|---|---|---|
| SR-1: start before end | [SRR-9](https://muhammedsalihyesilay.atlassian.net/browse/SRR-9) | [`ReservationStartBeforeEndTest`](../../src/test/java/edu/mcbu/srr/domain/ReservationStartBeforeEndTest.java) (10:00–10:00 and 11:00–10:00 rejected) | [bfdea34](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/bfdea3466984cac27dd9560a8ea28017ac29dba0), tag [`tdd/SRR-9-red-1`](https://github.com/MuhammedSalihYesilay/study-room-reservation/tree/tdd/SRR-9-red-1) | [982743a](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/982743a7079f4356126aff5c8244fc01ff33bcff) (refactor [e2c00d8](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/e2c00d8b03679ce4bb4bdb7f5ff9acb9d4a30a0e)) | [#11](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/11) | Implemented |
| SR-2: within opening hours 08:00–23:00 | [SRR-6](https://muhammedsalihyesilay.atlassian.net/browse/SRR-6) | [`ReservationOpeningHoursTest`](../../src/test/java/edu/mcbu/srr/domain/ReservationOpeningHoursTest.java) | [0ac5782](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/0ac578289a4bf627c4b4302e62b2af913e49b535), tag [`tdd/SRR-6-red-1`](https://github.com/MuhammedSalihYesilay/study-room-reservation/tree/tdd/SRR-6-red-1) | [6a61be4](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/6a61be47e76087905a778bb06b5f3b4c794f5e74) | [#18](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/18) | Implemented |
| SR-3: at most 4 hours | [SRR-8](https://muhammedsalihyesilay.atlassian.net/browse/SRR-8) | [`ReservationMaxDurationTest`](../../src/test/java/edu/mcbu/srr/domain/ReservationMaxDurationTest.java) (10:00–14:00 accepted, 10:00–14:30 rejected) | [c7dac92](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/c7dac922e7e5121e8193a953d0e0ee361002ace2), tag [`tdd/SRR-8-red-1`](https://github.com/MuhammedSalihYesilay/study-room-reservation/tree/tdd/SRR-8-red-1) | [c62a826](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/c62a82678c57052aecfb9f00257aff32f18f3cf4) (refactor [d9e88f8](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/d9e88f8f22cc0d50af991a8cce63e2afa4cd7908)) | [#17](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/17) | Implemented |

## Sprint 2 requirements

| Requirement ID | Jira item | Test(s) | Red commit / tag | Green commit | PR | Status |
|---|---|---|---|---|---|---|
| SR-4: at least 1 hour | [SRR-14](https://muhammedsalihyesilay.atlassian.net/browse/SRR-14) | [`ReservationMinDurationTest`](../../src/test/java/edu/mcbu/srr/domain/ReservationMinDurationTest.java) (10:00–11:00 accepted, 10:00–10:30 rejected) | [de94e6c](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/de94e6c156a1a7113a4f3fed31dcccfdf6691d4c), tag [`tdd/SRR-14-red-1`](https://github.com/MuhammedSalihYesilay/study-room-reservation/tree/tdd/SRR-14-red-1) | [500aba2](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/500aba2a28aca717951aafc5d4091b6dd4af0536) (refactor [0801edb](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/0801edb1ddb75d3b1f2ae69603d1511684ae2785)) | [#24](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/24) | Implemented |
| SR-10 (v2): students reserve study rooms only; academic staff and the administrator also reserve laboratories | [SRR-16](https://muhammedsalihyesilay.atlassian.net/browse/SRR-16) | [`ResourceAccessRuleTest`](../../src/test/java/edu/mcbu/srr/domain/ResourceAccessRuleTest.java) (student and laboratory rejected; student and study room, academic staff and laboratory, administrator and laboratory allowed) | [9b0c6be](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/9b0c6be9f615b40fa76a4f54ad7f9b69583d209e), tag [`tdd/SRR-16-red-1`](https://github.com/MuhammedSalihYesilay/study-room-reservation/tree/tdd/SRR-16-red-1) | [601a20f](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/601a20f051c989566be12f6ca0b261a5014344f1) (no refactor needed) | [#27](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/27) | Implemented |
| SR-17: every day of the week, including weekends and public holidays | [SRR-17](https://muhammedsalihyesilay.atlassian.net/browse/SRR-17) | [`ReservationDailyAvailabilityTest`](../../src/test/java/edu/mcbu/srr/domain/ReservationDailyAvailabilityTest.java) (Saturday, Sunday and Republic Day within opening hours accepted) | — (regression test: it passed against the existing code, so there is no Red commit) | [870efb0](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/870efb00e8aa7ea8f4dc8298850b0d2e253907e0) (fixed clock [869ec24](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/869ec24f4d441f205122a401f7d4df93500ba598)) | [#19](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/19) | Implemented |

## Sprint 1 items without a requirement row

These Sprint 1 items are setup or documentation work. They do not implement a requirement, so they have no row above.

| Jira item | Work | PR(s) |
|---|---|---|
| [SRR-1](https://muhammedsalihyesilay.atlassian.net/browse/SRR-1) | Maven / Spring Boot skeleton and GitHub Actions CI | [#1](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/1), [#2](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/2), [#3](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/3), [#6](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/6), [#7](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/7), [#8](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/8), [#10](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/10) |
| [SRR-2](https://muhammedsalihyesilay.atlassian.net/browse/SRR-2) | Branch protection on `main` | — (GitHub setting) |
| [SRR-3](https://muhammedsalihyesilay.atlassian.net/browse/SRR-3) | Client interview record and requirements table v1 (source of the requirement IDs) | [#4](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/4), [#14](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/14) |
| [SRR-4](https://muhammedsalihyesilay.atlassian.net/browse/SRR-4) | Stakeholders, scope, MVP and deferred features | — |
| [SRR-5](https://muhammedsalihyesilay.atlassian.net/browse/SRR-5) | Risk register v1 | [#5](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/5) |
| [SRR-12](https://muhammedsalihyesilay.atlassian.net/browse/SRR-12) | Use case diagram, class diagram and SRS skeleton | [#12](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/12) |
| [SRR-13](https://muhammedsalihyesilay.atlassian.net/browse/SRR-13) | This traceability matrix | [#13](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/13) |

## Open points

- SR-18 (start and end on a full or half hour) was added to requirements table v1 after the 3 December client review. It is planned as SRR-18 (PR #29, open); its row is added when #29 is merged.
- SR-1 (#11), SR-2 (#18) and SR-3 (#17) are merged with green CI, so their rows are Implemented (updated in SRR-27, 10 December 2026). SR-1–SR-3 were planned for Sprint 1; SR-2 and SR-3 were finished in Sprint 2 because they waited for SRR-9.
- Sprint 2 rows SR-4 (#24), SR-10 (#27) and SR-17 (#19) were added in SRR-27 on 17 December 2026, after their PRs were merged with green CI. The other Sprint 2 rows (for example SR-5, SR-18 and SR-19) are added when their PRs are merged.
