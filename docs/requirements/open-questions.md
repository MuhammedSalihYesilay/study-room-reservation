# Open Questions and Assumptions

Questions raised during elicitation. When the client cannot answer, the question stays open and any working assumption is recorded here instead of being presented as a client statement.

| ID | Question | Raised | Owner | Status | Answer / assumption | Source |
|---|---|---|---|---|---|---|
| Q1 | What are the opening hours? | 2026-11-23 (Sprint Planning) | Batuhan | Resolved | 08:00–23:00; a reservation cannot start before 08:00 or end after 23:00 | Client interview 2026-11-25 (simulated client statement) |
| Q2 | What is the maximum reservation duration? | 2026-11-23 (Sprint Planning) | Batuhan | Resolved | 4 hours; exactly 4 hours is allowed | Client interview 2026-11-25 (simulated client statement) |
| Q3 | Until when can a user cancel their own reservation? | 2026-11-23 (Sprint Planning) | Batuhan | Resolved | At least 30 minutes before the start; the administrator may cancel at any time | Client interview 2026-11-25 (simulated client statement) |
| Q4 | Can students reserve laboratories, or only study rooms? The interview record lists study rooms for students and laboratories for academic staff, but also says all users follow the same rules. | 2026-12-01 (team analysis of the interview record) | Batuhan | Resolved | Laboratories are reserved by academic staff only; students reserve study rooms. The rules are the same for both roles; only the reservable resources differ. | Client feedback 2026-12-03 (simulated client statement) |
| Q5 | May academic staff also reserve study rooms? | 2026-12-03 (client feedback) | Batuhan | Resolved | Yes: academic staff may reserve study rooms and laboratories; students reserve study rooms only. | Client feedback 2026-12-03 (simulated client statement) |
| Q6 | What is the minimum reservation duration? | 2026-12-03 (client feedback) | Batuhan | Resolved | 1 hour; exactly 1 hour is allowed | Client feedback 2026-12-03 (simulated client statement) |
| Q7 | How far in advance can a reservation be made? | 2026-12-03 (client feedback) | Batuhan | Resolved | Up to 1 week (7 days) ahead | Client feedback 2026-12-03 (simulated client statement) |
| A1 | Can a reservation start in the past? | 2026-12-03 (client feedback) | Batuhan | Resolved | No: a reservation cannot start in the past. | Client feedback 2026-12-03 (simulated client statement) |
| Q8 | On which days can resources be reserved? | 2026-12-03 (table v1 review) | Batuhan | Resolved | Every day, including weekends and public holidays | Client review 2026-12-03 (simulated client statement, by message) |
| Q9 | Can a reservation start or end at any minute? | 2026-12-03 (table v1 review) | Batuhan | Resolved | No: only on full or half hours (e.g. 11:00, 11:30) | Client review 2026-12-03 (simulated client statement, by message) |
| Q10 | Is a reservation exactly 7 days ahead allowed? | 2026-12-03 (table v1 review) | Batuhan | Resolved | Yes | Client review 2026-12-03 (simulated client statement, by message) |
| Q11 | May the administrator create reservations, and under which rules? | 2026-12-03 (table v1 review) | Batuhan | Resolved | Yes, under the same rules as other users | Client review 2026-12-03 (simulated client statement, by message) |
| Q12 | Who manages the list of rooms and laboratories? | 2026-12-03 (table v1 review) | Batuhan | Resolved | A fixed list is enough for the MVP | Client review 2026-12-03 (simulated client statement, by message) |
| Q13 | May the administrator reserve laboratories? (gap between SR-10 and SR-19) | 2026-12-06 (Sprint 1 Review) | Batuhan | Resolved | Yes; the administrator may reserve study rooms and laboratories under the same rules | Client feedback 2026-12-08 (simulated client statement) |
| Q14 | May the same user hold reservations for two different resources at the same time? | 2026-12-15 (SRR-7 pair work) | Batuhan | Resolved | No; a user cannot make a second reservation until their first reservation has ended (SR-21) | Client feedback 2026-12-15 (simulated client statement) |
| Q15 | Does SR-21 (one active reservation at a time) also apply to the administrator, who books on behalf of the library or laboratory? | 2026-12-15 (recording CR-2) | Batuhan | Resolved | Yes; the administrator may also hold only one active reservation at a time (SR-21 unchanged) | Client feedback 2026-12-22 (simulated client statement) |
