# TDD Evidence

At least max(5, team size) = **5** representative Red–Green–Refactor cycles; **every student contributes at least one** identifiable cycle.

## Rules

- Red commits are tagged `tdd/SRR-<id>-red-<n>`; no rebase/amend/force push on branches with open PRs.
- The Red failure must show missing behavior (an assertion failure), not an environment or compilation problem.
- Red failure output is kept: a CI run link for the Red commit or saved output in `docs/tdd/`.
- Red revisions may stay on feature branches; `main` must always pass.

## Cycle template

```markdown
### Cycle <n> — <short title>

- **Developer(s):**
- **Requirement / Jira ID:**
- **Test description:**
- **Red:** commit <link>, tag `tdd/SRR-<id>-red-<n>`, failure output <CI run link or docs/tdd/ file>
- **Why the failure shows missing behavior:**
- **Green:** commit <link>, passing output <CI run link>
- **Refactor:** commit <link>, or why no useful refactoring was needed
```

## Cycles

| # | Developer | Jira ID | Test | Red tag | Status |
|---|---|---|---|---|---|
| | | | | | |
