# Requirement Review — 3 December 2026

- **Date:** 3 December 2026
- **Reviewer(s):** Mehmet Balcı, client role-player (Group 20 student, library / laboratory administrator role)
- **Team participants:** Batuhan Tunç (Product Owner)
- **Requirements version reviewed:** requirements table v1 (`docs/requirements/requirements.md`, commit 56afba0, PR #14)
- **Format:** the Product Owner sent the link to the table and follow-up questions by message; the client reviewed the table and answered by message.

## Checked items

| Check | Result | Notes |
|---|---|---|
| Validity (does it reflect a real need?) | Accepted | The client accepted the table as a whole. |
| Consistency (no conflicts between requirements) | Accepted | The client found the reservation rules correct (SR-1–SR-14). |
| Completeness (exceptions, boundaries, error outcomes) | Issues found | Follow-up questions found five missing rules (issues 2–6); the client answered them. No other missing rule was reported. |
| Realism (feasible in time and technology) | Not discussed with the client | Assessed by the team at Sprint Planning; no rule was found infeasible. |
| Verifiability (can it be tested?) | Accepted | The client reported no requirement that is too vague to test. |
| Comprehensibility | Issue found | UR-7 wording ("rely on a confirmed reservation") was unclear (issue 1). |
| Traceability (source recorded) | Accepted | The laboratory rules (UR-3, SR-10) match the client's answers of 3 December (Q4, Q5). |

## Issues found

| # | Requirement ID | Issue | Severity |
|---|---|---|---|
| 1 | UR-7 | Wording "users shall be able to rely on a confirmed reservation" is unclear. | Minor |
| 2 | SR-2 | Days of operation not stated (weekends, public holidays). | Major |
| 3 | SR-1–SR-4 | Time granularity not stated (can a reservation start at 11:17?). | Major |
| 4 | SR-5 | Boundary of the 7-day advance window not stated. | Minor |
| 5 | UR-5 | Whether the administrator may create reservations, and under which rules, not stated. | Minor |
| 6 | — | Who manages the list of rooms and laboratories not stated. | Minor |

## Decisions

| # | Decision | Affected requirements | Change log entry |
|---|---|---|---|
| 1 | UR-7 reworded: "A user shall never be given a resource for a time that is already reserved by someone else." | UR-7 | — (before baseline) |
| 2 | Reservations every day, including weekends and public holidays (client). | SR-17 (new) | — (before baseline) |
| 3 | Start and end only on full or half hours (client). | SR-18 (new) | — (before baseline) |
| 4 | A reservation exactly 7 days ahead is allowed (client). | SR-5 | — (before baseline) |
| 5 | The administrator may create reservations under the same rules (client). | UR-5, SR-19 (new) | — (before baseline) |
| 6 | A fixed list of resources is enough for the MVP (client). | SR-20 (new) | — (before baseline) |
| 7 | Requirements table v1 accepted by the client with these corrections; client-sourced requirements move from Candidate to Approved. | UR-1–UR-7, SR-1–SR-20, NFR-1–NFR-4 | — (baseline v1; changes are logged from this baseline) |

## Limitations

Realism was not discussed with the client; it was assessed by the team. The client answered the follow-up questions by message.
