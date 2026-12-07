# Sprint 1 Review and Retrospective

| | |
|---|---|
| **Date** | 6 December 2026 (last day of Sprint 1) |
| **Format** | Online meeting |
| **Meeting** | Sprint 1 Review + Sprint 1 Retrospective |
| **Project** | Group 21: Study Room and Laboratory Reservation (Topic 1) |
| **Facilitator** | Muhammed Salih Yeşilay (Scrum Master) |
| **Participants** | Muhammed Salih Yeşilay, Batuhan Tunç, Şekip Yaman Arslan, Umut Şahin, İbrahim Özel |
| **Sprint** | Sprint 1: 23 November – 6 December 2026 |

---

## 1. Sprint Review

### 1.1 Sprint Goal

Sprint 1 Goal in Jira: *"Set up the project and CI, document client requirements, and complete the first TDD cycles."*

**Assessment:** The goal was **largely achieved.**
- The project skeleton, CI and branch protection on `main` are in place.
- Client requirements are documented: requirements table v1 was reviewed and accepted by the client role-player on 3 December.
- The first TDD cycle (SRR-9) is merged into `main`. The SRR-8 cycle is complete on its branch but not merged; SRR-6 has not started. The TDD part of the goal continues in Sprint 2.

**Note:** The Sprint 1 Goal in the 23 November planning record also included the overlap rule (SRR-7). Because Jira and GitHub were set up late (28 November), the scope was narrowed on 1 December: **SRR-7, SRR-10 and SRR-11 were moved to Sprint 2** and the Sprint Goal in Jira was written accordingly.

### 1.2 Completed items (8 of 10)

| Jira | Item | PR | Owner |
|---|---|---|---|
| SRR-1 | Maven/Spring Boot skeleton and GitHub Actions CI | #1–#3, #6–#8, #10 | Muhammed |
| SRR-2 | Branch protection on `main` (PR, 1 approval, green CI, approval of the most recent push) | Repository setting (2 December) | Muhammed |
| SRR-3 | Client interview and requirements table v1 (7 UR, 20 SR, 4 NFR; accepted by the client) | #4, #14 | Batuhan |
| SRR-4 | Stakeholders, scope, MVP and deferred features | #15 | Batuhan |
| SRR-5 | Risk register v1 | #5 | Muhammed |
| SRR-9 | `Reservation` class and start-before-end rule (first TDD cycle: Red tag `tdd/SRR-9-red-1`, Green, Refactor) | #11 | Şekip Yaman |
| SRR-12 | Use case diagram, class diagram and SRS skeleton | #12 | Şekip Yaman |
| SRR-13 | Traceability matrix v1 (with SR-1/SR-2/SR-3) | #13 | İbrahim |

At the end of the Sprint no pull request was open (15 closed). Every PR was approved with a review comment and merged with green CI.

**Process changes during Sprint 1:**
- PR #8 (2 December): the AI usage rule was aligned with the "Responsible use of assistance" section of the course guide; AI use is recorded in `docs/ai-usage-log.md`.
- PR #10 (2 December): the personal AI tool configuration file (`CLAUDE.md`) was removed from the repository; each member keeps their own copy locally.

### 1.3 Items not completed (moved to Sprint 2)

| Jira | Item | Status | Owner | Next step |
|---|---|---|---|---|
| SRR-8 | Reject invalid duration / maximum duration exceeded (TDD) | In Progress. Red → Green → Refactor done on `feature/SRR-8-max-duration` (tag `tdd/SRR-8-red-1`). | Batuhan | Update the branch with `main`, open the PR, review and merge |
| SRR-6 | Reject reservation outside opening hours (TDD) | To Do. Test scenarios prepared. | Umut | Red test → rule → PR |

**Why they were not completed:** Both depend on the `Reservation` class from SRR-9. PR #11 was opened on 2 December and approved by İbrahim, but it could not be merged because the branch was behind `main`. On the evening of 6 December the Scrum Master updated the branch and merged it once CI was green. This left no time in the Sprint for SRR-6 and SRR-8.

### 1.4 Demonstration

- Green CI (`build-and-test`) in GitHub Actions and a local `./mvnw verify` run.
- SRR-9 tests: reservations 10:00–10:00 and 11:00–10:00 are rejected and no reservation is created. The Red output is saved in `docs/tdd/SRR-9-red-1.txt` and the cycle is recorded in `docs/tdd-evidence.md`.
- Requirements table v1, scope document, use case / class diagrams and traceability matrix.
- Jira board and GitHub pull request list.

### 1.5 Client feedback (3 December 2026)

Batuhan presented the client feedback session and the review of the requirements table with the client role-player Mehmet Balcı (`docs/meetings/2026-12-03-client-feedback.md`, `docs/requirements/reviews/2026-12-03-mehmet-balci.md`):

- **Q4 resolved:** Laboratories are reserved by academic staff only; students reserve study rooms. Academic staff may also reserve study rooms.
- **New rules:** minimum 1 hour (SR-4); at most 7 days ahead and no reservation in the past (SR-5); open every day (SR-17); full or half hours only (SR-18); the administrator may create reservations under the same rules (SR-19); fixed resource list (SR-20).
- Sprint 2 Jira items **SRR-14 … SRR-19** were created for these rules (not yet assigned).
- Measurable NFRs: 2 seconds with 50 concurrent users, availability 08:00–23:00, usability test, error messages in Turkish.
- **Weekly feedback:** Tuesdays. Next session: **8 December 2026**.
- **Open question:** May the administrator reserve laboratories? (gap between SR-10 and SR-19). To be asked on 8 December.

### 1.6 Input for Sprint 2 Planning

1. Carried over: SRR-8 (Batuhan), SRR-6 (Umut).
2. Moved earlier: SRR-7 (overlap rule, Umut + İbrahim pair), SRR-10 (persistence + first integration test, İbrahim), SRR-11 (API endpoint, Muhammed).
3. New rules: SRR-14 … SRR-19, to be assigned at Planning.
4. **TDD target:** the course guide requires at least 5 cycles and at least 1 cycle per member. One cycle is merged so far (Şekip Yaman). In Sprint 2 Batuhan, Umut, İbrahim and Muhammed each need at least one merged cycle.
5. Design: update the use case and class diagrams for SR-10, SR-19 and the new time rules; add the two sequence diagrams (one with a failure path) and the state diagram required by the course guide (Şekip Yaman).
6. Empty sections of the requirements table: form-based specifications (FS-1, FS-2), decision table (DT-1), scenarios (SC-1 … SC-3) (Batuhan).
7. Sprint 2 work from the planning record: simultaneous-request rule (pairing + database integration test), Docker + Docker Compose, test deployment, health check, rollback, the instructor's change challenge and regression tests.
8. Dates: **13 December** week 3 progress report; **20 December** Sprint 2 Review + Retrospective.

---

## 2. Sprint Retrospective

### 2.1 What went well

- Client feedback was collected early; Q4 was resolved within the Sprint and the requirements table became a client-accepted baseline.
- All changes went through pull requests; reviews included comments; `main` stayed protected.
- The SRR-9 TDD record is a good example: empty skeleton, Red failing on an assertion, Green and Refactor in separate commits, CI output saved.
- Requirements, scope, diagrams, risk register and traceability are linked to Jira items.
- AI use was recorded honestly.
- Daily Scrum messages were posted regularly in the team group chat.

### 2.2 What caused problems

- Jira and GitHub were set up late (28 November); the scope was narrowed and three items were moved to Sprint 2 (risk R6 occurred).
- `docs/ai-usage-log.md` is a single shared file, so almost every PR had a merge conflict in it.
- Because of the "branch must be up to date" and "approval of the most recent push" rules on `main`, every merge required other PRs to be updated and re-approved; PRs waited.
- SRR-9 was on the critical path and waited four days for a branch update; SRR-6 and SRR-8 could not be completed because of this.
- A GitHub Actions outage stopped CI for a while (outside the team's control).
- Blockers and waiting PRs were noticed late.

### 2.3 Decisions (improvement actions for Sprint 2)

| # | Decision | Owner | When |
|---|---|---|---|
| 1 | If a PR waits more than 24 hours for a review or a branch update, this is posted in the group chat; if the PR owner does not respond, another team member updates the branch and a different member approves. | PR owner; followed up by the Scrum Master | From Sprint 2 |
| 2 | A blocker is posted in the group chat as soon as it appears; the "Blockers" line of the Daily Scrum is never left empty. | Everyone | From Sprint 2 |
| 3 | Critical PRs that other items depend on (e.g. shared classes) are reviewed first and merged the same day where possible. | Reviewers | From Sprint 2 |
| 4 | When CI is unavailable, `./mvnw verify` is run locally and the result is written in the PR; CI is re-run once it is available again. | Everyone | When needed |

These decisions are tracked as process improvement evidence required by the course guide; their effect will be reviewed in the Sprint 2 Retrospective.

---

## 3. Action items

| # | Action | Owner | Due |
|---|---|---|---|
| 1 | SRR-8: update the branch with `main`, open the PR, review + merge | Batuhan | First days of Sprint 2 |
| 2 | SRR-6: TDD cycle and PR | Umut | First days of Sprint 2 |
| 3 | At least one TDD cycle each in Sprint 2 | İbrahim, Muhammed | Sprint 2 |
| 4 | Update the use case / class diagrams; add 2 sequence diagrams and 1 state diagram | Şekip Yaman | Sprint 2 |
| 5 | Ask whether the administrator may reserve laboratories; record the answer in the requirements table and open questions | Batuhan | 8 December (Tuesday) |
| 6 | Update the traceability matrix: SR-1 → Implemented, PR #15 in the SRR-4 row | İbrahim | Start of Sprint 2 |
| 7 | Update the risk register: R6 occurred; add the risks "critical PR waiting" and "conflicts in a shared file" | Muhammed | Start of Sprint 2 |
| 8 | Copy the Daily Scrum messages into `docs/daily-scrum/` (23 November – 6 December) | Muhammed | 7 December |
| 9 | Close Sprint 1 in Jira (SRR-6, SRR-8 → Sprint 2); start Sprint 2 after Sprint 2 Planning | Muhammed | 7 December |
| 10 | Give the instructor read access to Jira | Muhammed | Before 13 December |
| 11 | Prepare the 13 December progress report | Everyone (coordinated by Muhammed) | 13 December |

---

## 4. Evidence

- Jira Sprint 1 board (Done: SRR-1, 2, 3, 4, 5, 9, 12, 13; carried over: SRR-6, SRR-8)
- GitHub PRs #1–#15 and their review comments
- PR #11: review, branch update and CI result
- SRR-9 TDD commits, tag `tdd/SRR-9-red-1`, `docs/tdd-evidence.md`
- `docs/meetings/2026-12-03-client-feedback.md`, `docs/requirements/reviews/2026-12-03-mehmet-balci.md`
- Jira items SRR-14 … SRR-19

**Record status:** Approved by the team (6 December 2026).
