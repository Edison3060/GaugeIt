-- V4: additive synthetic-only immutable import attempt metadata. Never store source JSON bytes.
-- PostgreSQL 16, local GaugeIt tenant only; no real PatchIt schema is accepted.
CREATE TABLE snapshot_import_attempts (
    attempt_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    source_namespace VARCHAR(128) NOT NULL,
    snapshot_id VARCHAR(128) NOT NULL,
    payload_sha256 CHAR(64) NOT NULL,
    outcome VARCHAR(16) NOT NULL,
    attempted_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    synthetic BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT attempt_snapshot_fk FOREIGN KEY (tenant_id, snapshot_id)
        REFERENCES imported_snapshots (tenant_id, snapshot_id),
    CONSTRAINT attempt_source_only_provisional CHECK (source_namespace = 'PatchIt-mock'),
    CONSTRAINT attempt_sha256_lowerhex CHECK (payload_sha256 ~ '^[0-9a-f]{64}$'),
    CONSTRAINT attempt_known_outcome CHECK (outcome IN ('IMPORTED', 'DUPLICATE', 'CONFLICT')),
    CONSTRAINT attempt_synthetic_only CHECK (synthetic IS TRUE),
    CONSTRAINT attempt_snapshot_nonempty CHECK (length(trim(snapshot_id)) > 0)
);
CREATE INDEX snapshot_import_attempts_by_identity
    ON snapshot_import_attempts (tenant_id, source_namespace, snapshot_id, attempted_at, attempt_id);

CREATE FUNCTION deny_import_attempt_mutation() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'immutable snapshot_import_attempts cannot be updated or deleted'
        USING ERRCODE = '23514';
END;
$$ LANGUAGE plpgsql;
CREATE TRIGGER snapshot_import_attempts_immutable
    BEFORE UPDATE OR DELETE ON snapshot_import_attempts
    FOR EACH ROW EXECUTE FUNCTION deny_import_attempt_mutation();
