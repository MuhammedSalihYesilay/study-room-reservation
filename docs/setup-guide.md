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

Docker Compose instructions will be added in Sprint 2.

## Independent setup attempt

*To be recorded: date, person (not the original developer), environment, steps followed, problems found, improvements made to this guide.*
