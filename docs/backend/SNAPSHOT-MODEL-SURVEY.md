# JR-031 | Snapshot domain and repository inventory (2026-11-08T09:54:03.886Z)

Owner: GaugeIt backend, `backend/src/main/java/io/muzoo/ssc/gaugeit/domain/` plus package `repository/`. Reviewer: Builder Lead code/source survey; not producer or privacy owner approval.

## Observed
- Actual `work/gaugeit-phase-02` tree: 115 paths, V1 Flyway `imported_snapshots` tenant/snapshot composite key, snapshot provenance, UTC start/end/source cutoff, BIGINT eligible/affected/excluded and synthetic-only version `gaugeit.patchit.provisional.0`. No domain Java types, repository, customer API or release frontend yet.
- Source V1 `source_schema_version` and `synthetic` constraints deny real producer versions; immutable update/delete trigger. Existing `SnapshotPersistenceTest` uses 3/10, excluded 2, Q1 2026 and cutoff 2026-04-02 UTC; original CI https://github.com/Edison3060/GaugeIt/actions/runs/42339224150 14/14 passed (2026-11-07).
- Local 2026-11-08 Java compiler 21.0.12.1; Maven, Docker, psql not installed, each executable lookup fails. Python baseline 3/10 = 30% ran exit 0, not persistence evidence.

## Dependencies, decisions, abuse cases
- JR-032: Specify immutable typed snapshot, metric counts, method identifier, timezone UTC-only for provisional source, reporting window [start,end), source cutoff distinct from ingest time, source SHA256, synthetic flag. Choose provisional V2 DB migration for explicit UTC timezone storage; retain V1 history.
- JR-033–035: Implement JDBC repository with strict per-tenant IDs and no exposed customer endpoint; compile/test with CI Postgres16. Deny negative counts, affected > eligible, invalid intervals, illegal hash/version and nonfinite percentage input (Java BigDecimal never admits NaN/Infinity). Zero eligible => null/N/A, not 0%.
- JR-036–040: Replace unsafe Compose host DB binding; document bounded pagination, JSON error contract, fail-closed secrets. No bypass to production authentication.
- External approval still PENDING: PatchIt producer-owned signed schema/real fixture, tenant and role mapping, data privacy/retention/cohort thresholds, framework reviewer and Phase01/02 phase acceptance. Do not call local synthetic contract interoperability proof or certification.
