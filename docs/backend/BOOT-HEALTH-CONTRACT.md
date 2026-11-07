# GaugeIt bootstrap and readiness contract (JR-022, provisional, 2026-11-07)

**Owner:** GaugeIt backend under `backend/`, package `io.muzoo.ssc.gaugeit`. **Reviewer:** Builder Lead technical self-review, *not* product owner sign-off. **Status:** implementation contract, IN REVIEW pending authenticated application and upstream/owner policy gates.

## Runtime and versions
Java 21 LTS, Maven, Spring Boot 4.1.2 GA. Use Boot-managed compatible dependencies. Spring 3.5.16 is last OSS release in 3.5.x (not a maintained choice). PostgreSQL 16 only, Flyway schema versioning, no H2 substitution, no frontend yet.

## Runtime inputs (all secrets external)
- `SPRING_DATASOURCE_URL` required; JDBC PostgreSQL URL, points to GaugeIt-owned database only. Missing/invalid URL must fail startup.
- `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` required in deployment/CI (no defaults or committed credentials).
- `GAUGEIT_BIND_ADDRESS` optional, defaults `127.0.0.1`; no public listening default. `SERVER_PORT` optional, defaults `8080`.
- No PatchIt network calls, no imported secrets, no synthetic consent as authentication. `ddl-auto=validate`, Flyway migrations before serving traffic.

## HTTP model
- `GET /actuator/health`: `200 application/vnd.spring-boot.actuator.v3+json` or JSON, object `{\"status\":\"UP\"}` when service health is UP, or `503` with `{\"status\":\"DOWN\"}` for unhealthy components. Do not expose DB passwords, JDBC URLs, stack traces, or customer metrics.
- `GET /actuator/health/readiness`: readiness group includes `readinessState` and `db`. `200` + UP only when ready and JDBC ping healthy; non-UP must not yield a healthy readiness claim.
- No tenant/snapshot/control/report endpoints in Session 03, no unapproved reports/claims, only health exposed by actuator.
- This endpoint carries no tenant, denominator, source cutoff, or reporting time series. Those apply to snapshots only and are not inferred by readiness.

## Synthetic input examples and expected/invalid behavior
1. CI ephemeral PostgreSQL 16, intentionally empty DB, valid credentials: Flyway applies V1; application starts and readiness JSON reports `status=UP`; no customer data. Test with JUnit/HTTP and Maven.
2. Same DB, unchanged migrations, repeated boot: Flyway validates existing version, no duplicate rows; readiness UP.
3. No database/URL, wrong credentials, unreachable DB or malformed config: boot startup fails or readiness non-UP with 503; never report UP. No source imports attempted.
4. Unknown migration version: Flyway validation must fail, not stamp production valid. No destructive cleanup on a real DB.

**Provenance:** synthetic-only health fixture and repository config. Genuine producer JSON remains pending as unrelated import-phase proof; no actual PatchIt fixture has been supplied. Health timestamps, if surfaced by platform, are not reporting windows and do not authorize posture metrics.

**Review debt:** credentials/host and public ingress deployment plan, real tenant/auth privacy, production operations approval, CI real Postgres verification, source-controlled test logs and release gates. Boot GA announcement https://spring.io/blog/2026/10/23/spring-boot-4-1-2-available-now ; Boot 3.5 OSS end https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now checked 2026-11-07.
