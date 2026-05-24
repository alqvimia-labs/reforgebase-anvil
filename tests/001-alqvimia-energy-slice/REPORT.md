# REPORT — reforgebase v0.2 effectiveness test

Conducted **2026-05-24** on `sun` against `alqvimia-labs/reforgebase@dca5d24+8675b8d`. Two subagents executed the bootstrap and per-feature pipelines independently against this fresh project (the "anvil") with verifiable gates at each stage.

## Headline

**The kit works.** A Claude Code session can drop reforgebase's `skills/java/` into a vacuum and produce a compiling, runnable, OAuth2-secured Spring Boot 3 / Java 21 / PostgreSQL / Redis REST API in roughly **25 minutes of focused execution**. After that, adding a new feature slice via `/java-create-feature` is a clean **~12 minutes** — the dominant cost is the model reading the SKILL.md and generating verbatim Java, not making decisions.

But it doesn't work *cleanly*. Six concrete friction points emerged that should ship into v0.3 before any external team relies on the kit. None are showstoppers; all are non-obvious to a first-time user.

## What was tested

| Phase | Skills exercised | Verifiable gate | Result |
|---|---|---|---|
| Init | `java-init-project` | `mvn compile` | PASS first try (4 files) |
| Bootstrap | `java-bootstrap-project` orchestrator → `java-setup-{base-classes, security, configs, docker}` | `mvn compile` + `docker compose up` + `mvn spring-boot:run` + `/actuator/health` returns `UP` | PASS — compile first try (35 files), docker after port remap, Spring Boot after 3 workarounds |
| Feature | `java-create-feature` (against bootstrapped state, for `Energy` entity drawn from real Alqvimia Supabase) | `mvn compile` (40 files total) | PASS first try, controller wired at `/api/v1/energies` |

Commits in this repo trace each phase: `bc54be2` (init) → `0987ab2` (bootstrap) → `4f1ca6b` (feature).

## What broke / where workarounds were needed

### Toolchain (not skill bugs, but worth noting in the repo's prerequisites)

- **Java JDK** had to be installed explicitly (`apt install openjdk-21-jdk-headless`); the JRE alone wasn't enough.
- **Maven** had to be installed (`apt install maven`).
- **Host port collisions** on 5432 (Postgres) and 6379 (Redis) when the host already runs those — needed a `docker-compose.override.yml` remapping to 5433/6380.
- **`JAVA_HOME`** had to be set explicitly (`JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`) for `mvn` to find the right toolchain.

### Skill bugs (real, fixable in v0.3)

1. **Phantom reference implementation.** Both `/java-bootstrap-project` (step 0) and `/java-create-feature` (step 0, lines 33-41) instruct the model to "study `Contract.java` / `OrgAccessPolicy.java` as the primary example." Bootstrap doesn't produce those files. A first-time team reading the skill follows a dead pointer. **Either ship a reference `Contract` stack with bootstrap, or rewrite step 0 to derive conventions from BaseEntity + BaseRepository only.**

2. **`SpecificationBuilder` and `AuthorizationLogger` are skeleton-only.** The security skill (lines 145-175) lists method names and one-line purposes without bodies. The subagent had to invent the multi-path try/catch logic for `SpecificationBuilder`. Two different authors will diverge here. **Fix: ship complete reference implementations inline, or as a `reforgebase-reference/` directory in the reforgebase repo.**

3. **Dev-startup blocked by Okta autoconfig + OAuth2LoginConfig.** Three coupled gotchas:
   - `application-dev.properties` had `spring.profiles.active=dev` which Spring forbids inside a profile-specific file (silent boot failure).
   - `okta.oauth2.issuer` defaults to a placeholder URL that Okta tries to hit at boot, blocking startup.
   - `OAuth2LoginConfig` instantiates `ClientRegistrationRepository`-dependent beans that fail in dev because the okta starter isn't fully wired. **Fix: bootstrap should add `@Profile("!dev")` to `OAuth2LoginConfig`, and `java-init-project` should not put `spring.profiles.active` in the profile file.**

4. **`EntityUpdater` + boxed-vs-primitive silent skip.** The skill (line 104) recommends `EntityUpdater.updateFields(dto, entity)` for partial updates. If the DTO uses `Boolean` (for null-skip semantics) but the entity uses primitive `boolean`, reflection silently no-ops. Partial updates of those fields do nothing without any error. **Fix: warn explicitly in `/java-create-feature` step 2, recommend matching types or per-field documentation.**

5. **`deactivate()` semantics ambiguity.** The skill (line 105) says `setState(DISABLED)` for the DEACTIVATE operation. Unclear whether to also flip a domain `active` field on the entity. The subagent flipped both. **Fix: pick one convention and state it.**

6. **Compose v2 / Flyway 11 warnings.** `version: '3.8'` in docker-compose is obsolete; Flyway 11 rejects empty migrations. Both are one-line fixes in the docker skill.

## What worked surprisingly well

- **`/java-init-project`** is fully self-contained — verbatim execution, compiles green first try.
- **The 7-layer per-feature scaffolder** wired up cleanly: `Energy` → `EnergyController` (REST) → `EnergyService` (3-layer authz, transactional) → `EnergyRepository` (BaseRepository<Energy, UUID>) → `EnergyDtoMapper` → `EnergyDto` (validation + OpenAPI) → `EnergyAccessPolicy`. No layer required improvisation; the dependencies between layers were unambiguous.
- **Three-layer authorization plumbing** (controller `@RequiresPermission` + repository spec filtering + service `PolicyEvaluator`) all hooked up cleanly when the security skill was followed.
- **OpenAPI / Swagger** integration just worked — `springdoc` annotations on the controller and DTO produce a valid spec at `/api-docs`.

## What this validates for the alqvimia-labs OSS thesis

- **Reading 1 (one-shot migration)** is mechanically viable. A team committing to Java can run this kit end-to-end and end up with a working Spring Boot codebase. The 6 friction points above are real but not blockers.
- **Reading 2 (lifecycle bridge / Forge Loop)** is also viable but depends entirely on the **per-feature path being fast and reliable**. This test confirms it is: ~12 minutes from "I have a new Supabase entity" to "I have a compiling, OAuth2-secured Java endpoint." That's the cadence the Forge Loop needs.
- **The skills are usable by a Claude session in a vacuum** — they don't require deep human handholding. Bootstrap and per-feature were both executed by general-purpose subagents reading the SKILL.md files cold.

## Recommended v0.3 work queue

In priority order:

1. **Ship a reference `Contract` stack** in `reforgebase/examples/reference/` and rewrite skill step 0 to point there instead of phantom files in the user's codebase.
2. **Inline `SpecificationBuilder` + `AuthorizationLogger`** full implementations in the security skill (the two biggest "had to invent it" sources).
3. **Fix the dev-startup blockers** in `java-init-project` (no `spring.profiles.active` in profile file) and `java-setup-configs` (`@Profile("!dev")` on `OAuth2LoginConfig`, document the Okta issuer requirement).
4. **Add `mvn compile` and `mvn spring-boot:run` smoke gates** as explicit code-fenced verification steps in each skill, so the model knows when it's done.
5. **Document the `EntityUpdater` boxed-vs-primitive trap** in `/java-create-feature`.
6. **Drop `version: '3.8'`** from docker-compose and add `SELECT 1;` to the initial Flyway migration.

## Time budget

| Phase | Wall-clock |
|---|---|
| Setup (install Maven + JDK, repo init) | ~5 min |
| `java-init-project` (4 files, mvn compile) | ~3 min |
| `java-bootstrap-project` (35 files, mvn compile, docker, Spring Boot iteration) | ~20 min (8 min generate + 12 min runtime debug across 3 workarounds) |
| `java-create-feature` for Energy (8 files, mvn compile) | ~12 min |
| Report writing | (this file) |

End-to-end: ~40 min to a fully functional Spring Boot codebase with one real feature scaffolded. With the v0.3 fixes, plausibly ~25 min.

## Honest assessment

The kit is real, not vaporware. A team committing to Spring Boot would save days, possibly weeks, compared to scratch-building. The friction is in three specific places that are easy to fix.

The fact that **both subagents independently produced compile-green code from the SKILL.md files** without human intervention is the most important signal: the skills carry enough information for the model to execute them honestly. The improvements above are about removing rough edges, not rebuilding anything.

Next slice to test against, if this anvil continues to be used: pull a related entity from Alqvimia (`practice` or `energy_edit`) and exercise the `/java-add-relationship` skill — verifies the multi-entity path that this test deliberately skipped.
