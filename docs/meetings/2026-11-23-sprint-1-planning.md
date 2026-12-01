# Sprint 1 Planning: Team Decisions

| | |
|---|---|
| **Date** | 23 November 2026 |
| **Format** | Online group call. The proposal prepared by Muhammed Salih Yeşilay was discussed and approved by every member during the call. |
| **Participants** | Muhammed Salih Yeşilay, Batuhan Tunç, Şekip Yaman Arslan, Umut Şahin, İbrahim Özel |
| **Project** | Group 21: Study Room and Laboratory Reservation (Topic 1) |

---

## 1. Method

- **Primary method: Scrum.** The topic has clear rules (overlap, opening hours, duration limit, cancellation authority), which fit an incremental, sprint-based delivery with regular review.
- **XP practices used inside Scrum:** test-driven development, pair programming for difficult rules, continuous integration.

## 2. Accountabilities

| Member | Accountability | Additional responsibility |
|---|---|---|
| Muhammed Salih Yeşilay | Scrum Master + Developer | Jira & GitHub administration, CI pipeline |
| Batuhan Tunç | Product Owner + Developer | Backlog ordering, client (role-player) contact, requirements table owner |
| Şekip Yaman Arslan | Developer | UML models, SRS document |
| Umut Şahin | Developer | Domain rules & tests |
| İbrahim Özel | Developer | Persistence, integration tests |

Every member is a Developer. Holding the Scrum Master or Product Owner role does not exempt anyone from requirements work, tests, code or reviews. If roles rotate, the change will be announced and recorded here.

## 3. Sprint calendar

| Sprint | Dates | Focus | Planning | Review + Retrospective |
|---|---|---|---|---|
| Sprint 1 | 23 Nov – 6 Dec 2026 | Setup, initial requirements, first TDD cycles, basic CI, first working increment | 23 Nov (this meeting) | 6 Dec, online call |
| Sprint 2 | 7 – 20 Dec 2026 | Integrated increment, requirement change, regression tests, first test deployment | 7 Dec | 20 Dec, online call |
| Sprint 3 | 21 Dec 2026 – 3 Jan 2027 | Acceptance checks, release, deployment/recovery evidence, final demo | 21 Dec | 3 Jan, online call |

Each Sprint lasts 14 days (three consecutive two-week Sprints within the six-week project window). The week 2 checkpoint is on **6 December 2026** and the week 3 progress report is due on **13 December 2026**. The instructor's final submission deadline is **1 January 2027**; all deliverables must be ready by **31 December 2026**.

Sprint 1 started with this Sprint Planning on 23 November; Jira and GitHub were set up on 28 November; the work of the first days (the 23 November planning record and the 25 November client interview) is recorded in the documents. Initial setup is part of Sprint 1; there is no separate setup week or Sprint 0.

## 4. Application type and stack

- **Application type:** REST API (Spring Boot). It makes test deployment, a health check and rollback straightforward to demonstrate. A UI is optional and deferred.
- **Stack:** Java 21, Spring Boot, Maven, JUnit 5, Spring Data JPA, PostgreSQL (H2 for tests), JaCoCo for coverage.
- **CI:** GitHub Actions (pipeline as code in `.github/workflows/`), runs `mvn verify` on every push to any branch and on every PR, so Red commits on feature branches also have a CI run.
- **Packaging / deployment:** Docker image + Docker Compose (application + database), versioned with release tags. Planned for Sprint 2.
- **Tool integration:** Jira (work items) ↔ GitHub (branches, commits, PRs referencing Jira IDs) ↔ GitHub Actions (checks on every push and PR). A tool integration table is kept in `docs/toolchain.md`.

## 5. Client and stakeholders

- **Client (simulated):** University library and laboratory administrator. A role-player will be named by the Product Owner and recorded in `docs/stakeholders.md`. The role-player should preferably be someone outside the team. Simulated statements will be labelled as such.
- **Stakeholder roles:**

| Role | Relation to the system | Goal | Possible conflict | Decision authority | Contact |
|---|---|---|---|---|---|
| Student | Uses the system to reserve and cancel rooms | Find and reserve a free room quickly | Wants long bookings; conflicts with maximum duration and fair use | None over rules; owns own reservations | Through the Product Owner |
| Academic / lab staff | Uses the system to reserve laboratories | Reserve labs for sessions reliably | Competes with students for the same resources | None over rules; owns own reservations | Through the Product Owner |
| Library / lab administrator | Operates the system, manages all reservations (client) | Fair use, no double booking, simple management | Strict rules vs. user flexibility | Final say on rules (opening hours, duration, cancellation) | Weekly feedback slot with the Product Owner |
| Security / cleaning staff | Affected by room usage times without using the system | Rooms empty outside opening hours | Late bookings would delay closing and cleaning | None; represented by the administrator | Represented by the administrator |

Independent requirement reviewer: course instructor (to be confirmed with the instructor by e-mail).

- Elicitation techniques: client interview and document analysis of library/lab usage rules.
- Exact rule values (opening hours, maximum duration, cancellation rules) will come from the client interview. Until then, assumptions are logged as unresolved questions, not as requirements.

## 6. MVP scope

- **Core capabilities:** (1) list rooms and their availability, (2) create a reservation with overlap, opening hours and maximum duration checks, (3) cancel own reservation, (4) administrator view and cancellation of any reservation, (5) consistent handling of two simultaneous requests for the same slot.
- **Deferred:** external calendar integration, recurring bookings, e-mail notifications, real university login (users are simulated).
- **Out of scope:** payments, physical door/access control.

## 7. Product Goal

> Library and laboratory users can see available rooms, reserve a room without conflicts and cancel their own reservations, while an administrator can view and manage all reservations.

## 8. Sprint 1 Goal

> Set up a shared, automatically tested Java project and deliver a first working reservation flow: a user can create a reservation that is rejected when it overlaps an existing one or falls outside opening hours.

## 9. Sprint 1 Backlog

Jira keys will match the issues created in Jira. Issues are created in this order so that the keys match.

| Key | Item | Owner |
|---|---|---|
| SRR-1 | Maven/Spring Boot skeleton + GitHub Actions CI | Muhammed |
| SRR-2 | Branch protection on `main` (PR, 1 approval, green CI) | Muhammed |
| SRR-3 | Client role-player interview + requirements table v1 | Batuhan |
| SRR-4 | Stakeholders, scope, MVP and deferred features document | Batuhan |
| SRR-5 | Risk register v1 | Muhammed |
| SRR-6 | Reject reservation outside opening hours (TDD) | Umut |
| SRR-7 | Reject overlapping reservations, allow adjacent intervals (TDD, pair) | Umut + İbrahim |
| SRR-8 | Reject invalid duration / maximum duration exceeded (TDD) | Batuhan |
| SRR-9 | Reject reservation with start time not before end time (TDD) | Şekip |
| SRR-10 | Reservation persistence + first integration test (TDD) | İbrahim |
| SRR-11 | Create reservation API endpoint with validation errors (TDD) | Muhammed |
| SRR-12 | Use case diagram, class diagram and SRS skeleton | Şekip |

Every member owns at least one TDD item in Sprint 1.

### Product Backlog for later Sprints (initial order, refined by the Product Owner)

| Order | Item |
|---|---|
| 1 | List rooms and their availability for a given day |
| 2 | Cancel own reservation (only the owner or an administrator may cancel) |
| 3 | A cancelled reservation no longer blocks its time slot |
| 4 | Administrator view of all reservations and cancellation of any reservation |
| 5 | Consistent handling of two simultaneous requests for the same slot |
| 6 | Instructor change challenge (to be added when issued) |
| 7 | Docker image, Docker Compose, test deployment, health check and rollback |

Jira keys for these items are assigned when they are created (SRR-13 onwards).

## 10. Definition of Done

A work item is **Done** only when **all** of the following hold:

1. Its acceptance criteria are met.
2. Code was written test-first (Red → Green → Refactor), and the Red and Green commits are kept.
3. All automated tests pass locally and in CI (`mvn verify` green).
4. The change was merged through a pull request reviewed and approved by **another** team member. For paired work, the reviewer is a third member who did not pair on it.
5. The branch name, commits and PR reference the Jira ID (e.g. `SRR-12`).
6. Related documentation is updated (requirements table, traceability, README if needed).
7. No unresolved critical defect prevents the intended use.

Unfinished items are **not** moved to Done because a deadline arrived. They are recorded with remaining risks.

**Done vs. release ready.** Done means the item is merged into `main`. A version is **release ready** only when, in addition, it is tagged (e.g. `v0.1.0`), CI is green on the tagged commit, it has been deployed to the test environment and its health check passes. Release readiness applies from Sprint 2, when deployment is introduced.

## 11. Working agreements

- **Branch:** `feature/SRR-<id>-<short-name>`. **Commit:** `SRR-<id>: <what changed>`.
- `main` is protected: PR + 1 approval + green CI check, no direct push, no squash merge.
- **Daily Scrum:** on working days, each member posts *done / next / blocked* in the team's group chat by 22:00. Blocked items are discussed in a short call the next day. *(A weekly status message alone is not a Daily Scrum, per the guide.)*
  - *Why this adaptation:* members have different course and exam schedules, so a fixed daily call is not possible for everyone. A written update every working day still lets the team inspect progress daily and react to blockers within one day.
  - The Scrum Master copies the messages into `docs/daily-scrum/` once a week as evidence.
- All documents, requirements, Jira items and commit messages are written in **English**.
- Only synthetic data. No credentials in the repository.
- AI assistance is recorded in `docs/ai-usage-log.md`, with links to the related PRs or commits.
- Red failure output is kept for each documented TDD cycle (CI run link or saved output in `docs/tdd/`).
- Pairing sessions are logged in `docs/pairing-log.md` (date, participants, Jira item, what was learned).
- From the first requirements baseline, changes are logged in `docs/change-log.md`; defects in `docs/defect-log.md`.
- Requirement reviews (with the client role-player or the instructor) are recorded in `docs/requirements/reviews/`; requirement-to-test links in `docs/requirements/traceability.md`.
- Important technical decisions are recorded in `docs/decisions/`.
- The Product Owner collects client feedback about once a week and records date, participants, findings and decisions.
- **Board workflow:** To Do → In Progress → In Review → Done.
  - An item enters *In Progress* when its owner starts work and has a branch.
  - An item enters *In Review* when its PR is opened.
  - An item enters *Done* only when it meets the Definition of Done.
- **Reviews:** A reviewer comments on behavior, requirements, tests or maintainability before approving. An approval with no comment is not accepted.
- **TDD evidence:** Each Red commit is tagged `tdd/SRR-<id>-red-<n>` (n = 1, 2, … for multiple cycles in one item). No rebase, amend or force push on a branch with an open PR.

## 12. Initial risks

| Risk | Owner | Likelihood | Impact | Mitigation |
|---|---|---|---|---|
| Sprint 3 overlaps New Year and exam period | Muhammed | High | High | Finish deployment and rollback in Sprint 2; Sprint 3 for acceptance and polish only |
| Client role-player not available weekly | Batuhan | Medium | Medium | Fixed weekly slot; unanswered questions logged as assumptions |
| Team unfamiliar with Docker / CI | Muhammed | Medium | Medium | Basic pipeline in week 1; shared setup guide |
| Unbalanced contribution | Muhammed | Medium | High | Every member owns TDD, review and requirement items each Sprint |
| Simultaneous-request rule harder than expected | Umut | Medium | Medium | Pair programming; integration test against the database |

## 13. Open items

| Item | Owner | Due |
|---|---|---|
| Set up Jira, create Sprint 1 issues (Section 9) | Muhammed | 28 Nov |
| Send remaining GitHub usernames; accept GitHub & Jira invites | Each member | 28 Nov |
| Name the client role-player, fix weekly feedback slot | Batuhan | 30 Nov |
| Maven skeleton + CI pipeline + branch protection (PR) | Muhammed | 30 Nov |
| Ask the instructor to confirm the independent requirement review | Muhammed | 30 Nov |
| Client interview + requirements table v1 | Batuhan | 2 Dec |
| Risk register v1 and stakeholder document | Muhammed, Batuhan | 4 Dec |
| First TDD cycle per member | Every member | 6 Dec |
| Sprint 1 Review + Retrospective | Whole team | 6 Dec |
