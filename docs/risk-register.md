# Risk Register

Owner of this register: Scrum Master (Muhammed Salih Yeşilay). The highest risks are reviewed at every Sprint Review and checkpoint, and the `Last reviewed` column is updated.

Scale: Likelihood and Impact are Low / Medium / High.

| ID | Risk | Owner | Likelihood | Impact | Mitigation | Status | Last reviewed |
|---|---|---|---|---|---|---|---|
| R1 | Sprint 3 overlaps New Year and exam period | Muhammed | High | High | Finish deployment and rollback in Sprint 2; Sprint 3 for acceptance and polish only | Open | 2026-12-01 |
| R2 | Client role-player not available weekly | Batuhan | Medium | Medium | Fixed weekly slot; unanswered questions logged as assumptions | Open | 2026-12-01 |
| R3 | Team unfamiliar with Docker / CI | Muhammed | Medium | Medium | Basic pipeline in week 1; shared setup guide | Open | 2026-12-01 |
| R4 | Unbalanced contribution | Muhammed | Medium | High | Every member owns TDD, review and requirement items each Sprint | Open | 2026-12-01 |
| R5 | Simultaneous-request rule harder than expected | Umut | Medium | Medium | Pair programming; integration test against the database | Open | 2026-12-01 |
| R6 | Little time left before the Sprint 1 Review (tools set up late, on 28 November) | Muhammed | High | Medium | Sprint 1 scope narrowed: SRR-7, SRR-10 and SRR-11 moved to Sprint 2 | Occurred (Sprint 1): SRR-6 and SRR-8 were also not finished in Sprint 1 and moved to Sprint 2 | 2026-12-09 |
| R7 | A critical PR waits for a review or a branch update and blocks the items that depend on it (in Sprint 1, SRR-9 waited four days; SRR-6 and SRR-8 could not be finished) | Muhammed | High | High | Retrospective decisions 1 and 3 (6 December): a PR waiting more than 24 hours is posted in the group chat; if the owner does not respond, another member updates the branch and a different member approves; critical PRs are reviewed first and merged the same day where possible | Open | 2026-12-09 |
| R8 | Merge conflicts in shared files (`docs/ai-usage-log.md`, `docs/tdd-evidence.md`, `docs/requirements/traceability.md`); with the "branch must be up to date" and "approval of the most recent push" rules, every merge makes other PRs update and get re-approved | Muhammed | High | Medium | When resolving a conflict in a log file, the lines from both sides are kept; PRs are merged one at a time in an agreed order and the next owner updates the branch right after a merge | Open | 2026-12-09 |

Risks R1–R5 come from the Sprint 1 Planning meeting (`docs/meetings/2026-11-23-sprint-1-planning.md`). R6 was added on 1 December 2026. R7 and R8 come from the Sprint 1 Review + Retrospective (`docs/meetings/2026-12-06-sprint-1-review-retrospective.md`).

## Review history

| Date | Event | Changes |
|---|---|---|
| 2026-12-01 | Risk register v1 created | R1–R5 from Sprint 1 Planning; R6 added |
| 2026-12-09 | Updated after the Sprint 1 Review + Retrospective (6 December) | R6 marked as occurred; R7 and R8 added |
