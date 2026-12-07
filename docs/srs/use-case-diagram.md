# Use Case Diagram

Jira item: SRR-12 (version 1), SRR-20 (version 2). Owner: Şekip Yaman Arslan.
Sources: requirements table v1 (`docs/requirements/requirements.md`), client interview of 25 November 2026 (`docs/meetings/2026-11-25-client-interview.md`), client feedback and review of 3 December 2026 (`docs/meetings/2026-12-03-client-feedback.md`, `docs/requirements/reviews/2026-12-03-mehmet-balci.md`) and `docs/requirements/open-questions.md`.

The diagram is written in [Mermaid](https://mermaid.js.org/) so that GitHub renders it and it can be reviewed and versioned like code. Mermaid has no native use case notation, so actors are drawn as stick-figure nodes, use cases as rounded (ellipse) nodes and the system boundary as a subgraph.

```mermaid
flowchart LR
    student(["👤 Student"])
    staff(["👤 Academic staff"])
    admin(["👤 Administrator"])

    subgraph SRR["Study Room and Laboratory Reservation System"]
        direction TB
        UC1(("View resources and free intervals for a day"))
        UC3a(("Reserve a study room"))
        UC3b(("Reserve a laboratory"))
        UC4(("Cancel own reservation"))
        UC5(("View all reservations"))
        UC6(("Cancel any reservation"))
        UC7(("Validate reservation rules"))
    end

    student --- UC1
    student --- UC3a
    student --- UC4

    staff --- UC1
    staff --- UC3a
    staff --- UC3b
    staff --- UC4

    admin --- UC3a
    admin -. "open question" .- UC3b
    admin --- UC5
    admin --- UC6

    UC3a -. "«include»" .-> UC7
    UC3b -. "«include»" .-> UC7
```

## Actors

| Actor | Description | Requirements |
|---|---|---|
| Student | Views resources and free intervals, reserves study rooms only, cancels own reservations. | UR-1, UR-2, UR-4, SR-10 |
| Academic staff | Views resources and free intervals, reserves study rooms and laboratories, cancels own reservations. | UR-1, UR-3, UR-4, SR-10 |
| Administrator | Views all reservations, cancels any reservation at any time and creates reservations under the same rules as other users. | UR-5, SR-14, SR-19 |

Security / cleaning staff are affected by usage times but do not use the system (see `docs/stakeholders.md`), so they are not actors.

## Use cases

| ID | Use case | Actors | Requirements | Notes |
|---|---|---|---|---|
| UC1 | View resources and free intervals for a day | Student, Academic staff | UR-1, SR-15, SR-20 | Free intervals between 08:00 and 23:00; the resource list is fixed seed data. |
| UC3a | Reserve a study room | Student, Academic staff, Administrator | UR-2, UR-3, UR-5, SR-16, SR-19 | Always includes UC7. A valid request creates an active reservation immediately (no approval step). |
| UC3b | Reserve a laboratory | Academic staff (Administrator: open question) | UR-3, SR-10, SR-16 | Always includes UC7. A student's request for a laboratory is rejected (SR-10). |
| UC4 | Cancel own reservation | Student, Academic staff | UR-4, SR-12, SR-13 | At least 30 minutes before the start; another user's reservation cannot be cancelled. |
| UC5 | View all reservations | Administrator | UR-5, SR-14 | |
| UC6 | Cancel any reservation | Administrator | UR-5, SR-14 | Not subject to the 30-minute limit. |
| UC7 | Validate reservation rules | (included by UC3a and UC3b) | SR-1–SR-11, SR-17, SR-18; NFR-4 | Start before end; 08:00–23:00 every day; 1–4 hours; full or half hours; not in the past and at most 7 days ahead; no overlap with an active reservation of the same resource (adjacent intervals allowed); at most one winner for simultaneous requests; role may reserve the resource type. A rejected request gets a Turkish message naming the broken rule. |

Change from version 1: Q4 and Q5 are resolved, so "Create reservation" is split into UC3a (study room) and UC3b (laboratory); "View rooms and laboratories" and "View availability" are merged into UC1 to match UR-1; the administrator can now create reservations (SR-19).

## Open point

Whether the administrator may reserve a laboratory is not answered yet: SR-10 lets only academic staff reserve laboratories, while SR-19 lets the administrator create reservations. The dashed line between the administrator and UC3b stays until the client answers (planned for the client session on 8 December 2026); the answer will be recorded in `docs/requirements/open-questions.md` and this diagram updated.
