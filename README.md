# GaugeIt

**Status (2026-11-11): Phase 03B provisional backend and React test-only shell, NOT a released product.** Java21/Spring Boot4.1.2/PostgreSQL16 Flyway V1–V3 backend now has session/CSRF, tenant-guarded synthetic-only preview OFF by default, bounded HTTP and a root `frontend/` React/Vite accessible routing prototype with no live data or report downloads. Actual Actions Java41/41, React DOM8/8, synthetic Node42/42 PASS and isolated Compose security PASS. Original user/privacy, genuine PatchIt producer JSON, real browser/HTTPS, independent security/release acceptance and certification remain unapproved. See [Session06 readiness](docs/junior-execution/SESSION-06-READINESS.md) for exact evidence and historical failures; [provisional reference](session-01-reference/README.md) remains fictional.

This repository is the independent **GaugeIt application** in the RES suite. It is intentionally separate from the master planning repository and the other application codebases. Each app owns its own database, and the approved baseline exchanges JSON **offline and one-way**.

## Start here

1. Read [local planning guide](planning/README.md) and the [full 240-task Junior roadmap](planning/RES-application-plan/GaugeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/README.md).
2. Review the [current suite research](planning/RES-application-plan/Suite%20-%20Research%20Refresh%202026-11-02.md), the [master specification](planning/RES-application-plan/Suite%20-%20Master%20Spec.md), and [unresolved scoping choices](planning/RES-application-plan/Suite%20-%20To%20Be%20Scoped.md).
3. Read the application's Product Spec, Build Plan, HANDOFF, rules and complete Junior roadmap before writing code.
4. Develop locally on a Git branch and record evidence for JR-001–JR-240. **Do not push or deploy unless the owner explicitly authorizes it.**

The root `Caddyfile` is a historical unapproved production template; `docker-compose.yml` now defines a local-only backend/database profile. Production deployment is not authorized. The archived July-era README remains available under `planning/RES-application-plan/GaugeIt Workspace/GaugeIt/README.md`; its references to existing CI and environment templates are historical and should not be treated as files proven to exist here.

## Session 03 provisional backend (not production)

The `backend/` Maven project starts only when `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` reference a GaugeIt-owned PostgreSQL 16 database. It binds 127.0.0.1 by default and exposes only `/actuator/health` and DB-backed `/actuator/health/readiness`. The health endpoint is not an authenticated tenant/business data API. `mvn -B -f backend/pom.xml verify` requires a real ephemeral PostgreSQL database; CI runs this against Postgres16 (https://github.com/Edison3060/GaugeIt/actions/runs/42339224150), 14 tests PASS. CI Node24 regression (https://github.com/Edison3060/GaugeIt/actions/runs/42339224260), 42 synthetic tests PASS. Do not use real producer JSON, imported customer data or expose the service publicly until later auth/privacy/release gates are accepted.

Flyway V1 creates `tenant_scopes`, `imported_snapshots` and `control_mappings` as a deliberately synthetic-only schema; unknown real producer versions fail closed. The revised `docker-compose.yml` restricts both database and backend host bindings to 127.0.0.1. Runtime Compose verification belongs to Phase02 Session04 CI; this is NOT production approval. `docker-compose.prod.yml` is intentionally disabled and the old Caddyfile is not a launch recipe. Consult `docs/junior-execution/SESSION-HANDOFF.md` and the authoritative controller on `control/session-state`.

## Session 04 local-only backend (synthetic fixtures, NOT deployment)

1. Copy `.env.example` to ignored `.env` and set a **unique nonempty** local `POSTGRES_PASSWORD`; do not commit or reuse production credentials.
2. From a trusted local host with Docker Compose, run `docker compose --profile app config --quiet` to validate; `docker compose --profile app up --build -d db backend` starts PostgreSQL16 and the Java backend. Both published host ports use 127.0.0.1 by default (DB 15432, backend 8080), not public interfaces.
3. Local `GET http://127.0.0.1:8080/actuator/health/readiness` reports DB-backed UP only when healthy. `GET /api/v1/contract?limit=10&offset=0` returns **static** contract metadata without customer data, `GET /api/v1/snapshots` always returns 403 until real tenant/auth/privacy is accepted. Incorrect pagination returns a fixed 400 envelope. Never treat this as a working authenticated importer or reporting API.
4. Stop local ephemeral services via `docker compose --profile app down`. Preserve any real database volume; `down -v` is CI-only for disposable fixtures and must not be used on customer data. Do not run `docker-compose.prod.yml` or expose Caddy publicly.

GitHub Actions `.github/workflows/backend-postgres.yml` runs Java21/PostgreSQL16 Maven and isolated Compose HTTP tests (when successful; see session logs for actual run IDs). Signed PatchIt producer fields, real auth/tenant scoping, privacy thresholds, compliance mappings and phase acceptance remain pending. Never deploy to production.
