# Risk Register

Owner of this register: Scrum Master (Muhammed Salih Yeşilay). The highest risks are reviewed at every Sprint Review and checkpoint, and the `Last reviewed` column is updated.

Scale: Likelihood and Impact are Low / Medium / High.

| ID | Risk | Owner | Likelihood | Impact | Mitigation | Status | Last reviewed |
|---|---|---|---|---|---|---|---|
| R1 | Sprint 3 overlaps New Year and exam period | Muhammed | High | High | Deployment (SRR-24) and the rollback rehearsal (SRR-25) were not finished in Sprint 2 and are planned in Sprint 3 (test environment 21–23 December, rollback 27 December). Code freeze on the evening of 28 December, after that only bug fixes and documents; Sprint 3 Review on 30 December, everything ready on 31 December, submission on 1 January 2027 (decisions 1 and 8, 20 December) | Open | 2026-12-21 |
| R2 | Client role-player not available weekly | Batuhan | Medium | Medium | Fixed weekly slot; unanswered questions logged as assumptions | Open | 2026-12-01 |
| R3 | Team unfamiliar with Docker / CI | Muhammed | Medium | Medium | Basic pipeline in week 1; shared setup guide | Open | 2026-12-01 |
| R4 | Unbalanced contribution | Muhammed | Medium | High | Every member owns TDD, review and requirement items each Sprint | Open | 2026-12-01 |
| R5 | Simultaneous-request rule harder than expected | Umut | Medium | Medium | Pair programming; integration test against the database | Mitigated: SR-9 implemented by pair TDD (cycle 12, PR #40) with one application lock (decision 0002); the remaining single-instance limit is R11 | 2026-12-21 |
| R6 | Little time left before the Sprint 1 Review (tools set up late, on 28 November) | Muhammed | High | Medium | Sprint 1 scope narrowed: SRR-7, SRR-10 and SRR-11 moved to Sprint 2 | Closed: occurred in Sprint 1 (SRR-6 and SRR-8 were also not finished in Sprint 1 and moved to Sprint 2); both were merged early in Sprint 2 (#17, #18) | 2026-12-21 |
| R7 | A critical PR waits for a review or a branch update and blocks the items that depend on it (in Sprint 1, SRR-9 waited four days; SRR-6 and SRR-8 could not be finished) | Muhammed | High | High | Retrospective decisions 1 and 3 (6 December): a PR waiting more than 24 hours is posted in the group chat; if the owner does not respond, another member updates the branch and a different member approves; critical PRs are reviewed first and merged the same day where possible. Retrospective decisions 1–4 (20 December): if a PR waits more than 24 hours, the Scrum Master assigns another reviewer; waiting PRs are written by number in the Daily Scrum every evening; traceability and diagram updates are made inside each PR; the merge order is announced one day in advance | Occurred (Sprint 2): PRs waited up to 9 days (#20, #21, #23) and 10 PRs were merged on 18 December | 2026-12-21 |
| R8 | Merge conflicts in shared files (`docs/ai-usage-log.md`, `docs/tdd-evidence.md`, `docs/requirements/traceability.md`); with the "branch must be up to date" and "approval of the most recent push" rules, every merge makes other PRs update and get re-approved | Muhammed | High | Medium | When resolving a conflict in a log file, the lines from both sides are kept; PRs are merged one at a time in an agreed order and the next owner updates the branch right after a merge. Retrospective decisions 1–4 (20 December, see R7) | Open | 2026-12-21 |
| R9 | The client's answer to Q15 (does SR-21, one active reservation per user, also apply to the administrator?) comes late, after the code freeze | Batuhan | Low | Medium | Batuhan asks the client (SRR-40); until the answer arrives the code stays as it is; if the administrator is exempt, the change is handled as CR-3 (change log → test → code) (decision 3, 20 December) | Closed: the client answered on 22 December, before the code freeze; SR-21 also applies to the administrator, so there is no CR-3 and no code change | 2026-12-23 |
| R10 | NFR-1 – NFR-4 are not measured yet, so the quality requirements cannot be shown as met | İbrahim | Medium | High | NFR-1 load test with k6 in the test environment (SRR-37); Turkish error messages for NFR-4 (SRR-35, Batuhan); NFR-3 explained in the final report through the API, no user interface (decisions 5, 11 and 12, 20 December) | Open | 2026-12-21 |
| R11 | The booking lock works within one application instance only (decision 0002); a second application container could give the same slot twice | Muhammed | Low | High | The test environment runs one application container (`compose.yaml`, SRR-24); if more instances are needed, decision 0002 is replaced by a database lock or constraint | Open | 2026-12-21 |
| R12 | The MVP stays incomplete: cancellation, the list of free slots and the administrator's work are not implemented | Umut (SRR-34), Şekip Yaman (SRR-36), Batuhan (SRR-32) | Medium | High | Cancellation and the list of free slots are finished in Sprint 3 (decision 4); planned merges by 26 December and the administrator work by 27 December, before the code freeze; retrospective decisions 1–4 against waiting PRs | Open | 2026-12-21 |
| R13 | GitHub Actions warnings about Node.js 20 and `actions/setup-java@v4`; CI could stop working when the old versions are no longer supported | Şekip Yaman | Medium | Medium | Update the actions in `.github/workflows/` to supported versions (SRR-43) before the code freeze | Open | 2026-12-21 |

Risks R1–R5 come from the Sprint 1 Planning meeting (`docs/meetings/2026-11-23-sprint-1-planning.md`). R6 was added on 1 December 2026. R7 and R8 come from the Sprint 1 Review + Retrospective (`docs/meetings/2026-12-06-sprint-1-review-retrospective.md`). R9–R13 come from the Sprint 2 Review + Retrospective (`docs/meetings/2026-12-20-sprint-2-review-retrospective.md`).

## Review history

| Date | Event | Changes |
|---|---|---|
| 2026-12-01 | Risk register v1 created | R1–R5 from Sprint 1 Planning; R6 added |
| 2026-12-09 | Updated after the Sprint 1 Review + Retrospective (6 December) | R6 marked as occurred; R7 and R8 added |
| 2026-12-21 | Updated after the Sprint 2 Review + Retrospective (20 December) | R1 mitigation updated (Sprint 3 schedule, code freeze 28 December, submission 1 January 2027); R5 mitigated; R6 closed; R7 marked as occurred in Sprint 2; retrospective decisions 1–4 added to R7 and R8; R9–R13 added |
| 2026-12-23 | Client answer to Q15 (22 December) | R9 closed |
