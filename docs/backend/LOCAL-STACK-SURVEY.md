# JR-036 | Local stack and backend HTTP contract inventory (2026-11-08T10:01:23.954Z)

Owner GaugeIt root Compose + backend/web + docs/api; reviewer Builder Lead. Status DONE for evidence-backed survey, **not** environment acceptance.

## Verified source inventory
- Actual branch `work/gaugeit-phase-02`: `docker-compose.yml` (historical): postgres:16-alpine, `ports: [\"5432:5432\"]` publishes DB on all host interfaces; `backend` and `frontend` listed under app profile, but **neither Dockerfile exists and frontend implementation absent**. Backend host publish `8080:8080` is also public if started. DB and backend credentials interpolated from env but no `.env.example` file exists. Current app defaults `GAUGEIT_BIND_ADDRESS=127.0.0.1`; a container bridge needs explicit bind 0.0.0.0 inside the container, with Docker host port restricted to 127.0.0.1.
- `docker-compose.prod.yml` and Caddyfile are historical templates, not approved production deployment, and refer to absent frontend. Do not run or advertise them. Existing Actions `backend-postgres.yml` builds Java21, tests PostgreSQL16 and checks readiness/missing DB, but does not validate local Compose or a customer business API.
- No `backend/web/`, `docs/api/`, authenticated controller or real PatchIt import API. Internal `repository/SnapshotRepository.java` is tenant-parameterized but is NOT an authorization boundary; Phase03 owns real tenant auth and controls.

## Proposed safe, reversible JR-037–040 choice
- Replace local compose with **DB and backend only**, explicitly versioned `app` profile for backend; no placeholder frontend build. Local host Postgres loopback only, preferably no exposed DB at all; choose loopback `127.0.0.1:${POSTGRES_HOST_PORT:-15432}:5432` for optional local psql tests, backend loopback host `127.0.0.1:${GAUGEIT_HOST_PORT:-8080}:8080`; both local only. Required variables `POSTGRES_DB/USER/PASSWORD` fail closed with Compose `:?error`, no committed credentials. Use nonroot multi-stage Java21 backend Dockerfile and explicit container bind 0.0.0.0; no production paths or raw source access.
- `/api/v1/contract` only returns static provisional capability + validated bounded page parameters, **not customer metrics**; `/api/v1/snapshots` fail closed 403 until auth. Bounded JSON error envelope rejects invalid inputs with no stack trace. `/actuator/health/readiness` keeps DB-backed probes. Human policy still unsigned.

## Evidence, expected/actual, pending
- Four source/tree assertions: unsecured legacy DB bind TRUE; absent Dockerfile/frontend TRUE; production override references missing UI TRUE; backend default local bind TRUE. GitHub tree inspection and file read, not Docker run. Local `docker` absent (exit127); real CI Compose config/up and HTTP rejection tests planned. Earlier JR-033/034 CI failed due V2 rank test, corrected JR-035 and final CI pending. No producer export, tenant roles, privacy threshold or release approval.
