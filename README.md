# Study Room and Laboratory Reservation

Software Engineering, Fall 2026 semester project — **Group 21** (Topic 1).

A REST API that lets students and academic staff see available study rooms and reservable laboratories, reserve them without conflicts and cancel their own reservations, while an administrator can view and manage all reservations.

## Product Goal

> Library and laboratory users can see available rooms, reserve a room without conflicts and cancel their own reservations, while an administrator can view and manage all reservations.

Scope, MVP and deferred features: [`docs/scope.md`](docs/scope.md).

## Team and accountabilities

| Member | Accountability | Additional responsibility |
|---|---|---|
| Muhammed Salih Yeşilay | Scrum Master + Developer | Jira & GitHub administration, CI pipeline |
| Batuhan Tunç | Product Owner + Developer | Backlog ordering, client contact, requirements table |
| Şekip Yaman Arslan | Developer | UML models, SRS document |
| Umut Şahin | Developer | Domain rules & tests |
| İbrahim Özel | Developer | Persistence, integration tests, traceability |

Every member is a Developer and contributes requirements work, tests, code and reviews.

Simulated client: Mehmet Balcı, a student from Group 20 acting as the library / laboratory administrator (see `docs/stakeholders.md`).

## Method

Scrum with XP practices (test-driven development, pair programming, continuous integration).

## Sprint calendar

| Sprint | Dates | Review + Retrospective | GitHub milestone |
|---|---|---|---|
| Sprint 1 | 23 Nov – 6 Dec 2026 | 6 Dec | Sprint 1 (Nov 23 – Dec 6) |
| Sprint 2 | 7 – 20 Dec 2026 | 20 Dec | Sprint 2 (Dec 7 – Dec 20) |
| Sprint 3 | 21 Dec 2026 – 3 Jan 2027 | 30 Dec | Sprint 3 (Dec 21 – Jan 3) |

Week 3 progress report: 13 December 2026. Final submission: 1 January 2027 (all deliverables ready by 31 December 2026).

Sprint 1 started with the Sprint Planning meeting on 23 November 2026. Jira and GitHub were set up on 28 November 2026. The work of the first days (the 23 November planning record and the 25 November client interview) is recorded in `docs/meetings/`.

## Technology stack

Java 21, Spring Boot 3, Maven (wrapper included), JUnit 5, Spring Data JPA, PostgreSQL (runtime), H2 (tests), JaCoCo, Spring Boot Actuator, GitHub Actions. Docker and Docker Compose (see [setup guide](docs/setup-guide.md#run-with-docker-compose-api--postgresql)).

## Getting started

Requirements: JDK 21 or newer. Maven is **not** required; use the wrapper.

```bash
./mvnw test        # run unit tests (Windows: mvnw.cmd test)
./mvnw verify      # build, run all tests and create the JaCoCo report (target/site/jacoco/index.html)
./mvnw package     # build the jar in target/
```

Tests use an in-memory H2 database (`test` profile) and need no configuration.

### Environment variables (running the application)

| Variable | Example | Required |
|---|---|---|
| `SRR_DB_URL` | `jdbc:postgresql://localhost:5432/srr` | no (this is the default) |
| `SRR_DB_USERNAME` | `srr_user` | yes |
| `SRR_DB_PASSWORD` | local password | yes |
| `SRR_DDL_AUTO` | `update` | no (default `validate`) |

See `application.yml.example`. Never commit credentials or a `.env` file. Use synthetic data only.

More detail: `docs/setup-guide.md`. Releases and the test environment: [`docs/deployment.md`](docs/deployment.md).

## Working agreements

- **Branch:** `feature|chore|docs/SRR-<id>-<short-name>` · **Commit:** `SRR-<id>: <what changed>`.
- `main` is protected: pull request + 1 approval + green CI check; no direct push; merge commits only.
- Every PR is linked to the current Sprint milestone.
- A review approval must include a comment on behavior, requirements, tests or maintainability.
- TDD: each Red commit is tagged `tdd/SRR-<id>-red-<n>`. No rebase, amend or force push on a branch with an open PR.
- Everything in the repository is written in English.
- Board workflow (Jira): To Do → In Progress (branch created) → In Review (PR opened) → Done (Definition of Done met).

## Definition of Done

An item is **Done** only when all of these hold:

1. Its acceptance criteria are met.
2. Code was written test-first (Red → Green → Refactor), and the Red and Green commits are kept.
3. All automated tests pass locally and in CI (`mvn verify` green).
4. It was merged through a pull request reviewed and approved by another team member (a third member for paired work).
5. The branch name, commits and PR reference the Jira ID.
6. Related documentation is updated (requirements table, traceability, README if needed).
7. No unresolved critical defect prevents the intended use.

Unfinished items are not moved to Done because a deadline arrived.

**Done vs. release ready:** Done means merged into `main`. A version is **release ready** only when it is also tagged (e.g. `v0.1.0`), CI is green on the tagged commit, it is deployed to the test environment and its health check passes (from Sprint 2). Tagging, the test environment and the hourly health check are described in [`docs/deployment.md`](docs/deployment.md).

## Daily Scrum

On working days, each member posts *done / next / blocked* in the team group chat by 22:00. Blocked items are discussed in a short call the next day.

*Why this adaptation:* members have different course and exam schedules, so a fixed daily call is not possible for everyone. A written update every working day still lets the team inspect progress daily and react to blockers within one day. The Scrum Master copies the messages into `docs/daily-scrum/` once a week as evidence.

## Documentation

All project evidence is listed in `docs/evidence-index.md`.
