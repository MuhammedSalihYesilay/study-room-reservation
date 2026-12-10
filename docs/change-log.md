# Requirements Change Log

Maintained from the first requirements baseline. At least two meaningful changes are required, including one that affects an already implemented rule (the instructor's change challenge may count).

| Request ID | Date | Requester | Reason | Affected requirements | Impact (requirements, tests, code, design) | Decision | Implementation status | Links (Jira, PR) |
|---|---|---|---|---|---|---|---|---|
| CR-1 | 2026-12-08 | Client (Mehmet Balcı, role-player) via Product Owner | Gap found at the Sprint 1 Review: SR-10 did not say whether the administrator may reserve laboratories, while SR-19 lets the administrator create reservations. The client answered yes (Q13). | SR-10, SR-19 (version 1 → 2) | Requirements: SR-10 and SR-19 wording. Tests: SRR-16 and SRR-19 must cover an administrator reserving a laboratory. Code: none yet (both rules not implemented). Design: use case / class diagrams (SRR-20). | Accepted | Requirements updated; implementation in SRR-16 and SRR-19 (Sprint 2) | Jira SRR-19, SRR-16, SRR-20 |
