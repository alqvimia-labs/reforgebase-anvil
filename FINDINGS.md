# FINDINGS — rolling aggregate

Every concrete improvement surfaced across all tests in this repo. Issues here are intended to graduate upstream as PRs to `alqvimia-labs/reforgebase`.

## Format

```
- [test-NNN] <severity> <skill-file>:<line if known> — <one-sentence summary>
```

Severity: **blocker** (kit cannot work without fix) · **friction** (kit works but user struggles) · **polish** (minor warning / obsolescence).

## Open (v0.3 candidates)

### Phantom reference implementations

- [001] friction `java-bootstrap-project/SKILL.md:33-41` — instructs reading `Contract.java` / `OrgAccessPolicy.java` as the primary example, but `java-bootstrap-project` doesn't produce those files. First-time team follows a dead pointer. Fix: ship a reference `Contract` stack in `reforgebase/examples/reference/`, OR rewrite step 0 to derive conventions from `BaseEntity` + `BaseRepository` only.
- [001] friction `java-create-feature/SKILL.md:33-41` — same issue, same fix.

### Skeleton-only implementations

- [001] friction `java-setup-security/SKILL.md:164` — `SpecificationBuilder` skeleton says "Read the original reference implementation for the full implementation" but no original exists in a fresh repo. Subagent had to invent the multi-path try/catch logic. Fix: inline the full body or link to a canonical reference file in reforgebase.
- [001] friction `java-setup-security/SKILL.md:145-159` — `AuthorizationLogger` lists 13 method names with one-line purposes but no signatures or bodies. Different authors will diverge on parameter types. Fix: inline full bodies.
- [001] friction `java-setup-security/SKILL.md:211-215, 217` — `PolicyEvaluator` mentions role names ("admin", "developer") and `resourceMapping` without defining the role-name constants or whether the map keys are PascalCase, lowercase, or both.

### Dev-startup blockers

- [001] **blocker** `java-init-project/SKILL.md:333` — `application-dev.properties` contains `spring.profiles.active=dev`, which Spring forbids in a profile-specific file. Silent boot failure. Fix: remove that line; profiles must be activated externally.
- [001] **blocker** `java-setup-configs/SKILL.md` (OAuth2LoginConfig) — bean depends on `ClientRegistrationRepository` which isn't auto-configured in dev. Fix: add `@Profile("!dev")` to the example.
- [001] **blocker** `java-setup-configs/SKILL.md` (Okta autoconfig interaction) — `okta.oauth2.issuer` default placeholder URL causes Okta's env-post-processor to make an HTTP call at boot, blocking startup until a valid OIDC issuer is set. Document explicitly OR default `dev` profile to a working issuer (e.g. `https://accounts.google.com`).

### Silent-failure traps

- [001] friction `java-create-feature/SKILL.md:104` — `EntityUpdater.updateFields(dto, entity)` uses reflection by field name. If DTO uses `Boolean` (for null-skip semantics) but entity uses primitive `boolean`, reflection silently no-ops. Partial updates of those fields do nothing without any error. Fix: warn explicitly in step 2.

### Ambiguities

- [001] friction `java-create-feature/SKILL.md:105` — DEACTIVATE path says `setState(DISABLED)` but unclear whether to also flip a domain `active`/`enabled` field on the entity. Pick one convention and state it.
- [001] friction `java-setup-configs/SKILL.md` (RedisSessionConfig) — hardcodes cookie name `APP_SESSION` despite `java-init-project`'s properties using `${SESSION_COOKIE_NAME:...}`. Cross-file coupling that requires the author to remember substitution. Fix: use `@Value("${server.servlet.session.cookie.name:APP_SESSION}")`.

### Polish

- [001] polish `java-setup-docker/SKILL.md` (docker-compose.dev.yml) — `version: '3.8'` is obsolete in Compose v2; produces warning. Drop it.
- [001] polish `java-setup-docker/SKILL.md` (V1__Initial_Migration.sql) — empty migrations fail Flyway 11. Add `SELECT 1;` placeholder OR default dev profile to `spring.flyway.enabled=false`.

### Inter-skill contract gaps

- [001] friction (cross-cutting) — Skills are coupled in non-obvious ways (`java-create-feature` assumes `BaseRepository<E, UUID>` from bootstrap; `java-setup-configs` assumes property names from `java-init-project`). Fix: add a top-level "contracts" document under `reforgebase/docs/` enumerating the symbols each skill exposes/consumes.

## Closed

(none yet)

## How to add findings

When a new test surfaces an issue:

1. Add a bullet under "Open" with the test number, severity, skill file + line, and one-sentence summary.
2. If it duplicates an existing entry, just append the test number to the bullet's prefix (e.g. `[001, 002]`).
3. Once a finding is fixed upstream in `reforgebase`, move the bullet to "Closed" with the PR / commit reference.
