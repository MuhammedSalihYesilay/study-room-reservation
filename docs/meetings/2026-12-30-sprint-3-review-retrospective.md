# Sprint 3 Review and Retrospective

| | |
|---|---|
| **Date** | 30 December 2026, started at 14:13 (planned for 20:00, moved earlier because of a technical problem) |
| **Meeting** | Sprint 3 Review + Sprint 3 Retrospective, face to face |
| **Project** | Group 21: Study Room and Laboratory Reservation (Topic 1) |
| **Facilitator** | Muhammed Salih Yeşilay (Scrum Master) |
| **Participants** | Muhammed Salih Yeşilay (Scrum Master), Batuhan Tunç (Product Owner), Şekip Yaman Arslan, Umut Şahin, İbrahim Özel (all members attended) |
| **Sprint** | Sprint 3: 21 December 2026 – 3 January 2027 |

---

## 1. Sprint Review

### 1.1 Sprint Goal

Finish the MVP (role rule in `book`, cancellation, free time slots, administrator list and cancellation), deploy to the test environment with rollback, measure NFR-1 and complete the final documents.

**Against the goal:**
- The MVP is complete and released as `v1.0.0` (27 December 2026, commit `4c9cb9d`).
- The test environment, the hourly health check and the rollback `v0.2.0` → `v0.1.0` work (`docs/deployment.md`).
- NFR-1 was measured with `v0.2.0`: p(95) 484 ms, limit 2 seconds (`docs/load-test.md`).
- The client accepted `v1.0.0` and UR-1–UR-7 on 27 December (`docs/meetings/2026-12-27-client-demo-acceptance.md`).
- Not finished at the time of the meeting: the items in section 1.4.

### 1.2 Merged pull requests (21, #41–#61)

| PR | Jira | Item | Merged |
|---|---|---|---|
| #41 | SRR-42 | Sprint 2 Review/Retrospective record, risk register, Daily Scrum W50/W51 | 21 Dec |
| #42 | SRR-24 | Release workflow, test environment and hourly health check | 21 Dec |
| #44 | SRR-38 | Remaining Sprint 2 rows of the traceability matrix | 21 Dec |
| #46 | SRR-25 | Rollback rehearsal | 21 Dec |
| #43 | SRR-36 | Free time slots of a room for a day (TDD) | 22 Dec |
| #49 | SRR-43 | GitHub Actions versions; health check moved to minute 17 | 22 Dec |
| #50 | SRR-45 | Hourly trigger for the health check | 23 Dec |
| #45 | SRR-33 | Seeded rooms and users, role rule in `book` (TDD) | 23 Dec |
| #48 | SRR-34 | Cancel own reservation (TDD) | 24 Dec |
| #53 | SRR-37 | NFR-1 load test | 24 Dec |
| #52 | SRR-35 | 409 for conflicts, Turkish error messages (TDD) | 24 Dec |
| #51 | SRR-40 | Client feedback of 22 December (Q15) | 24 Dec |
| #55 | SRR-25 | Rollback from `v0.2.0` to `v0.1.0` | 24 Dec |
| #47 | SRR-41 | Defect log | 24 Dec |
| #54 | SRR-32 | Administrator cancels any reservation (TDD) | 25 Dec |
| #56 | SRR-46 | Administrator lists all reservations (TDD) | 25 Dec |
| #58 | SRR-38 | Sprint 3 rows of the traceability matrix | 25 Dec |
| #57 | SRR-39 | Final update of the diagrams and the SRS | 25 Dec |
| #59 | SRR-47 | Free time slots of all rooms (TDD) | 25 Dec |
| #60 | SRR-38 | SR-15 row and independent setup attempt | 27 Dec |
| #61 | SRR-40 | Client demo and acceptance check | 27 Dec |

Releases: `v0.1.0` (21 December), `v0.2.0` (24 December), `v1.0.0` (27 December).

### 1.3 TDD cycles

Cycles 13–19 were merged in Sprint 3 (`docs/tdd-evidence.md`).

| # | Jira | Rule | Developer |
|---|---|---|---|
| 13 | SRR-36 | Free time slots of a room | Şekip Yaman Arslan |
| 14 | SRR-33 | Role rule in the booking flow | İbrahim Özel |
| 15 | SRR-34 | Cancel own reservation | Umut Şahin |
| 16 | SRR-35 | 409 and Turkish error messages | Batuhan Tunç |
| 17 | SRR-32 | Administrator cancels any reservation | Batuhan Tunç |
| 18 | SRR-46 | Administrator lists all reservations | Batuhan Tunç |
| 19 | SRR-47 | Free time slots of all rooms | Şekip Yaman Arslan |

### 1.4 Not completed at the time of the meeting

| Item | Status |
|---|---|
| NFR-2 result (SRR-38) | The test week ends with the check at 23:17 today. No check had failed so far. |
| Final report (SRR-44) | To be written after this meeting. |

### 1.5 Usability test (NFR-3)

The team first planned to report NFR-3 as not measured and then decided in the meeting to test it with five students through the API. All five made the reservation, four of them in 30 seconds or less. Conditions and limitations are in `docs/usability-test.md`.

---

## 2. Sprint Retrospective

### 2.1 What went well and what was difficult

| Member | Went well | Difficult |
|---|---|---|
| Muhammed Salih Yeşilay | All three releases went out | Merging the pull requests one by one took time |
| Batuhan Tunç | The client accepted `v1.0.0` | Waiting for #45 and #48 before starting SRR-35 |
| Şekip Yaman Arslan | The problem with the hourly check was solved | GitHub did not start the scheduled checks |
| Umut Şahin | The rollback worked | #47 and #48 waited for several days |
| İbrahim Özel | The load test was well within the limit | #45 had to be updated several times |

No Daily Scrum messages were posted on 22 and 23 December.

### 2.2 Follow-up of the Sprint 2 Retrospective decisions

| # | Sprint 2 decision | Sprint 3 data |
|---|---|---|
| 1 | If a PR waits more than 24 hours, the Scrum Master assigns another reviewer | Not applied as written. #45, #47 and #48 waited two to three days; on 24 December the merge order was changed so that #51 and #52 did not wait for #47. |
| 2 | Waiting PRs are written by number in the Daily Scrum | Done in several entries from 21 December on; there were no entries on 22 and 23 December. |
| 3 | Traceability and diagram updates are made inside each PR | Partly. #59 updated the diagrams itself; the traceability rows still came in separate PRs (#44, #58, #60). |
| 4 | The merge order is announced one day in advance | Announced in the group chat, mostly on the same day. |

**Improvement:** in Sprint 2 a pull request waited up to 9 days (#20, #21, #23); in Sprint 3 the longest wait was about 3 days (#47), and #56–#59 were all merged on 25 December.

### 2.3 Lesson

Small pull requests that wait no longer than 24 hours.

---

## 3. Decisions

1. `v1.0.0` is the final release. The code does not change any more.
2. The three small limitations from the client demo are not fixed; they are listed as known limitations in the final report.
3. NFR-3 is tested with five students through the API, and the result is reported with its limitations (`docs/usability-test.md`).
4. İbrahim records the NFR-2 result after the last check tonight, Umut reviews it and Muhammed merges it (SRR-38).
5. Muhammed writes the final report (SRR-44); every member reads their own part on 31 December.
6. Every member prepares to explain one piece of their own work in the individual defense.
7. Lesson of the project: small pull requests, no waiting longer than 24 hours.
