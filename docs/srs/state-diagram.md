# State Diagram: Reservation

Jira item: SRR-20. Owner: Şekip Yaman Arslan.
Sources: requirements table v1 (`docs/requirements/requirements.md`), class diagram (`ReservationStatus`: `ACTIVE`, `CANCELLED`) and sequence diagrams SD-1 and SD-2 (`docs/srs/sequence-diagrams.md`).

A reservation request either becomes an active reservation immediately (there is no approval step, SR-16) or is rejected, in which case no reservation exists. An active reservation can only be cancelled; a cancelled reservation does not block its time slot.

```mermaid
stateDiagram-v2
    direction LR

    state check <<choice>>

    [*] --> check : Reservation request
    check --> [*] : [a rule is broken or the slot overlaps] rejected, no reservation is created
    check --> Active : [all rules hold and no overlap] created immediately

    Active --> Active : owner cancels less than 30 min before start / rejected
    Active --> Active : another user tries to cancel / rejected
    Active --> Cancelled : owner cancels at least 30 min before start
    Active --> Cancelled : administrator cancels (any time)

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
| (request) | Reservation request [a rule is broken: SR-1–SR-5, SR-10, SR-18] | none (no reservation is created) | SR-1–SR-5, SR-10, SR-18, NFR-4 |
| (request) | Reservation request [slot overlaps an active reservation of the same resource, or another simultaneous request won] | none (no reservation is created) | SR-6, SR-9 |
| (request) | Reservation request [all rules hold, no overlap] | Active | SR-16, SR-7, SR-17, SR-19 |
| Active | Owner cancels [at least 30 minutes before the start] | Cancelled | UR-4, SR-12 |
| Active | Owner cancels [less than 30 minutes before the start] | Active (rejected) | SR-12 |
| Active | Another regular user cancels | Active (rejected) | SR-13 |
| Active | Administrator cancels [any time] | Cancelled | UR-5, SR-14 |
| Cancelled | — | (final) | SR-8: does not block new reservations |

## Open points

- Requirements table v1 defines no separate state for a reservation whose end time has passed; it stays `Active` in this model. If a "completed" state is needed (for example for listing), it is added as a requirement first.
- Cancelling an already cancelled reservation is not specified; it is left to the REST API design (SRR-11).
