# 0001 — REST API with Spring Boot

- **Date:** 2026-11-23
- **Status:** Accepted
- **Deciders:** Whole team (Sprint 1 Planning, see `docs/meetings/2026-11-23-sprint-1-planning.md`)

## Context

The project must show test deployment, a health check and recovery / rollback within six weeks. The core value is in the reservation rules (overlap, opening hours, maximum duration, cancellation authority, simultaneous requests), not in screens. Java is a default choice of the course, and JUnit is required for Java projects.

## Decision

Build the product as a **REST API** with **Java 21 and Spring Boot**, using Maven, JUnit 5, Spring Data JPA, PostgreSQL (H2 for tests) and JaCoCo. A user interface is optional and deferred.

## Alternatives considered

- **Web UI application:** more visible, but UI work would take time away from rules, TDD and CI; acceptance tests would need UI automation.
- **Desktop application:** harder to deploy to a test environment and to show a health check and rollback.

## Consequences / trade-offs

- Test deployment, health check (Spring Boot Actuator) and rollback with Docker Compose are straightforward.
- Acceptance tests can be automated at the API level.
- Demonstrations use an API client instead of screens; usability feedback is limited to the API and documentation.
