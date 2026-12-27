# Client Demo and Acceptance Check

## Study Room and Laboratory Reservation System

| Item | Details |
|---|---|
| **Date** | 27 December 2026, started at 19:17 |
| **Format** | Face-to-face meeting |
| **Simulated client (role-player)** | Mehmet Balcı (Group 20 student, in the library / laboratory administrator role) |
| **Team participants** | Batuhan Tunç (Product Owner), Muhammed Salih Yeşilay (Scrum Master), Şekip Yaman Arslan, Umut Şahin, İbrahim Özel |
| **Team** | Group 21 |
| **Sprint** | Sprint 3 (21 December 2026 – 3 January 2027) |
| **Version shown** | v1.0.0 (source of the tag), run on the Product Owner's computer with `./mvnw spring-boot:test-run`, an in-memory H2 database (test dependency) and the synthetic seed data. Docker was not available on this computer, so PostgreSQL was not used in the demo. |

> Client statements in this record are **simulated client statements** from the role-player. They are summarized, not quoted word for word.

## 1. Purpose

Show release v1.0.0 to the client and ask whether the client accepts it (SRR-40).

## 2. Demonstrated scenarios

The API was called step by step in front of the client. All 24 steps gave the expected result.

| # | Scenario | Requirements | Result |
|---|---|---|---|
| 1 | A student sees the free intervals of the study rooms only; academic staff also see the laboratories | UR-1, SR-10, SR-15 | As expected |
| 2 | A student reserves a study room and an academic staff member reserves a laboratory for exactly 4 hours; both are active immediately | UR-2, UR-3, SR-3, SR-16 | As expected |
| 3 | An overlapping request is rejected (409); the adjacent slot is accepted | UR-7, SR-6, SR-7 | As expected |
| 4 | Requests that break a rule are rejected with a Turkish message: laboratory for a student, opening hours, longer than 4 hours, shorter than 1 hour, not on a half hour, more than 7 days ahead, second active reservation | UR-6, SR-2–SR-5, SR-10, SR-18, SR-21, NFR-4 | As expected |
| 5 | A user cannot cancel another user's reservation, cancels their own, and the cancelled slot is reserved again | UR-4, SR-8, SR-12, SR-13 | As expected |
| 6 | Less than 30 minutes before the start the user cannot cancel but the administrator can; the administrator reserves a laboratory and lists all reservations; a student cannot see that list | UR-5, SR-12, SR-14, SR-19 | As expected |

## 3. Acceptance by user requirement

| Requirement | Client answer | Client remark |
|---|---|---|
| UR-1: see reservable resources and their free intervals | Accepted | Past hours of the current day are still listed as free; they could be hidden later (see 4.3) |
| UR-2: a student reserves a study room | Accepted | Immediate confirmation without an approval step is good |
| UR-3: academic staff reserve a laboratory or study room | Accepted | It is right that laboratories are closed to students |
| UR-4: cancel an own reservation until 30 minutes before the start | Accepted | The cancelled slot becomes free at once |
| UR-5: the administrator views, cancels and creates reservations | Accepted | Names instead of id numbers in the list would be better |
| UR-6: a rejected request is explained in Turkish | Accepted | The messages are clear and name the rule |
| UR-7: no double booking | Accepted | The most important rule for the client |

## 4. Client decision and other answers

| # | Question | Client answer | Effect |
|---|---|---|---|
| 1 | Does the client accept this version? | **Yes.** The client accepts v1.0.0 and saw no problem in the demo. | Acceptance check passed. |
| 2 | Is the scope without a graphical user interface and a real login suitable? | **Yes**, for the current scope. | Scope unchanged. |
| 3 | Past hours of the current day are listed as free. Is this a problem? | **No**, because a reservation for a past time is rejected. | No code change; known limitation. |
| 4 | A malformed date in the free-interval request gives an English message. Is this a problem? | **No.** | No code change; known limitation. |
| 5 | The free-interval request for a room id that does not exist shows the whole day as free, although a reservation for it is rejected. Is this a problem? | **No.** | No code change; known limitation. |
| 6 | What did the client like most? | The prevention of double booking. | — |
| 7 | What should come first in a next version? | A user interface. | Idea for future work; not a change request for this release. |

## 5. Follow-up

| # | Action | Owner | Output |
|---|---|---|---|
| 1 | Mention the known limitations (4.3–4.5) and the ideas for a next version in the final report | Muhammed Salih Yeşilay | Final report (SRR-44) |
