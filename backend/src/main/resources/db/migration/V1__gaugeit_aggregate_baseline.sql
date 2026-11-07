-- V1: GaugeIt-owned synthetic-only tenant/snapshot provenance; no real PatchIt ingestion.
-- Database: PostgreSQL 16. All timestamps are absolute instants (timestamptz).
CREATE TABLE tenant_scopes (
    tenant_id UUID PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE imported_snapshots (
    tenant_id UUID NOT NULL REFERENCES tenant_scopes (tenant_id),
    snapshot_id VARCHAR(128) NOT NULL,
    source_namespace VARCHAR(128) NOT NULL,
    source_schema_version VARCHAR(96) NOT NULL,
    producer_revision VARCHAR(128) NOT NULL,
    payload_sha256 CHAR(64) NOT NULL,
    reporting_start_utc TIMESTAMPTZ NOT NULL,
    reporting_end_utc TIMESTAMPTZ NOT NULL,
    source_cutoff_utc TIMESTAMPTZ NOT NULL,
    ingested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    population_method_id VARCHAR(128) NOT NULL,
    eligible_assets BIGINT NOT NULL,
    affected_assets BIGINT NOT NULL,
    excluded_assets BIGINT NOT NULL,
    synthetic BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT imported_snapshot_identity PRIMARY KEY (tenant_id, snapshot_id),
    CONSTRAINT only_provisional_source_version CHECK (source_schema_version = 'gaugeit.patchit.provisional.0'),
    CONSTRAINT synthetic_snapshots_only CHECK (synthetic IS TRUE),
    CONSTRAINT hash_is_sha256_lowerhex CHECK (payload_sha256 ~ '^[a-f0-9]{64}$'),
    CONSTRAINT valid_reporting_window CHECK (reporting_start_utc < reporting_end_utc),
    CONSTRAINT valid_asset_counts CHECK (eligible_assets >= 0 AND affected_assets >= 0
                                         AND affected_assets <= eligible_assets AND excluded_assets >= 0),
    CONSTRAINT nonempty_snapshot_id CHECK (length(trim(snapshot_id)) > 0),
    CONSTRAINT nonempty_source CHECK (length(trim(source_namespace)) > 0
                                   AND length(trim(producer_revision)) > 0
                                   AND length(trim(population_method_id)) > 0)
);
CREATE INDEX imported_snapshots_period_by_tenant
    ON imported_snapshots (tenant_id, reporting_start_utc, reporting_end_utc);

CREATE FUNCTION deny_imported_snapshot_mutation() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'immutable imported_snapshots cannot be updated or deleted'
        USING ERRCODE = '23514';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER imported_snapshots_immutable
    BEFORE UPDATE OR DELETE ON imported_snapshots
    FOR EACH ROW EXECUTE FUNCTION deny_imported_snapshot_mutation();

CREATE TABLE control_mappings (
    mapping_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    snapshot_id VARCHAR(128) NOT NULL,
    framework_id VARCHAR(128) NOT NULL,
    framework_version VARCHAR(128) NOT NULL,
    control_id VARCHAR(128) NOT NULL,
    review_state VARCHAR(16) NOT NULL DEFAULT 'CANDIDATE',
    reviewer_ref VARCHAR(128),
    reviewed_at TIMESTAMPTZ,
    limitations TEXT NOT NULL,
    evidence_refs JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT mapping_snapshot_fk FOREIGN KEY (tenant_id, snapshot_id)
        REFERENCES imported_snapshots (tenant_id, snapshot_id),
    CONSTRAINT mapping_review_states CHECK (review_state IN ('CANDIDATE', 'REVIEWED')),
    CONSTRAINT mapping_review_evidence CHECK (
       (review_state = 'CANDIDATE' AND reviewer_ref IS NULL AND reviewed_at IS NULL)
       OR
       (review_state = 'REVIEWED' AND reviewer_ref IS NOT NULL AND length(trim(reviewer_ref)) > 0
        AND reviewed_at IS NOT NULL)
    ),
    CONSTRAINT mapping_evidence_is_array CHECK (jsonb_typeof(evidence_refs) = 'array'),
    CONSTRAINT mapping_nonempty_identifiers CHECK (
        length(trim(framework_id)) > 0 AND length(trim(framework_version)) > 0
        AND length(trim(control_id)) > 0 AND length(trim(limitations)) > 0
    )
);
CREATE INDEX control_mappings_tenant_snapshot ON control_mappings (tenant_id, snapshot_id);
