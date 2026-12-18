# 0002 — One application lock for simultaneous booking requests

- **Date:** 2026-12-18
- **Status:** Accepted
- **Deciders:** İbrahim Özel, Batuhan Tunç (SRR-21 pair, TDD cycle 12)

## Context

SR-9 (scenario SC-2, client feedback 2026-12-15: the first request gets the slot) requires that two simultaneous requests for the same resource and an overlapping slot create at most one active reservation. `ReservationService.book` read the active reservations, ran the rules and then saved. The read and the insert were not atomic, so in `ReservationConcurrencyTest` both requests passed the overlap check and two rows were stored (Red `tdd/SRR-21-red-1`).

There is no `Resource` table yet (resources are stored as ids), so there is no row to lock with `SELECT ... FOR UPDATE` when a slot is still empty. Tests run on H2 and production runs on PostgreSQL. `compose.yaml` runs one application container.

## Decision

`ReservationService.book` takes **one `ReentrantLock` for all bookings** and runs the checks and the insert in a `TransactionTemplate` **inside** the lock, so the commit happens before the lock is released. `@Transactional` is not used on `book`: with it the commit would happen after the lock is released and the second request could still miss the first row.

## Alternatives considered

- **One lock per resource:** more parallel, but it does not cover SR-21 (one active reservation per user), whose check reads the same user's reservations across all resources; two simultaneous requests of the same user for two different rooms could both pass. It also needs a lock map that grows with the number of resources.
- **Database row lock (`SELECT ... FOR UPDATE`):** works across several application instances, but needs a row per resource (a `Resource` table and seed data), which does not exist yet.
- **`SERIALIZABLE` isolation:** H2 and PostgreSQL handle conflicting inserts differently, so a test on H2 would not prove the behavior on PostgreSQL; PostgreSQL would also need a retry on serialization failures.

## Consequences / trade-offs

- All bookings run one after another, also for different resources. A booking is a few short queries and one insert, so the wait should stay small; NFR-1 (50 simultaneous users, 2 seconds at the 95th percentile) is not measured yet and its load test will check this.
- The lock works within **one application instance only**. If more than one instance is run (for example several app containers behind a load balancer), this decision must be replaced by a database lock (a `Resource` row locked with `SELECT ... FOR UPDATE`, or a database constraint).
- Cancellation (not implemented yet) does not need this lock: it only releases a slot, so it cannot create a double booking.
