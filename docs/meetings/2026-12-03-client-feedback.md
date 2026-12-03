# Client Feedback Session

## Study Room and Laboratory Reservation System

| Item | Details |
|---|---|
| **Date** | 3 December 2026 |
| **Simulated client (role-player)** | Mehmet Balcı (Group 20 student, in the library / laboratory administrator role) |
| **Team participant** | Batuhan Tunç (Product Owner) |
| **Team** | Group 21 |
| **Sprint** | Sprint 1 (23 November – 6 December 2026) |

> Client statements in this record are **simulated client statements** from the role-player. The proposed values in section 4 were suggested by the Product Owner and confirmed by the client; they are recorded as client-confirmed values.

## 1. Purpose

- Resolve open question Q4 (can students reserve laboratories?).
- Confirm the decisions that the 25 November record marked as team decisions.
- Confirm the rule values from the 25 November interview.
- Agree on measurable non-functional requirements for requirements table v1.
- Agree on a weekly feedback arrangement.

## 2. Q4: laboratory access by role

- **Laboratories are reserved by academic staff only.** Students reserve study rooms.
- This resolves the ambiguity in the 25 November record, which listed study rooms for students and laboratories for academic staff but also said all users follow the same rules: the rules are the same, the resources each role can reserve are different.

## 3. Rules confirmed

| Topic | Client answer |
|---|---|
| Students and academic staff follow the same duration and cancellation rules | Confirmed (previously a team decision) |
| Standard laboratory reservations need a separate approval step | No; an available laboratory is reserved directly |
| Opening hours 08:00–23:00; requests outside this window are rejected | Confirmed |
| Exactly 4 hours accepted; longer than 4 hours rejected | Confirmed |
| User cancellation at least 30 minutes before the start; administrator may cancel at any time | Confirmed |
| Overlapping reservations for the same resource rejected; adjacent intervals (e.g. 10:00–11:00 and 11:00–12:00) accepted | Confirmed |
| Two simultaneous requests for the same resource and slot: only one is accepted | Confirmed |

## 4. New values

| Topic | Client answer |
|---|---|
| Minimum reservation duration | 1 hour |
| How far in advance a reservation can be made | Up to 1 week |
| Response time | A reservation request is answered within 2 seconds while 50 users send requests at the same time |
| Availability | The system is available between 08:00 and 23:00 |
| Usability | A first-time student can make a reservation without help within 2 minutes |
| Error messages | A rejected request states the reason clearly; messages are in **Turkish** |

## 5. Weekly feedback arrangement

- Weekly feedback on **Tuesdays**, arranged during the day or one day before by message.

## 6. Decisions and follow-up

| # | Decision / action | Owner | Output |
|---|---|---|---|
| 1 | Q4 resolved: laboratories for academic staff only | Batuhan Tunç | `docs/requirements/open-questions.md`, requirements table v1 |
| 2 | Same rules for both roles and no approval step recorded as client-confirmed | Batuhan Tunç | Requirements table v1 |
| 3 | New values (1-hour minimum, 1-week advance window, NFR thresholds) added as candidates | Batuhan Tunç | Requirements table v1 |
| 4 | Requirements table v1 sent to the client for review; the client agreed to review it | Batuhan Tunç | `docs/requirements/reviews/` |
| 5 | Weekly Tuesday feedback slot recorded | Batuhan Tunç | `docs/stakeholders.md` (SRR-4) |

## 7. Items not discussed

- Whether academic staff may also reserve study rooms (Q5) and whether a reservation may start in the past (A1). Both were decided afterwards by the Product Owner and will be confirmed by the client in the table v1 review.
