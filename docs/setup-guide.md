# Setup Guide

## Prerequisites

- JDK 21 or newer (`java -version`).
- Git.
- Maven is not required: the repository contains the Maven Wrapper.
- PostgreSQL only if you want to run the application against a real database (tests do not need it).

## Get the code

```bash
git clone https://github.com/MuhammedSalihYesilay/study-room-reservation.git
cd study-room-reservation
```

## Build and test

```bash
./mvnw verify          # Windows: mvnw.cmd verify
```

Expected result: `BUILD SUCCESS`. The coverage report is in `target/site/jacoco/index.html`.
Tests use the `test` profile with an in-memory H2 database.

## Run the application (PostgreSQL)

1. Create a local database and user (synthetic data only).
2. Set the environment variables listed in `application.yml.example` (`SRR_DB_URL`, `SRR_DB_USERNAME`, `SRR_DB_PASSWORD`, optionally `SRR_DDL_AUTO`).
3. Start: `./mvnw spring-boot:run`
4. Health check: `GET http://localhost:8080/actuator/health` returns `{"status":"UP"}`.

## Run with Docker Compose (API + PostgreSQL)

Prerequisites: Docker with the Compose plugin (`docker compose version`). JDK and PostgreSQL are not needed on the host. On Windows, start Docker Desktop first and wait until the Docker engine is running.

1. Choose a local database password (synthetic data only; never commit it):
   ```bash
   export SRR_DB_PASSWORD=<choose a local password>
   ```
   In Windows PowerShell:
   ```powershell
   $env:SRR_DB_PASSWORD="<choose a local password>"
   ```
   Alternatively, put `SRR_DB_PASSWORD=...` in a local `.env` file next to `compose.yaml` (`.env` is git-ignored).
2. Build the image and start the stack:
   ```bash
   docker compose up -d --build
   ```
3. Health check: `curl http://localhost:8080/actuator/health` returns `{"status":"UP",...}` once the application has started (usually within a minute).
4. Logs: `docker compose logs -f app`. Stop: `docker compose down` (add `-v` to also delete the database volume).

Optional variables: `SRR_DB_USERNAME` (default `srr_user`), `SRR_HTTP_PORT` (default `8080`), `SRR_DDL_AUTO` (default `update` in Compose, because there is no migration tool yet), `SRR_IMAGE` (image name and tag to run; default `study-room-reservation:local`).

The `Docker` GitHub Actions workflow (`.github/workflows/docker.yml`) runs the same steps on every push and pull request and fails if the health check does not report UP.

Releases, the published image and the test environment (deployment and hourly health check on GitHub Actions) are described in [`deployment.md`](deployment.md).

## Independent setup attempt

| Item | Record |
|---|---|
| Date | 26 December 2026, 17:48 |
| Person | Umut Şahin (team member; the Docker setup was written by Şekip Yaman Arslan in SRR-22) |
| Environment | Windows 11 26H2 (build 26300), Docker |
| Steps | Fresh clone of the repository, then `docker compose up -d --build` ("Run with Docker Compose" above) |
| Result | Successful: `http://localhost:8080/actuator/health` returned `{"status":"UP"}`. The environment was removed with `docker compose down -v`. |
| Problem found | The Docker engine was not running at the start. After it was started, the setup finished. |
| Changes to this guide | Added the note to start Docker Desktop first, and the PowerShell command for `SRR_DB_PASSWORD` (the guide had only the `export` form). |
