# Pairing Log

Representative pair programming sessions. Each entry must link to the work it produced.

| Date | Participants (driver / navigator) | Jira item | Duration | What was done (commits / PR) | What was learned |
|---|---|---|---|---|---|
| 2026-12-18 | İbrahim Özel (driver, Green) / Batuhan Tunç (navigator; Red written before the call) | SRR-21 | 40 min (phone call, 20:05) | Red b7e7211 (tag tdd/SRR-21-red-1), Green 3d286e9, cycle 12 and decision 0002 (2a350bc, 8cb4701), PR #40 | A check-then-insert in one transaction is not atomic under concurrent requests; the lock must cover the commit, so @Transactional was replaced by TransactionTemplate inside the lock. One lock for all bookings also protects SR-21; it works for one app instance only (decision 0002). |
