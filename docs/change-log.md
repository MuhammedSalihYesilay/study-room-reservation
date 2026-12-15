# Requirements Change Log

Maintained from the first requirements baseline. At least two meaningful changes are required, including one that affects an already implemented rule (the instructor's change challenge may count).

| Request ID | Date | Requester | Reason | Affected requirements | Impact (requirements, tests, code, design) | Decision | Implementation status | Links (Jira, PR) |
|---|---|---|---|---|---|---|---|---|
| CR-2 | 2026-12-15 | Client (Mehmet Balcı, role-player) via Product Owner | Asked during SRR-7 whether a user may hold two resources at the same time (Q14). The client answered that a user cannot make a second reservation until the first one has ended. | SR-21 (new) | Requirements: new SR-21. Tests: new TDD cycle for SR-21. Code: a check in the booking flow (`ReservationService.book`, SRR-7) that looks up the user's active reservations. Design: failure path in SD-1 (SRR-20). | Accepted | Requirements updated; implementation in SRR-31 | Jira SRR-30, SRR-31 |
