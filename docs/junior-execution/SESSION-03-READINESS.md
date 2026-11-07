# Session 03 backend and persistence readiness (in progress)

## Baseline, 2026-11-07
- Controller: Session 03 JR-021–030; phase-02 STACKED from phase-01 at `3e9f36132cdb2fa7165cf6d33863dafbfb89c98f`, not accepted or merged.
- JR-021 actual GitHub tree: 83 items, no backend source/pom.xml/migration. The Compose/Caddy files are scaffolds and are not health evidence.
- Local runtime: OpenJDK 21.0.12 available; Maven, Docker, psql absent (shell exit 127). CI jobs with real Maven/PostgreSQL required; never substitute static inspection for successful build.
- Upstream genuine PatchIt `posture-metrics.json` still absent, use synthetic-only fixtures; no network integration or certification.
- Pending security/approvals: privacy/tenant role/retention, producer schema, denominator/method, control evidence. No public data APIs or deployment. No production grants claimed.

## Scope
JR-021–025: Java backend/start/readiness, including database-fail-closed behavior. JR-026–030: versioned PostgreSQL Flyway baseline schema with tenant-scoped immutable snapshot provenance and candidate/reviewed mappings; test new and repeated migration, duplicate identity and unknown schema version rejection.

## JR-024 real normal path, 2026-11-07T04:29:48.032Z
- GitHub Actions run 42338611617 on `8f27e58`: Java 21 + Boot 4.1.2 Maven verify BUILD SUCCESS, 1/1 JUnit; PostgreSQL 16 startup and health/readiness on loopback reports UP; unknown/env routes not exposed. Source: https://github.com/Edison3060/GaugeIt/actions/runs/42338611617 . No snapshot persisted, no real PatchIt, no UI or denominator comparison (in review).

## JR-030 negative cases staged 2026-11-07T04:34:42.484Z
- Isolated schema unknown applied Flyway V999, duplicate composite key, unapproved producer version, negative count, invalid period, UPDATE/DELETE immutable records, cross-tenant mapping and pseudo-validated mapping: 9 JUnit assertions staged. CI expected to run against ephemeral PostgreSQL 16. No production alterations; real source/auth/retention and phase gates remain outstanding.
