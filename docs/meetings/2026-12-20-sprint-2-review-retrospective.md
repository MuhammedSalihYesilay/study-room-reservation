# Sprint 2 Review and Retrospective

| | |
|---|---|
| **Date** | 20 December 2026 (last day of Sprint 2), about 10:30–12:30 |
| **Meeting** | Sprint 2 Review + Sprint 2 Retrospective |
| **Project** | Group 21: Study Room and Laboratory Reservation (Topic 1) |
| **Facilitator** | Muhammed Salih Yeşilay (Scrum Master) |
| **Participants** | Muhammed Salih Yeşilay (Scrum Master), Batuhan Tunç (Product Owner), Şekip Yaman Arslan, Umut Şahin, İbrahim Özel (all members attended) |
| **Sprint** | Sprint 2: 7 December – 20 December 2026 |

---

## 1. Sprint Review

### 1.1 Sprint Goal

Sprint 2 Goal in Jira: *"Implement the client's new time and role rules with TDD (at least one merged cycle per member), add persistence, the API endpoint and Docker setup, and complete the design and requirement documents."*

**Against the goal:**
- TDD: cycles 1–12 are recorded in `docs/tdd-evidence.md` and every member has at least one merged cycle (section 1.3).
- Persistence (SRR-10, #22), the API endpoint `POST /api/reservations` (SRR-11, #38) and Docker + Docker Compose with a CI health check (SRR-22, #30) are merged.
- Design and requirement documents: sequence and state diagrams (#23, #39), form-based specifications, decision table and scenarios (#26), client changes CR-1 and CR-2 (#25, #34).
- Not finished: the role rule is not connected to `book`, and the other items in section 1.4.

### 1.2 Merged pull requests (24, #17–#40)

All 24 pull requests in the Sprint 2 milestone were merged; none is open.

| PR | Jira | Item | Merged |
|---|---|---|---|
| #17 | SRR-8 | Reject a reservation longer than 4 hours (TDD) | 7 Dec |
| #18 | SRR-6 | Enforce reservation opening hours (TDD) | 7 Dec |
| #19 | SRR-17 | Verify reservations on weekends and public holidays | 10 Dec |
| #20 | SRR-23 | Verify the Actuator health endpoint | 16 Dec |
| #21 | SRR-29 | Sprint 1 Daily Scrum records (W48, W49) | 16 Dec |
| #22 | SRR-10 | Persist reservations; first integration test (TDD) | 15 Dec |
| #23 | SRR-20 | Sequence and state diagrams; use case and class diagrams updated | 16 Dec |
| #24 | SRR-14 | Reject a reservation shorter than 1 hour (TDD) | 16 Dec |
| #25 | SRR-19 | Record the client answer on administrator laboratory reservations (CR-1) | 17 Dec |
| #26 | SRR-26 | Form-based specifications, decision table and scenarios | 17 Dec |
| #27 | SRR-16 | Restrict laboratories to academic staff and the administrator (TDD) | 17 Dec |
| #28 | SRR-27 | Mark SR-1, SR-2 and SR-3 as Implemented in the traceability matrix | 17 Dec |
| #29 | SRR-18 | Reject a start or end that is not on a full or half hour (TDD) | 17 Dec |
| #30 | SRR-22 | Dockerfile and Docker Compose (API + PostgreSQL) with a CI health check | 18 Dec |
| #31 | SRR-1 | Stop tracking `ai-usage-log.md` | 18 Dec |
| #32 | SRR-28 | Update the risk register after the Sprint 1 Retrospective | 18 Dec |
| #33 | SRR-15 | Reject a reservation in the past or more than 7 days ahead (TDD) | 18 Dec |
| #34 | SRR-30 | Record the 15 December client feedback (CR-2, SR-21) | 18 Dec |
| #35 | SRR-7 | Reject overlapping room reservations (TDD, pair) | 18 Dec |
| #36 | SRR-31 | Reject a second reservation while the user's active one has not ended (TDD) | 18 Dec |
| #37 | SRR-19 | Verify that the administrator reserves under the same rules | 18 Dec |
| #38 | SRR-11 | Create a reservation through the REST API (TDD) | 18 Dec |
| #39 | SRR-20 | Align SD-1 with `book` and add the SR-21 path (review notes on #23) | 19 Dec |
| #40 | SRR-21 | Reject simultaneous requests for the same slot (TDD, pair; decision 0002) | 18 Dec |

### 1.3 TDD cycles

From `docs/tdd-evidence.md`. Cycle 1 was merged in Sprint 1; cycles 2–12 were merged in Sprint 2.

| # | Jira | Rule | Developer |
|---|---|---|---|
| 1 | SRR-9 | Start before end | Şekip Yaman Arslan |
| 2 | SRR-8 | Maximum 4 hours | Batuhan Tunç |
| 3 | SRR-6 | Opening hours 08:00–23:00 | Umut Şahin |
| 4 | SRR-10 | Store and read back a reservation | İbrahim Özel |
| 5 | SRR-14 | Minimum 1 hour | Batuhan Tunç |
| 6 | SRR-16 | Laboratories for academic staff and the administrator | İbrahim Özel |
| 7 | SRR-18 | Full or half hours only | Şekip Yaman Arslan |
| 8 | SRR-15 | Booking window (not in the past, at most 7 days ahead) | Muhammed Salih Yeşilay |
| 9 | SRR-7 | No overlap for the same room | Umut Şahin (driver), İbrahim Özel (pair review) |
| 10 | SRR-31 | One active reservation per user (SR-21) | Şekip Yaman Arslan |
| 11 | SRR-11 | Reservation API endpoint | Muhammed Salih Yeşilay |
| 12 | SRR-21 | Simultaneous requests for the same slot (SR-9) | Batuhan Tunç (Red), İbrahim Özel (Green), pair |

Every member has at least one merged cycle. The Red output of each cycle is saved in `docs/tdd/`.

### 1.4 Not completed

| Item | Status |
|---|---|
| Role rule in `book` | `ResourceAccessRule` (SRR-16) exists, but `ReservationService.book` does not call it |
| Cancellation | Not implemented |
| List of free slots | Not implemented |
| Administrator listing and cancelling all reservations | Not implemented |
| Error messages | In English; NFR-4 requires Turkish |
| Conflict response | No separate 409 for an overlap; every rule violation returns 400 |
| NFR-1 – NFR-4 | Not measured |

### 1.5 Client feedback during Sprint 2

Weekly client sessions were held; their records are `docs/meetings/2026-12-08-client-feedback.md` and `docs/meetings/2026-12-15-client-feedback.md` (CR-1, CR-2, SR-21).

---

## 2. Sprint Retrospective

### 2.1 What went well

- Every member did TDD, and the Red outputs were saved.
- Weekly sessions with the client were held.
- The simultaneous-request problem was solved by pair programming (decision 0002).
- The CI and Docker checks stayed green on `main`.

### 2.2 What caused problems

- Pull requests waited up to 9 days (#20, #21, #23), and the work was squeezed into the last days of the Sprint.
- On 18 December, 10 pull requests were merged one at a time.
- Documents (traceability, diagrams, Daily Scrum) fell behind the code.
- Daily Scrum was skipped on some days: 8, 9, 11, 12 and 13 December (W50); 14 and 20 December (W51).

### 2.3 Follow-up of the Sprint 1 Retrospective decisions

The Sprint 1 decisions (`docs/meetings/2026-12-06-sprint-1-review-retrospective.md`, section 2.3) are compared with the Sprint 2 records:

| # | Sprint 1 decision | Sprint 2 data |
|---|---|---|
| 1 | A PR waiting more than 24 hours is posted in the group chat; another member updates the branch and a different member approves | PRs still waited up to 9 days (#20, #21, #23). Followed by decisions 1 and 2 in section 2.4. |
| 2 | Blockers are posted at once; the Blockers line of the Daily Scrum is never empty | 7 days had no Daily Scrum entries (section 2.2). |
| 3 | Critical PRs are reviewed first and merged the same day where possible | 10 PRs were merged on 18 December. Followed by decision 4 in section 2.4. |

### 2.4 Retrospective decisions (improvement actions for Sprint 3)

| # | Decision |
|---|---|
| 1 | If a PR waits more than 24 hours, the Scrum Master assigns another reviewer. |
| 2 | Waiting PRs are written by number in the Daily Scrum every evening. |
| 3 | Traceability and diagram updates are made inside each PR itself. |
| 4 | The merge order is announced in the group chat one day in advance. |

---

## 3. Decisions

1. All work in Sprint 3 will be done. The code freezes on the evening of 28 December; after that only bug fixes and documents.
2. At least 3 analysed defects will be written in the defect log (SRR-41).
3. Q15: Batuhan will ask the client: "Should the one active reservation rule (SR-21) also apply to the administrator?" If the answer is "the administrator is exempt", it will be handled as CR-3 (change log → test → code). Until the answer arrives, the code stays as it is.
4. Cancellation and the list of free slots will be finished in Sprint 3.
5. 409 for a reservation conflict and for the losing simultaneous request; 400 for other rule violations. Error messages will be in Turkish (NFR-4).
6. Role rule: a fixed list of rooms and users (seed) will be added; `book` will find the role and the resource type itself from `ownerId` and `resourceId` (they will not be taken from the client).
7. AI usage log: everyone sends their own log to Muhammed on 30 December; Muhammed merges them and puts them in the submission package.
8. Sprint 3 Review on 30 December; everything ready on 31 December; submission on 1 January 2027. The Sprint 3 end date in Jira/GitHub (3 January) does not change for now.
9. Muhammed writes the final report; he gets input for the sections from the owners of the work.
10. Batuhan arranges the client demo.
11. NFR-3 usability test: a user interface is out of scope; the report will explain how it was verified through the API, and no user interface will be built.
12. The NFR-1 load test will be done with k6 in the test environment.
13. A new card was opened in Sprint 3 for the remaining rows of the traceability table (SRR-38); SRR-27 stays Done.

---

## 4. Sprint 3 plan

### 4.1 Jira items and owners

| Owner | Jira | Item |
|---|---|---|
| Muhammed | SRR-24 | Deployment to the test environment + release tag |
| Muhammed | SRR-42 | This meeting record + risk register + Daily Scrum |
| Muhammed | SRR-44 | Final report |
| Umut | SRR-25 | Rollback rehearsal |
| Umut | SRR-34 | Cancel own reservation (TDD) |
| Umut | SRR-41 | Defect log (everyone writes their own defect, Umut collects them) |
| Batuhan | SRR-32 | Administrator cancels any reservation (TDD, after SRR-34) |
| Batuhan | SRR-40 | Change log + acceptance check + Q15 |
| Batuhan | SRR-35 | 409 + Turkish error messages (TDD) |
| İbrahim | SRR-33 | Seed + connect the role rule to `book` (TDD) |
| İbrahim | SRR-37 | NFR-1 load test |
| İbrahim | SRR-38 | Traceability |
| Şekip Yaman Arslan | SRR-36 | List of free slots (TDD) |
| Şekip Yaman Arslan | SRR-39 | Final update of the diagrams and the SRS |
| Şekip Yaman Arslan | SRR-43 | GitHub Actions version update |

### 4.2 Schedule

| Date | Work |
|---|---|
| 21–23 Dec | Seed / role rule, test environment, cancellation |
| 24–26 Dec | Cancellation, 409, list of free slots merged; administrator work starts |
| 27 Dec | Administrator work and rollback; load test |
| 28 Dec (evening) | Code freeze and `v1.0` tag |
| 29–30 Dec | Documents, report, client demo, Sprint 3 Review |
| 31 Dec | Submission package |

---

## 5. Evidence

- GitHub milestone "Sprint 2 (Dec 7 – Dec 20)": PRs #17–#40 and their review comments
- `docs/tdd-evidence.md`, `docs/tdd/`, Red tags `tdd/SRR-*-red-*`
- `docs/decisions/0002-booking-lock-for-simultaneous-requests.md`
- `docs/meetings/2026-12-08-client-feedback.md`, `docs/meetings/2026-12-15-client-feedback.md`
- `docs/daily-scrum/2026-W50.md`, `docs/daily-scrum/2026-W51.md`
- `docs/risk-register.md` (updated after this meeting)
- GitHub Actions CI and Docker runs on `main`
