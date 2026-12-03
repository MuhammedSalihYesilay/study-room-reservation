# AI Usage Log

Every use of generative AI is recorded here. The team member who requested the work verified the result and is responsible for it.
Until 2 December 2026, AI was not used to write business rules or their TDD tests. From then on, AI assistance is allowed under the course guide's "Responsible use of assistance" section and is recorded in this log.

| Date | Member | Tool | Purpose / what was produced | Files | Jira ID | PR | Verification / corrections |
|---|---|---|---|---|---|---|---|
| 2026-12-01 | Muhammed | Claude Code | Spring Boot project skeleton (Maven Wrapper, packages, smoke test, H2 test profile, JaCoCo) | `pom.xml`, `mvnw*`, `.mvn/`, `src/`, `application.yml.example`, `.gitignore`, `.gitattributes` | SRR-1 | #1 | `./mvnw verify` run locally and in CI: green |
| 2026-12-01 | Muhammed | Claude Code | GitHub Actions CI workflow | `.github/workflows/ci.yml` | SRR-1 | #2 | First CI runs checked: green |
| 2026-12-01 | Muhammed | Claude Code | Pull request template and AI working rules | `.github/pull_request_template.md`, `CLAUDE.md` | SRR-1 | #3 | Reviewed against the Definition of Done |
| 2026-12-01 | Muhammed | Claude Code | English translation of the Turkish client interview notes | `docs/meetings/2026-11-25-client-interview.md` | SRR-3 | #4 | Checked against the Turkish notes; rule sources corrected by the team |
| 2026-12-01 | Muhammed | Claude Code | Risk register v1 (risks copied from the planning record, R6 added) | `docs/risk-register.md` | SRR-5 | #5 | Checked against the planning record |
| 2026-12-01 | Muhammed | Claude Code | Backlog draft with acceptance criteria | `docs/backlog-draft.md` | SRR-1 | #6 | Rule values checked against the interview record |
| 2026-12-01 | Muhammed | Claude Code | README and documentation templates | `README.md`, `docs/` | SRR-1 | #7 | Reviewed by the team in the PR |
| 2026-12-02 | Muhammed | Claude Code | Purpose: replace the AI restrictions with rules that follow the course guide's "Responsible use of assistance" section. Output adopted: new "AI assistance" section in CLAUDE.md and the updated note in this log | `CLAUDE.md`, `docs/ai-usage-log.md` | SRR-1 | #8 | Reviewed by Muhammed before commit; table kept unchanged and the old note reworded instead of deleted (requested by Muhammed) |
| 2026-12-02 | Muhammed | Claude Code | Purpose: stop tracking CLAUDE.md so each member keeps their own copy locally. Output adopted: CLAUDE.md removed from the index (kept on disk), CLAUDE.md and CLAUDE.local.md added to .gitignore, note in line 4 of this log reworded | `.gitignore`, `CLAUDE.md`, `docs/ai-usage-log.md` | SRR-1 | #10 | Reviewed by Muhammed before commit; file confirmed still on disk |
| 2026-12-02 | Umut Şahin | ChatGPT and Codex | Inspected the repository, provided Java and Maven setup guidance, verified the local environment and GitHub access, and checked the SRR-9 dependency. | `docs/ai-usage-log.md` | SRR-6 | [#9](https://github.com/MuhammedSalihYesilay/study-room-reservation/pull/9) | Codex checked Java and Maven versions, GitHub authentication, and the fetched main branch. It inspected the existing smoke-test report without rerunning Maven verification. |
