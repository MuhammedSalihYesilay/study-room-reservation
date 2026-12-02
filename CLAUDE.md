# Working rules for AI assistants in this repository

This repository belongs to Group 21 (SE Fall 2026, Study Room and Laboratory Reservation).
Any AI assistant (e.g. Claude Code) working here must follow these rules.

## Language
- Everything that enters the repository is written in **English**: code, code comments, commit messages, branch names, PR titles and descriptions, PR comments, milestones and all documents.

## Git and traceability
- Never push directly to `main`. Every change goes through its own branch and pull request.
- Branch names: `feature|chore|docs/SRR-<id>-<short-name>`. Commit messages: `SRR-<id>: <what changed>`.
- Link every PR to the milestone of the current Sprint.
- No rebase, amend or force push on a branch that has an open PR.
- Do not add AI attribution lines (e.g. `Co-Authored-By`, "Generated with ...") to commits or PRs. The human author is responsible for the change.
- Merging is done by a team member after a review with a comment.

## AI assistance
AI assistance is allowed for this project under the course guide's "Responsible use of assistance" section. It may help with writing and editing requirements (sourced from the client interview and planning records), turning business rules into code and tests, writing TDD tests, development, debugging, refactoring and documentation. The following responsibilities always apply:

1. **Record it.** Every AI-assisted change is recorded in `docs/ai-usage-log.md`: date, purpose, the output that was adopted, files, Jira ID, PR link and any significant corrections made.
2. **Own it.** The team member who submits AI-generated or AI-assisted work has checked it, understands it and can explain it when asked.
3. **Real TDD.** A failing test is derived from the requirements or acceptance criteria and is committed and tagged in the Red phase before any production code. Tests written afterwards by looking at existing code do not count as TDD.
4. **No fabrication.** Never invent client meetings, interviews, client statements, commits, test failures, code reviews or CI/CD results.
5. **Rule values from the client.** Rule values come only from the client interview record (`docs/meetings/2026-11-25-client-interview.md`): opening 08:00, closing 23:00, maximum 4 hours, user cancellation at least 30 minutes before the start. AI must not invent new rule values.
6. **Human approval.** PR approvals are given only by a team member. AI never approves a PR.

- No credentials, tokens or `.env` files. Synthetic data only.
