# 001 — alqvimia-energy-slice

> First test of reforgebase v0.2. Bootstrap a Spring Boot 3 / Java 21 codebase from scratch, then port the `Energy` entity from Alqvimia's Supabase prototype into it.

## Intent

Two questions:

1. **Does `java-bootstrap-project` produce a runnable codebase?** (Reading 1 of reforgebase's INTENT.md — one-shot migration mode.)
2. **Does `java-create-feature` produce a clean per-feature slice that could be the basis of the Forge Loop?** (Reading 2 — lifecycle bridge mode.)

A single Claude Code session, running the skills cold against an empty project on a Linux host with Java 21 + Maven + Docker, should be able to land a working codebase with one real feature wired in under an hour.

## Input

- **Target stack**: Spring Boot 3.5.0 / Java 21 / Maven 3.8.7 / PostgreSQL 16 / Redis / Auth0 OAuth2
- **Source schema**: `~/projects/alqvimia-platform/apps/energias/sql/013_energies_editable.sql` on Sun — the `energies` table from Alqvimia's Supabase (simplified: name, originalId, active, updatedBy, lastEditedAt; the jsonb i18n column and the audit-log child table are deliberately skipped to keep the first slice tight)
- **Identifier**: `Energy` (PascalCase Java entity)

## Skills exercised

| Phase | Skill | Files produced |
|---|---|---|
| Init | `java-init-project` | 4 (pom.xml, AnvilApplication, application*.properties, .env.example, .gitignore) |
| Bootstrap | `java-bootstrap-project` → `setup-base-classes`, `setup-security`, `setup-configs`, `setup-docker` | 35 |
| Feature | `java-create-feature` | 8 + 1 `PermissionResource` edit |

## Result

Compiled green at every phase. Spring Boot startup + Docker required workarounds (see `REPORT.md`).

Full findings: `REPORT.md` alongside this file.

## Reproducing

```bash
ssh sun
cd ~/projects/reforgebase-anvil/tests/001-alqvimia-energy-slice
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 mvn -DskipTests compile
# expect: BUILD SUCCESS
```
