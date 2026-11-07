# Session 03 backend and persistence readiness (in progress)

## Baseline, 2026-11-07
- Controller: Session 03 JR-021–030; phase-02 STACKED from phase-01 at `3e9f36132cdb2fa7165cf6d33863dafbfb89c98f`, not accepted or merged.
- JR-021 actual GitHub tree: 83 items, no backend source/pom.xml/migration. The Compose/Caddy files are scaffolds and are not health evidence.
- Local runtime: OpenJDK 21.0.12 available; Maven, Docker, psql absent (shell exit 127). CI jobs with real Maven/PostgreSQL required; never substitute static inspection for successful build.
- Upstream genuine PatchIt `posture-metrics.json` still absent, use synthetic-only fixtures; no network integration or certification.
- Pending security/approvals: privacy/tenant role/retention, producer schema, denominator/method, control evidence. No public data APIs or deployment. No production grants claimed.

## Scope
JR-021–025: Java backend/start/readiness, including database-fail-closed behavior. JR-026–030: versioned PostgreSQL Flyway baseline schema with tenant-scoped immutable snapshot provenance and candidate/reviewed mappings; test new and repeated migration, duplicate identity and unknown schema version rejection.
