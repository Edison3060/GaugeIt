# JR-027: Provisional GaugeIt-owned PostgreSQL snapshot and mapping schema contract

**Date:** 2026-11-07. **Owner:** GaugeIt, not PatchIt. **Reviewer:** Builder Lead technical review only. **Status:** IN REVIEW, awaiting real PatchIt schema and tenant/privacy/control approvals. **DB:** PostgreSQL 16 independent of all suite apps; Flyway V1 next JR.

## Tables and source fields

### `tenant_scopes`
- `tenant_id UUID PRIMARY KEY` (non-null): GaugeIt local tenant namespace. No real client identifiers in synthetic tests.
- `created_at TIMESTAMPTZ NOT NULL DEFAULT now()`: DB clock instant. No authentication or tenant access configured yet; Phase 03 owns authorizer. Tests use deterministic synthetic UUIDs.

### `imported_snapshots` (immutable aggregate journal)
- Composite `PRIMARY KEY(tenant_id UUID, snapshot_id VARCHAR(128))`, FK tenant_scopes. Snapshot ID is producer-namespace-scoped **per tenant**; same ID across tenants is distinct. Caller must reject changed duplicate payload; SQL duplicate key rejects all repeats until Phase 04 implements content-aware idempotent service.
- `source_namespace VARCHAR(128) NOT NULL`, `producer_revision VARCHAR(128) NOT NULL`, `source_schema_version VARCHAR(96) NOT NULL`, `payload_sha256 CHAR(64) NOT NULL` lower hex: immutable provenance references to the original offline JSON bytes. **Do not store raw customer payload or sensitive identifiers** at this stage.
- `reporting_start_utc TIMESTAMPTZ NOT NULL` inclusive, `reporting_end_utc TIMESTAMPTZ NOT NULL` exclusive, CHECK start before end. `source_cutoff_utc TIMESTAMPTZ NOT NULL` producer data cutoff, distinct from `ingested_at TIMESTAMPTZ NOT NULL DEFAULT now()`; never call ingest time data freshness.
- `population_method_id VARCHAR(128) NOT NULL` synthetic `distinct-eligible-assets-v0`; `eligible_assets BIGINT NOT NULL CHECK >= 0`, `affected_assets BIGINT NOT NULL CHECK 0<=affected<=eligible`, `excluded_assets BIGINT NOT NULL CHECK >=0`. Counts are **distinct assets**, excluded are outside denominator. No calculated percentage stored. Zero eligible is N/A, never 0%.
- `synthetic BOOLEAN NOT NULL DEFAULT TRUE CHECK (synthetic IS TRUE)`. `source_schema_version` restricted in V1 to `gaugeit.patchit.provisional.0`. SQL **must reject real/unapproved producer versions** pending signed contract and a new Flyway migration.
- Trigger rejects UPDATE/DELETE of rows to protect revision/cutoff integrity; no overwrite, source refresh produces a distinct snapshot after authorization and overlap review. Immutable trigger is independent of app role privileges.
- Missing tenant, ID, cutoff, period, payload hash, population counts or version → SQL NOT NULL/CHECK/PK failure, no partial mutation. No automatic overlap dedup in V1: Phase 04 import path will validate intervals before inserting.

### `control_mappings` (mapping record, never a certification)
- `mapping_id UUID PRIMARY KEY`, `tenant_id UUID NOT NULL`, `snapshot_id VARCHAR(128) NOT NULL`, composite FK to immutable imported_snapshots to **prevent cross-tenant mapping pointers**.
- `framework_id, framework_version, control_id VARCHAR(128) NOT NULL`; `review_state VARCHAR(16) NOT NULL` limited to `CANDIDATE` / `REVIEWED` ONLY, no `VALIDATED` or `CERTIFIED` state.
- `reviewer_ref VARCHAR(128) NULL`, `reviewed_at TIMESTAMPTZ NULL`, `limitations TEXT NOT NULL`; CHECK that reviewed state has reviewer & timestamp, candidate has neither. `evidence_refs JSONB NOT NULL DEFAULT '[]'` array, optional synthetic references only. Review state alone is NOT evidence of control implementation. No public mapping endpoint without future verified actor rights.
- A constraint cannot verify the reviewer actually holds a role, signed evidence, framework edition or source scope. These stay OPEN for Phase 03/08. This version does not grant a certification assertion column.

## Fixture and validation scenarios
- Use only the synthetic source example: tenant `00000000-0000-4000-8000-000000000001`, snapshot `synthetic-q1`, window 2026-01-01T00:00:00Z inclusive to 2026-04-01T00:00:00Z exclusive, cutoff 2026-04-02T00:00:00Z, 3 eligible-affected of 10 eligible, 2 excluded. Expected reference rate **3/10 = 30%** when not privacy-suppressed. Source age at 2026-04-03T00:00Z = 86400 seconds. All values fiction, not actual customer posture.
- Positive: V1 fresh migration, same migration re-run no new DDL, insert/read exact numeric + cutoff timestamps, distinct tenant same ID allowed; mapping candidate linked to same tenant/snapshot.
- Negative: same tenant/snapshot ID duplicate → unique violation, negative count → check violation, wrong tenant foreign key → violation, unknown schema version → check failure, update/delete snapshot → trigger error, invalid window → check failure, mapping cross tenant → FK violation, validated mapping → check failure. Flyway unknown future migration → `validate` failure in isolated throwaway test schema, no production data operations.

## Limits and release gates
- No real PatchIt bytes, approved schema, tenant/identity policy, privacy/retention/minimum cohort or reviewed framework evidence. This design is provisional, swappable under future migration. PostgreSQL service on CI test container only. No claims of true importer functionality, tenant row-level authorization, overlap policy enforcement or certification. Required original contract signatures are missing, hence JR-027 IN REVIEW.
