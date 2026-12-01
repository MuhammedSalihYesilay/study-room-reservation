## Jira item
SRR-<id>

## Requirement IDs
<!-- e.g. UR-2, SR-5, NFR-1 (from docs/requirements/requirements.md). Write "none" for setup/docs work. -->

## What changed
<!-- Short description of the behavior or document change. -->

## Test evidence
<!-- For TDD work, link every cycle. Red commits must be tagged tdd/SRR-<id>-red-<n>. -->
- Red commit: <!-- link -->
- Red tag: `tdd/SRR-<id>-red-<n>`
- Red failure output: <!-- CI run link or docs/tdd/ file -->
- Green commit: <!-- link -->
- Refactor commit: <!-- link, or why no refactoring was needed -->

## Reviewer note
An approval **must include a comment** about behavior, requirements, tests or maintainability. An approval without a comment is not accepted.
For paired work, the reviewer must be a third member who did not pair on it.

## Definition of Done checklist
- [ ] Acceptance criteria are met.
- [ ] Code was written test-first (Red → Green → Refactor); Red and Green commits are kept.
- [ ] All automated tests pass locally and in CI (`mvn verify` green).
- [ ] Reviewed and approved (with a comment) by another team member.
- [ ] Branch name, commits and PR reference the Jira ID.
- [ ] Related documentation is updated (requirements table, traceability, README if needed).
- [ ] No unresolved critical defect prevents the intended use.
