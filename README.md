# reforgebase-anvil

> Effectiveness test bed for `alqvimia-labs/reforgebase` v0.2 skills.

Not a real product. Used to scaffold a fresh Spring Boot project from the `skills/java/` suite and then port one entity from Alqvimia's Supabase to verify the kit works end-to-end. May graduate into `reforgebase/examples/alqvimia/` once findings are written up.

## Provenance

- Spring Boot 3 / Java 21 / Maven scaffold from `java-init-project` + `java-bootstrap-project` (reforgebase commit `dca5d24`)
- First entity `Energy` from `alqvimia-platform/apps/energias/sql/`
- Generated 2026-05-24 on Sun (Java 21.0.10, Maven 3.8.7, Docker 29.4.1)

## Verification gates

| Gate | Pass criterion |
|---|---|
| Init  | `mvn -q compile` exits 0 |
| Bootstrap | `mvn -q compile` exits 0, `docker compose up -d` brings up postgres + redis, `/actuator/health` returns `{"status":"UP"}` |
| Feature | `mvn -q compile` exits 0 after feature is scaffolded, `/api/energies` route is wired |

Results in `REPORT.md`.
