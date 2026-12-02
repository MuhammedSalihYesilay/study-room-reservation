# Use Case Diagram

Jira item: SRR-12. Owner: Şekip Yaman Arslan.
Source: client interview of 25 November 2026 (`docs/meetings/2026-11-25-client-interview.md`, sections 2 and 4) and the Sprint 1 Planning record.

The diagram is written in [Mermaid](https://mermaid.js.org/) so that GitHub renders it and it can be reviewed and versioned like code. Mermaid has no native use case notation, so actors are drawn as stick-figure nodes, use cases as rounded (ellipse) nodes and the system boundary as a subgraph.

```mermaid
flowchart LR
    student(["👤 Student"])
    staff(["👤 Academic / lab staff"])
    admin(["👤 Library / lab administrator"])

    subgraph SRR["Study Room and Laboratory Reservation System"]
        direction TB
        UC1(("View rooms and laboratories"))
        UC2(("View availability for a date and time"))
        UC3(("Create reservation"))
        UC4(("Cancel own reservation"))
        UC5(("View all reservations"))
        UC6(("Cancel any reservation"))
        UC7(("Validate reservation rules"))
    end

    student --- UC1
    student --- UC2
    student --- UC3
    student --- UC4

    staff --- UC1
    staff --- UC2
    staff --- UC3
    staff --- UC4

    admin --- UC1
    admin --- UC5
    admin --- UC6

    UC3 -. "«include»" .-> UC7
```

## Actors

| Actor | Description | Source |
|---|---|---|
| Student | Views study rooms, creates reservations for own use and cancels own reservations. | Interview §2 |
| Academic / lab staff | Views laboratories, creates reservations for own use and cancels own reservations. | Interview §2 |
| Library / lab administrator | Views resources and all reservations; cancels any reservation with administrator authority. | Interview §2, §3.3 |

Security / cleaning staff are affected by usage times but do not use the system (see `docs/stakeholders.md`), so they are not actors.

## Use cases

| ID | Use case | Actors | Notes |
|---|---|---|---|
| UC1 | View rooms and laboratories | Student, Academic staff, Administrator | Interview §4 (1) |
| UC2 | View availability for a date and time | Student, Academic staff | Interview §4 (2); free intervals within 08:00–23:00 |
| UC3 | Create reservation | Student, Academic staff | Interview §4 (3); always includes UC7 |
| UC4 | Cancel own reservation | Student, Academic staff | At least 30 minutes before the start (Interview §3.3) |
| UC5 | View all reservations | Administrator | Interview §4 (7) |
| UC6 | Cancel any reservation | Administrator | Not subject to the 30-minute limit (Interview §3.3) |
| UC7 | Validate reservation rules | (included by UC3) | Start before end, opening hours 08:00–23:00, maximum 4 hours, no overlap with an active reservation of the same resource (Interview §3) |

## Open point

Q4 in `docs/requirements/open-questions.md`: whether students may reserve laboratories or only study rooms. The diagram links students to the general "Create reservation" use case; if the client restricts students to study rooms, UC3 gets a constraint note and the diagram is updated.
