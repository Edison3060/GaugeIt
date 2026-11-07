# GaugeIt

**Status (2026-11-07): provisional Phase 02 backend exists, not a released product.** Java 21 / Spring Boot 4.1.2 backend has DB-backed health/readiness and a synthetic-only PostgreSQL16/Flyway V1 persistence schema. GitHub CI verified Maven 14/14 against ephemeral PostgreSQL and inherited Node24 reference 42/42; no authenticated business API, real PatchIt producer import, React frontend, tenant security acceptance, certification or production deployment. [Provisional reference](session-01-reference/README.md) remains in-process and fictional.

This repository is the independent **GaugeIt application** in the RES suite. It is intentionally separate from the master planning repository and the other application codebases. Each app owns its own database, and the approved baseline exchanges JSON **offline and one-way**.

## Start here

1. Read [local planning guide](planning/README.md) and the [full 240-task Junior roadmap](planning/RES-application-plan/GaugeIt%20Workspace/Project%20Info/08-junior-execution-roadmap/README.md).
2. Review the [current suite research](planning/RES-application-plan/Suite%20-%20Research%20Refresh%202026-11-02.md), the [master specification](planning/RES-application-plan/Suite%20-%20Master%20Spec.md), and [unresolved scoping choices](planning/RES-application-plan/Suite%20-%20To%20Be%20Scoped.md).
3. Read the application's Product Spec, Build Plan, HANDOFF, rules and complete Junior roadmap before writing code.
4. Develop locally on a Git branch and record evidence for JR-001–JR-240. **Do not push or deploy unless the owner explicitly authorizes it.**

The root `Caddyfile` and `docker-compose*.yml` are **unverified scaffolding**, not a functioning application. The archived July-era README remains available under `planning/RES-application-plan/GaugeIt Workspace/GaugeIt/README.md`; its references to existing CI and environment templates are historical and should not be treated as files proven to exist here.

## Session 03 provisional backend (not production)

The `backend/` Maven project starts only when `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` reference a GaugeIt-owned PostgreSQL 16 database. It binds 127.0.0.1 by default and exposes only `/actuator/health` and DB-backed `/actuator/health/readiness`. The health endpoint is not an authenticated tenant/business data API. `mvn -B -f backend/pom.xml verify` requires a real ephemeral PostgreSQL database; CI runs this against Postgres16 (https://github.com/Edison3060/GaugeIt/actions/runs/42339224150), 14 tests PASS. CI Node24 regression (https://github.com/Edison3060/GaugeIt/actions/runs/42339224260), 42 synthetic tests PASS. Do not use real producer JSON, imported customer data or expose the service publicly until later auth/privacy/release gates are accepted.

Flyway V1 creates `tenant_scopes`, `imported_snapshots` and `control_mappings` as a deliberately synthetic-only schema; unknown real producer versions fail closed. The committed `docker-compose.yml` is still historical scaffolding and currently publishes the DB on host port 5432; do **not** treat it as secure/full-stack ready. It must be restricted and verified in Phase 02 Session04 before usage on a networked host. No production deploy is authorized. Consult `docs/junior-execution/SESSION-HANDOFF.md` and the authoritative controller on `control/session-state`.
