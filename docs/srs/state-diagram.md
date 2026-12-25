# State Diagram: Reservation

Jira item: SRR-20 (version 1), SRR-39 (final version). Owner: Şekip Yaman Arslan.
Sources: requirements table v1 (`docs/requirements/requirements.md`), class diagram (`ReservationStatus`: `ACTIVE`, `CANCELLED`) and sequence diagrams SD-1 and SD-2 (`docs/srs/sequence-diagrams.md`). The status is `ReservationEntity.status` in the code; `ReservationEntity.cancel()` is the only transition after creation.

A reservation request either becomes an active reservation immediately (there is no approval step, SR-16) or is rejected, in which case no reservation exists. An active reservation can only be cancelled; a cancelled reservation does not block its time slot.

```mermaid
stateDiagram-v2
    direction LR

    state check <<choice>>

    [*] --> check : Reservation request
    check --> [*] : [a rule is broken, the slot overlaps or the user has an unfinished reservation] rejected, no reservation is created
    check --> Active : [all rules hold and no overlap] created immediately

    Active --> Active : owner cancels less than 30 min before start / rejected
    Active --> Active : another user tries to cancel / rejected
    Active --> Cancelled : owner cancels at least 30 min before start
    Active --> Cancelled : administrator cancels (any time)

    Cancelled --> Cancelled : anyone cancels again / rejected
    Cancelled --> [*]

    note right of Active
        Blocks overlapping requests for the same resource
    end note
    note right of Cancelled
        Slot is free again
    end note
```

## States and transitions

| From | Event [guard] | To | Requirements |
|---|---|---|---|
| (request) | Reservation request [a rule is broken: SR-1–SR-5, SR-10, SR-18, or the user or resource does not exist] | none (no reservation is created; 400) | SR-1–SR-5, SR-10, SR-18, NFR-4 |
| (request) | Reservation request [the user has an active reservation that has not ended, also the administrator] | none (400) | SR-21 (Q15) |
| (request) | Reservation request [slot overlaps an active reservation of the same resource, or another simultaneous request won] | none (no reservation is created; 409) | SR-6, SR-9 |
| (request) | Reservation request [all rules hold, no overlap] | Active | SR-16, SR-7, SR-17, SR-19 |
| Active | Owner cancels [at least 30 minutes before the start] | Cancelled | UR-4, SR-12 |
| Active | Owner cancels [less than 30 minutes before the start] | Active (rejected) | SR-12 |
| Active | Another regular user cancels | Active (rejected) | SR-13 |
| Active | Administrator cancels [any time] | Cancelled | UR-5, SR-14 |
| Cancelled | Anyone cancels again | Cancelled (rejected, 400) | API design (SRR-34) |
| Cancelled | — | (final) | SR-8: does not block new reservations or the free intervals |

## Notes

- Requirements table v1 defines no separate state for a reservation whose end time has passed; it stays `Active`. It no longer blocks the same user (SR-21 counts only reservations that have not ended) and it does not block a new request for a later time, because requests in the past are rejected (SR-5). No requirement asks for a "completed" state, so none was added.
- A request to cancel a reservation that does not exist is rejected with 400; a cancelled reservation cannot be cancelled again (SRR-34). These were open points in version 1 and were decided in the REST API design.

## Change history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-07 | Reservation lifecycle (SRR-20). |
| 2 | 2026-12-25 | Final version (SRR-39): SR-21 and 409 in the request transitions, "cancel again" transition, open points closed. |
