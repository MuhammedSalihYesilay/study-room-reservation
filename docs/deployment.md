# Deployment and Test Environment

Jira: SRR-24. Requirements: NFR-2 (availability), acceptance criterion of SRR-24 in `docs/backlog-draft.md`: *"Given a tagged release, when it is deployed with Docker Compose, then the health check returns UP."*

## What the test environment is

The test environment is **Docker Compose on a GitHub-hosted runner** (GitHub Actions, `ubuntu-latest`). No paid service and no team member's computer is used.

**The application is not running all the time.** A runner exists only while a workflow job runs. Every deployment and every hourly check therefore starts a fresh environment, deploys the released image with PostgreSQL, checks `/actuator/health`, records the result and removes everything again (`docker compose down -v`). The database is empty at each start and uses a random, masked password that exists only for that run.

| Part | Where |
|---|---|
| Compose file | `compose.yaml` of the release tag (API + PostgreSQL 16) |
| Deployment and health check steps | `scripts/test-env-deploy.sh` (shared by both workflows) |
| Release workflow | `.github/workflows/release.yml` |
| Hourly check (NFR-2) | `.github/workflows/test-env-health.yml` |
| Hourly trigger (NFR-2, fallback for dropped scheduled runs) | `.github/workflows/test-env-hourly-trigger.yml` |

## Tagging a release

A release is a tag `vMAJOR.MINOR.PATCH` (e.g. `v0.1.0`) on a commit of `main` whose CI is green.

```bash
git switch main
git pull
git tag v0.1.0
git push origin v0.1.0
```

A version is **release ready** (see `README.md`) when it is tagged, CI is green on the tagged commit, it is deployed to the test environment and its health check passes. The `Release` workflow runs `mvn verify` on the tagged commit, deploys the image and checks its health.

## Image

Each release tag is published to GitHub Container Registry:

```
ghcr.io/muhammedsalihyesilay/study-room-reservation:<tag>
```

Only version tags are pushed; there is no `latest` tag. The workflow logs in with the job's `GITHUB_TOKEN` (`packages: write` for publishing, `packages: read` for deploying); no other credentials are used. The package is public.

## How the release workflow works

`.github/workflows/release.yml` runs when a `v*.*.*` tag is pushed. Its three jobs run one after another; a job starts only if the previous one succeeded.

1. **verify:** `./mvnw -B verify` on the tagged commit.
2. **publish:** builds the image from the `Dockerfile` and pushes `ghcr.io/muhammedsalihyesilay/study-room-reservation:<tag>`.
3. **deploy-test-env:** runs `scripts/test-env-deploy.sh`, which
   - logs in to GitHub Container Registry,
   - creates a random database password and masks it in the log,
   - runs `docker compose pull app` and `docker compose up -d --no-build` with `SRR_IMAGE=<image>`,
   - waits up to 120 seconds for `/actuator/health` to report `UP`,
   - writes the result to the job summary: time (Europe/Istanbul), tag, image, status, time to UP and response time of the health request,
   - always runs `docker compose down -v`, and prints the application logs when the status is not UP.

The workflow run is red if any step fails or the health check does not report UP.

## Hourly health check (NFR-2)

`.github/workflows/test-env-health.yml` runs every hour at minute 17, from 08:17 to 23:17 Europe/Istanbul: cron `17 5-20 * * *` in UTC (Türkiye uses UTC+3 all year), 16 checks a day. It can also be started by hand (`Run workflow`, `workflow_dispatch`).

1. It finds the latest `v*.*.*` tag of the repository.
2. If there is no release tag yet, it writes "No release tag yet, check skipped" to the job summary and ends green.
3. Otherwise it checks out that tag and runs `scripts/test-env-deploy.sh` with the tag's image, so the image, `compose.yaml` and the script come from the same release.
4. The run is green only if the health check reports UP; DOWN or any error makes it red.

**Note:** GitHub starts scheduled workflows on a best-effort basis; a run may start several minutes after its scheduled time, and under high load a scheduled run can be dropped. The load is highest at the start of each hour, so the check runs at minute 17: with the first schedule at minute 0, only 1 of the 11 expected runs on 21 December 2026 started (at 22:44, 44 minutes late). The minute was moved in SRR-43 (#49) before the NFR-2 test week. Scheduled workflows run only from the default branch (`main`), and GitHub disables them in a public repository after 60 days without repository activity.

### Hourly trigger (fallback for dropped scheduled runs)

Moving to minute 17 did not help: after #49 was merged (22 December 2026, 17:51), only 1 of 6 scheduled runs started that evening (at 23:50), and none of the 6 expected on the morning of 23 December. So the check is also started by a second workflow (SRR-45):

- `.github/workflows/test-env-hourly-trigger.yml` is started **once by hand**: Actions → *Test environment hourly trigger* → *Run workflow* (branch `main`).
- Its job waits until minute 17 of every hour from 08:17 to 23:17 Europe/Istanbul and starts *Test environment health* with `workflow_dispatch` (16 a day). The job summary lists every start.
- A GitHub-hosted job may run for at most 6 hours, so after about 5 hours, and at least 45 minutes before the next check, the job starts a new run of itself and ends. The chain keeps going until it is stopped.
- It uses only the repository's `GITHUB_TOKEN` (`actions: write`); a `workflow_dispatch` sent with this token does start a new run. No personal token or outside service is used.
- `concurrency` allows one chain at a time: a second start waits until the running trigger ends.
- To stop it: cancel the running *Test environment hourly trigger* run, or disable the workflow.
- The schedule in `test-env-health.yml` stays as a backup. When both start a check in the same hour, the hour is counted once (see below).

## NFR-2 test week and results

NFR-2 test week: **24–30 December 2026** (Europe/Istanbul), checks every hour from 08:17 to 23:17, 16 checks a day, 112 checks in total. The week was moved from 23–29 December because the scheduled runs of 23 December did not start (agreed in the team group on 23 December; SRR-24 owner Muhammed Salih Yeşilay).

At the end of the week the runs are collected with the GitHub CLI (`created` is a UTC date range; the week's checks are 05:17–20:17 UTC):

```bash
gh api --paginate \
  "repos/MuhammedSalihYesilay/study-room-reservation/actions/workflows/test-env-health.yml/runs?created=2026-12-24..2026-12-30&per_page=100" \
  --jq '.workflow_runs[] | [.created_at, .event, .triggering_actor.login, .conclusion, .html_url] | @tsv'
```

How the runs are counted:

- A **check** is one hour from 08:00 to 23:59 Europe/Istanbul on a test-week day (16 a day, 112 in total). NFR-2 covers 08:00–23:00, so its result uses the checks from 08:17 to 22:17 (15 a day, 105 in total); the 23:17 checks are after closing time and are reported separately as additional checks. This split was made on 31 December 2026 in the review of [#63](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/63), after the test week; no check was left out. A run belongs to the hour of its `created_at` (UTC + 3 hours).
- Counted runs: `schedule` runs, and `workflow_dispatch` runs started by `github-actions[bot]` (the hourly trigger). Runs started by a person are tests and are not counted.
- If an hour has two or more counted runs (for example the trigger and a late scheduled run), the hour is counted **once**: UP if all of its counted runs succeeded, otherwise DOWN with every run linked.
- An hour without a counted run is reported as a **missing** check, not as UP.
- The job summary of each run shows the tag, the status and the response time.
- The result (number of checks, UP, DOWN, missing, with the list of failed or missing hours) is recorded as the NFR-2 health check log.

### Result (health check log)

All **105 of 105** hourly checks between 08:00 and 23:00 (08:17–22:17) reported UP: 0 DOWN, 0 missing. NFR-2 is met. The 7 additional checks at 23:17 were also UP, so all 112 checks of the week were UP.

| Day (December 2026) | Checks 08:17–22:17 | UP | DOWN | Missing | Additional check 23:17 | Release checked |
|---|---|---|---|---|---|---|
| 24 | 15 | 15 | 0 | 0 | UP | `v0.1.0` until 16:17, `v0.2.0` from 17:17 |
| 25 | 15 | 15 | 0 | 0 | UP | `v0.2.0` |
| 26 | 15 | 15 | 0 | 0 | UP | `v0.2.0` |
| 27 | 15 | 15 | 0 | 0 | UP | `v0.2.0` until 10:17, `v1.0.0` from 11:17 |
| 28 | 15 | 15 | 0 | 0 | UP | `v1.0.0` |
| 29 | 15 | 15 | 0 | 0 | UP | `v1.0.0` |
| 30 | 15 | 15 | 0 | 0 | UP | `v1.0.0` |
| **Total** | **105** | **105** | **0** | **0** | **7 of 7 UP** | |

- Runs: [Test environment health in GitHub Actions](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/workflows/test-env-health.yml), counted on 31 December 2026, after the last check, with the command and the rules above.
- In some hours a late scheduled run started in addition to the hourly trigger. Such an hour is counted once.
- **Limitation:** every check deploys the latest release to a new GitHub-hosted runner and then asks for its health. The result shows that the release could be deployed and was healthy in every hour, not that one server ran without interruption for a week.

## Rollback

SRR-25 · Umut Şahin

If a deployment fails, record its run link and the failing step. Select the last healthy version in **Actions → Release**. Verify the tag, the tagged commit, the previous successful health check and the availability of its GHCR image. Use an immutable release tag. Stop if its image is missing or its provenance is uncertain.

1. Open that version's successful Release run. Choose **Re-run job** for **deploy-test-env** only. Re-running the entire workflow would publish the image again.
2. The job checks out the original tag, pulls its matching image, starts PostgreSQL and the app with Compose and polls `/actuator/health` for up to 120 seconds. Confirm the intended image tag in the container list and `{"status":"UP"}` in the log.
3. Record the source failure, recovery tag, commit, job URL, timestamp and time to UP. If recovery fails, preserve the logs, notify the release owner and try an earlier verified release. Keep the incident open until a healthy deployment is confirmed.

Each runner is disposable. Recovery verifies that the earlier version can start with a fresh database. It cannot restore production data or change the release selected by subsequent scheduled checks. The hourly workflow always selects the highest version. The release owner must publish a corrected version if the latest one is broken.

### Recovery drill · 21 December 2026

Only `v0.1.0` existed. We rehearsed redeployment of that known-good version without manufacturing a failed release. The two-version drill is recorded below.

| Check | Evidence | Result (Europe/Istanbul) |
|---|---|---|
| Baseline | [Manual health run 50800376456](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50800376456) | 15:27:32 · UP after 6 s |
| Re-run only deploy-test-env | [Release 50775456227, attempt 2](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50775456227/job/156773825814) | 15:29:12 · UP after 6 s |

Both jobs ran `ghcr.io/muhammedsalihyesilay/study-room-reservation:v0.1.0` with PostgreSQL 16. The release commit was [2f5d961](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/2f5d961a541df4cf95f92d178f1422d1ef3c0fa4).

### Rollback drill · 24 December 2026

The scheduled check confirmed a healthy `v0.2.0`. For this planned drill we verified the previous tag and its GHCR image, then re-ran only `deploy-test-env` from the original `v0.1.0` release. Neither release failed. No image was rebuilt or published.

| Step | Release commit | Job log | Health (Europe/Istanbul) |
|---|---|---|---|
| Baseline · `v0.2.0` | [05419a0](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/05419a01bf6ba07498c43f9804bdb0d5913a9d09) | [Hourly check](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/51651260921/job/159657616969) | 22:17:41 · UP after 8 s |
| Recovery · `v0.1.0` | [2f5d961](https://github.com/MuhammedSalihYesilay/study-room-reservation/commit/2f5d961a541df4cf95f92d178f1422d1ef3c0fa4) | [Release, attempt 3](https://github.com/MuhammedSalihYesilay/study-room-reservation/actions/runs/50775456227/job/159659621450) | 22:21:39 · UP after 6 s |

Both logs show the expected application image tag, healthy PostgreSQL 16 and `{"status":"UP"}`. Each job used a fresh database on a separate runner. The drill verified recovery with the previous image. Data restoration and in-place schema downgrade were outside its scope. Scheduled checks continue to select `v0.2.0` as the latest release.
