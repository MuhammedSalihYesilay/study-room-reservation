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

## Scope of AI assistance
- Do **not** write business rules or their TDD tests (SRR-6, SRR-7, SRR-8, SRR-9, SRR-10, SRR-11 and later rule items). These are the team's TDD work and must be test-first by the students.
- For documents owned by team members (SRR-3, SRR-4 requirements and stakeholder content; SRR-12 UML and SRS), create only empty templates.
- Never invent meetings, interviews, client statements, commits, TDD failures, reviews or pipeline runs.
- Rule values come only from the client interview record (`docs/meetings/2026-11-25-client-interview.md`): opening 08:00, closing 23:00, maximum 4 hours, user cancellation at least 30 minutes before the start. Do not invent other values.
- No credentials, tokens or `.env` files. Synthetic data only.

## Recording AI use
- Every AI-assisted change is recorded in `docs/ai-usage-log.md`: date, what was done, files, Jira ID and PR link.
