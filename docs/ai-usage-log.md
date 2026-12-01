# AI Usage Log

Every use of generative AI is recorded here. The team member who requested the work verified the result and is responsible for it.
AI was **not** used to write business rules or their TDD tests.

| Date | Member | Tool | Purpose / what was produced | Files | Jira ID | PR | Verification / corrections |
|---|---|---|---|---|---|---|---|
| 2026-12-01 | Muhammed | Claude Code | Spring Boot project skeleton (Maven Wrapper, packages, smoke test, H2 test profile, JaCoCo) | `pom.xml`, `mvnw*`, `.mvn/`, `src/`, `application.yml.example`, `.gitignore`, `.gitattributes` | SRR-1 | #1 | `./mvnw verify` run locally and in CI: green |
| 2026-12-01 | Muhammed | Claude Code | GitHub Actions CI workflow | `.github/workflows/ci.yml` | SRR-1 | #2 | First CI runs checked: green |
| 2026-12-01 | Muhammed | Claude Code | Pull request template and AI working rules | `.github/pull_request_template.md`, `CLAUDE.md` | SRR-1 | PR_HYGIENE | Reviewed against the Definition of Done |
| 2026-12-01 | Muhammed | Claude Code | English translation of the Turkish client interview notes | `docs/meetings/2026-11-25-client-interview.md` | SRR-3 | PR_INTERVIEW | Checked against the Turkish notes; rule sources corrected by the team |
| 2026-12-01 | Muhammed | Claude Code | Risk register v1 (risks copied from the planning record, R6 added) | `docs/risk-register.md` | SRR-5 | PR_RISK | Checked against the planning record |
| 2026-12-01 | Muhammed | Claude Code | Backlog draft with acceptance criteria | `docs/backlog-draft.md` | SRR-1 | PR_BACKLOG | Rule values checked against the interview record |
| 2026-12-01 | Muhammed | Claude Code | README and documentation templates | `README.md`, `docs/` | SRR-1 | PR_DOCS | Reviewed by the team in the PR |
