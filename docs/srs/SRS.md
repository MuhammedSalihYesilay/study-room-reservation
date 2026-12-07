# Software Requirements Specification (SRS)

**Study Room and Laboratory Reservation** — SE Fall 2026, Group 21
Jira item: SRR-12 (skeleton). Owner: Şekip Yaman Arslan. Status: **skeleton v0.1**, sections are filled during Sprints 1–3.

The structure follows the requirements document chapter of the course textbook (Chapter 4). Where the content already exists in another file, this document links to it instead of copying it, so there is a single source of truth.

---

## 1. Introduction

### 1.1 Purpose
*To be written.* Describes the REST API that lets students and academic staff reserve study rooms and laboratories without conflicts, and lets an administrator view and manage all reservations.

### 1.2 Intended readers
*To be written.* Simulated client (library / laboratory administrator), development team, course instructor.

### 1.3 Document conventions
*To be written.* Requirement IDs (UR-, SR-, NFR-), "shall" for mandatory requirements, priority values.

## 2. Scope

*To be written.* Product goal (see `README.md`), system boundary, MVP and deferred / out-of-scope features (see `docs/scope.md`).

## 3. Stakeholders

See `docs/stakeholders.md` (SRR-4). *Summary to be written.*

## 4. Glossary

| Term | Definition |
|---|---|
| Resource | A study room or a reservable laboratory. |
| Reservation | A booking of one resource by one user for a time interval [start, end). |
| Active reservation | A reservation that has not been cancelled; it blocks its time slot. |
| Opening hours | 08:00–23:00; a reservation cannot start before 08:00 or end after 23:00. |
| Administrator | The library / laboratory administrator; can view and cancel any reservation. |
| *more terms* | *To be added.* |

## 5. User requirements definition

*To be written from* `docs/requirements/requirements.md` *(Level = U) after requirements table v1 (SRR-3).*

## 6. System requirements specification

### 6.1 Functional system requirements
*To be written from* `docs/requirements/requirements.md` *(Level = S, Type = F).*

### 6.2 Form-based specifications
*See FS-1, FS-2 in* `docs/requirements/requirements.md`.

### 6.3 Decision tables and scenarios
*See DT-1 and SC-1…SC-3 in* `docs/requirements/requirements.md`.

## 7. Interfaces

### 7.1 REST API
*To be written (SRR-11 onwards):* endpoints, request / response formats, error responses.

### 7.2 Persistence
*To be written (SRR-10):* PostgreSQL in production, H2 in tests.

### 7.3 User interface
Not part of the MVP (decision record `docs/decisions/0001-rest-api-spring-boot.md`).

## 8. System models

- Use case diagram: `docs/srs/use-case-diagram.md`
- Class diagram (core domain): `docs/srs/class-diagram.md`
- Sequence diagrams (create a reservation, cancel own reservation; with failure paths): `docs/srs/sequence-diagrams.md`
- State diagram (reservation lifecycle): `docs/srs/state-diagram.md`

## 9. Non-functional requirements and constraints

*To be written from* `docs/requirements/requirements.md` *(Type = NF), with a measurable criterion for each.*
Known constraints: Java 21, Spring Boot, REST API, CI with GitHub Actions (Sprint 1 Planning record).

## 10. Assumptions and open questions

See `docs/requirements/open-questions.md`. *Summary of assumptions to be written.*

## 11. Change history

### 11.1 Document history

| Version | Date | Author | Change |
|---|---|---|---|
| 0.1 | 2026-12-02 | Şekip Yaman Arslan | SRS skeleton (SRR-12) |
| 0.2 | 2026-12-07 | Şekip Yaman Arslan | SRR-20: section 2 links `docs/scope.md`; section 8: use case and class diagrams updated for requirements table v1; sequence and state diagrams added |

### 11.2 Requirement changes
See `docs/change-log.md`.
