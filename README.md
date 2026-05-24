# reforgebase-anvil

> Effectiveness test bed for [`alqvimia-labs/reforgebase`](https://github.com/alqvimia-labs/reforgebase). Each subdirectory under `tests/` is a frozen snapshot of one full run of the kit against a real-world input, with a `REPORT.md` capturing findings.

This repo is **how we prove the reforgebase skills work** — empirically, end-to-end, against actual prototypes. Without something like this, "the kit produces a working Spring Boot codebase" is a marketing claim. With this, it's a reproducible commit history any reviewer can clone and inspect.

## Layout

```
reforgebase-anvil/
├── README.md           ← this file
├── tests/
│   ├── 001-alqvimia-energy-slice/   ← first test: bootstrap + Energy from Alqvimia's Supabase
│   │   ├── REPORT.md   ← findings, time budget, friction points
│   │   ├── pom.xml
│   │   ├── src/        ← actual generated Java that mvn-compiles
│   │   ├── docker/
│   │   └── docker-compose*.yml
│   └── (next tests…)
└── FINDINGS.md         ← rolling aggregate of every issue surfaced across all tests
```

Each `tests/NNN-<slug>/` is **self-contained**: clone the repo, `cd tests/NNN-<slug>/`, run `mvn compile`, see for yourself. No build orchestration at the repo root.

## What each test captures

A useful test entry has:

1. **The intent** — what slice of what real prototype, against what target stack, what was the question being asked. Goes in the test's `README.md`.
2. **The generated artifacts** — the actual `src/`, `pom.xml`, `docker-compose.yml`, etc. that the reforgebase skills produced. Frozen at the point of the test run.
3. **The verification trail** — commit history showing each phase (`feat(init)`, `feat(bootstrap)`, `feat(<feature>)`, `docs(report)`).
4. **The findings** — `REPORT.md` with what worked, what broke, what workarounds were needed, time budget, and a prioritized list of skill improvements to feed back into reforgebase.

## How to add a new test

1. `mkdir tests/NNN-<descriptive-slug>/` (next number, kebab-case slug naming the input or scope).
2. Write a one-paragraph `tests/NNN-<slug>/README.md` stating intent.
3. Execute the reforgebase skills against the test directory (e.g. `cd tests/NNN-<slug>/ && git init && /java-init-project ...` from a Claude Code session).
4. Verify with `mvn compile` (and `docker compose up`, `mvn spring-boot:run` where applicable).
5. Write `tests/NNN-<slug>/REPORT.md` with findings.
6. Add anything novel to the root `FINDINGS.md` so the next test starts informed.
7. Commit per-phase (`feat(init)`, `feat(bootstrap)`, etc. — see existing test for the commit pattern).

## Why a separate repo, not `reforgebase/examples/`

- The skills under test should not depend on the tests existing — different release cadences.
- A `reforgebase-anvil` separate repo lets the test history grow without bloating the kit repo.
- Once a test surfaces concrete improvements, those go upstream into `reforgebase` as code or doc PRs; the test stays here as evidence.
- The `examples/` directory in reforgebase will house **distilled exemplars** (clean, opinionated, blessed) — not the raw test outputs that anvil collects.

## Current tests

| # | Slug | Inputs | Skills exercised | Status |
|---|---|---|---|---|
| 001 | `alqvimia-energy-slice` | Bootstrap from scratch + Energy entity drawn from `alqvimia-platform/apps/energias/sql/` | `java-init-project`, `java-bootstrap-project`, `java-create-feature` | ✓ compile green at every phase; 6 friction points logged for v0.3 |

## Repo conventions

- Commit format: [Ormus Commit Standard (OCS v1.0)](https://github.com/HermeticOrmus/ormus-claude/blob/main/docs/commit-standard.md). `feat(<phase>)` for skill executions, `docs(<scope>)` for reports.
- No CI yet. The verification is the human-readable `REPORT.md` plus the git history showing `mvn compile` passed.
- License: same as the parent kit (see `reforgebase/LICENSE`).
