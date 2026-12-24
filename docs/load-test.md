# Load Test (NFR-1)

Jira: SRR-37. Requirement NFR-1 (`docs/requirements/requirements.md`): *with 50 simulated users sending reservation requests at the same time, the system shall answer each create-reservation request within 2 seconds (95th percentile). Conditions: test deployment, database with at least 100 existing reservations.*

## How it runs

The test environment is Docker Compose on a GitHub-hosted runner (see `docs/deployment.md`), so the load test runs in its own workflow, `.github/workflows/load-test.yml`. It is started by hand (**Actions → Load test (NFR-1) → Run workflow**) with a release tag. It also runs with `v0.2.0` in a pull request that changes the load test, because GitHub can start a workflow by hand only after it is on `main`. The tag must contain SRR-33 (seeded rooms and users), so `v0.1.0` cannot be used.

| Step | What happens |
|---|---|
| 1. Deploy | `scripts/test-env-deploy.sh` with `SRR_KEEP_UP=true`: the released image starts with PostgreSQL and the health check must report UP. The environment keeps running for the next steps. |
| 2. Load data | `load-test/seed-load-data.sql`: 50 study rooms (1001–1050), 999 load-test students (10001–10999), 100 owners (20001–20100) and **100 existing active reservations** (tomorrow 08:00–12:00). All data is synthetic. |
| 3. k6 | `load-test/create-reservations.js` with the `grafana/k6` Docker image: **50 virtual users at the same time, 10 requests each** (500 `POST /api/reservations`). Each request uses its own user (SR-21) and each virtual user books its own room, the day after tomorrow and the day after that, so every request goes through the whole booking flow and should be accepted. |
| 4. Result | The job summary shows p(95), p(90), median and maximum response time, the number of requests and checks. The k6 summary (`summary.json`) is kept as a workflow artifact. |
| 5. Stop | `docker compose down -v`, also when a step fails. |

## Pass criterion

- k6 threshold `http_req_duration{name:create-reservation}: p(95) < 2000 ms`, so the run is red when NFR-1 is not met.
- Every request must return 201 (`checks: rate == 1.0`); a rejected request (400, or 409 for an occupied slot since SRR-35) means the test data is wrong, not that the system is slow.

## Notes

- The booking lock (decision 0002) handles one booking at a time, so 50 simultaneous requests wait for each other. This is the behavior NFR-1 measures.
- The runner is shared hardware, so response times vary between runs. The result of each run is recorded with its run link.

## Results

| Date | Tag | Run | Requests | p(95) | Result |
|---|---|---|---|---|---|
| 2026-12-24 | v0.2.0 | [51620231005](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51620231005) | 500 (all 201) | 484 ms (median 246 ms, max 672 ms) | Passed (limit 2000 ms) |
