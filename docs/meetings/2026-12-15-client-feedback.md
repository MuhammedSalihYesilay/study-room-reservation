# Client Feedback Session — Weekly (Tuesday)

## Study Room and Laboratory Reservation System

| Item | Details |
|---|---|
| **Date** | 15 December 2026 |
| **Format** | Face-to-face meeting |
| **Simulated client (role-player)** | Mehmet Balcı (Group 20 student, in the library / laboratory administrator role) |
| **Team participant** | Batuhan Tunç (Product Owner) |
| **Team** | Group 21 |
| **Sprint** | Sprint 2 (7 – 20 December 2026) |

> Client statements in this record are **simulated client statements** from the role-player.

## 1. Purpose

Second weekly feedback session. Questions from Sprint 2 work: SRR-7 (overlapping reservations, pair work of 15 December), SRR-21 (simultaneous requests) and SRR-19 (administrator reservations).

## 2. Findings

| # | Question | Client answer | Effect |
|---|---|---|---|
| 1 | Two users request the same slot at the same time: who gets it? | **The first request gets the slot.** | Confirms SR-9 and scenario SC-2 (SRR-21); no change. |
| 2 | Are the minimum and maximum durations still 1 hour and 4 hours? | **Yes:** at least 1 hour, at most 4 hours. | Confirms SR-3 and SR-4; no change. |
| 3 | May the same user reserve two different resources at the same time? (Q14) | **No, and more:** a user cannot make a second reservation until their first reservation has ended. | New rule SR-21, change request CR-2. |
| 4 | May the administrator reserve laboratories and study rooms, and may an administrator reservation replace someone else's? | **The administrator may reserve study rooms and laboratories, but cannot overwrite another user's reservation.** | Confirms SR-10 v2 and SR-19; the overlap rule (SR-6) also applies to the administrator. |
| 5 | Does a study room or laboratory reservation need someone's approval? | **No.** A valid reservation is final without approval. | Confirms SR-16; no change. |

## 3. Decisions and follow-up

| # | Decision / action | Owner | Output |
|---|---|---|---|
| 1 | New requirement SR-21: a user with an active reservation that has not ended cannot make another reservation | Batuhan Tunç | `docs/requirements/requirements.md`, CR-2 in `docs/change-log.md` |
| 2 | Q14 recorded as resolved; Q15 (does SR-21 apply to the administrator?) recorded as open | Batuhan Tunç | `docs/requirements/open-questions.md` |
| 3 | New Jira item for SR-21 (TDD), after SRR-7 (`ReservationService.book`) is merged | Batuhan Tunç | Jira SRR-31 |
| 4 | SRR-7 and SRR-21 pairs informed of answers 1 and 3 | Batuhan Tunç | Team group message |
