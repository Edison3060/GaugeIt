CREATE TABLE synthetic_report_revisions (
    tenant_id UUID NOT NULL,
    revision_id UUID NOT NULL,
    report_year INTEGER NOT NULL CHECK (report_year BETWEEN 1 AND 9998),
    report_quarter INTEGER NOT NULL CHECK (report_quarter BETWEEN 1 AND 4),
    template_revision INTEGER NOT NULL CHECK (template_revision > 0),
    snapshot_id VARCHAR(128) NOT NULL,
    baseline_snapshot_id VARCHAR(128),
    sha256 VARCHAR(64) NOT NULL CHECK (sha256 ~ '^[a-f0-9]{64}$'),
    html_bytes BYTEA NOT NULL CHECK (octet_length(html_bytes) BETWEEN 1 AND 32768),
    staged_by VARCHAR(100) NOT NULL CHECK (length(trim(staged_by)) > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (tenant_id, revision_id),
    UNIQUE (tenant_id, revision_id, sha256, staged_by),
    UNIQUE (tenant_id, report_year, report_quarter, sha256),
    FOREIGN KEY (tenant_id, snapshot_id) REFERENCES imported_snapshots (tenant_id, snapshot_id),
    FOREIGN KEY (tenant_id, baseline_snapshot_id) REFERENCES imported_snapshots (tenant_id, snapshot_id),
    CHECK (baseline_snapshot_id IS NULL OR baseline_snapshot_id <> snapshot_id)
);

CREATE TABLE synthetic_report_reviews (
    tenant_id UUID NOT NULL,
    revision_id UUID NOT NULL,
    sha256 VARCHAR(64) NOT NULL,
    staged_by VARCHAR(100) NOT NULL,
    reviewer VARCHAR(100) NOT NULL CHECK (length(trim(reviewer)) > 0 AND reviewer <> staged_by),
    reviewed_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (tenant_id, revision_id),
    FOREIGN KEY (tenant_id, revision_id, sha256, staged_by)
        REFERENCES synthetic_report_revisions (tenant_id, revision_id, sha256, staged_by)
);

CREATE FUNCTION deny_synthetic_report_mutation() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'immutable synthetic report archive records cannot be updated or deleted'
        USING ERRCODE = '23514';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER synthetic_report_revision_immutable
    BEFORE UPDATE OR DELETE ON synthetic_report_revisions
    FOR EACH ROW EXECUTE FUNCTION deny_synthetic_report_mutation();

CREATE TRIGGER synthetic_report_review_immutable
    BEFORE UPDATE OR DELETE ON synthetic_report_reviews
    FOR EACH ROW EXECUTE FUNCTION deny_synthetic_report_mutation();
