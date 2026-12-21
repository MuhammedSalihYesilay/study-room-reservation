# Toolchain and Integration

| Tool | Purpose | Integration |
|---|---|---|
| **Jira** (Scrum project `SRR`) | Product Backlog, Sprint Backlogs, board (To Do → In Progress → In Review → Done), owners and history | "GitHub for Atlassian" app: branches, commits and PRs that contain `SRR-<id>` appear on the Jira item |
| **GitHub** (repository `study-room-reservation`) | Version control, pull requests, code review, milestones (one per Sprint), release tags | Branch protection on `main` requires a PR, one approval and the CI check; PRs reference the Jira ID and the Sprint milestone |
| **GitHub Actions** (`.github/workflows/ci.yml`) | Continuous integration: `mvn verify` on every push to any branch and on every PR | Reports its status on the commit and PR; the `build-and-test` check is required before merging into `main`; uploads test and coverage reports |
| **Maven** (wrapper `./mvnw`) | Repeatable build and test command | Used identically on developer machines and in CI |
| **JUnit 5** | Unit, integration and acceptance tests | Run by Maven Surefire during `mvn verify` |
| **JaCoCo** | Line / branch coverage of the core scope (`domain`, `application`) | Report generated in `verify`; uploaded as a CI artifact |
| **Docker + Docker Compose** (Sprint 2–3) | Versioned image, test deployment of application + database, health check, rollback | `docker.yml`: Compose health check on every push and PR. `release.yml`: a `v*.*.*` tag runs `mvn verify`, pushes the image to GitHub Container Registry and deploys it to the test environment (Docker Compose on a GitHub-hosted runner). `test-env-health.yml`: hourly health check 08:00–23:00 Europe/Istanbul (NFR-2). See `docs/deployment.md` |

## Flow

```
Jira item SRR-<id>
   └─> branch feature/SRR-<id>-... ──> commits "SRR-<id>: ..." ──> GitHub Actions (push)
         └─> pull request (milestone = current Sprint) ──> GitHub Actions (PR) + peer review
               └─> merge into main ──> Jira item Done (Definition of Done)
                     └─> (Sprint 2+) release tag ──> Docker image ──> test deployment ──> health check
```
