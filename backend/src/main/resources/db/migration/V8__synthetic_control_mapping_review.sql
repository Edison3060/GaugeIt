CREATE TABLE synthetic_control_mappings (
    mapping_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    snapshot_id VARCHAR(128) NOT NULL,
    framework_id VARCHAR(32) NOT NULL,
    edition VARCHAR(32) NOT NULL,
    control_id VARCHAR(24) NOT NULL,
    proposer_ref VARCHAR(100) NOT NULL CHECK (length(trim(proposer_ref)) > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    review_state VARCHAR(16) NOT NULL DEFAULT 'CANDIDATE',
    reviewer_ref VARCHAR(100),
    reviewed_at TIMESTAMPTZ,
    review_rationale VARCHAR(32),
    evidence_category VARCHAR(32) NOT NULL DEFAULT 'SYNTHETIC_AGGREGATE_POSTURE',
    CONSTRAINT synthetic_mapping_snapshot_fk FOREIGN KEY (tenant_id, snapshot_id)
        REFERENCES imported_snapshots (tenant_id, snapshot_id),
    CONSTRAINT synthetic_mapping_control_fk FOREIGN KEY (framework_id, edition, control_id)
        REFERENCES framework_control_references (framework_id, edition, control_id),
    CONSTRAINT synthetic_mapping_unique UNIQUE (tenant_id, snapshot_id, framework_id, edition, control_id),
    CONSTRAINT synthetic_mapping_evidence CHECK (evidence_category = 'SYNTHETIC_AGGREGATE_POSTURE'),
    CONSTRAINT synthetic_mapping_review CHECK (
        (review_state = 'CANDIDATE' AND reviewer_ref IS NULL AND reviewed_at IS NULL
            AND review_rationale IS NULL)
        OR
        (review_state = 'REVIEWED' AND reviewer_ref IS NOT NULL AND length(trim(reviewer_ref)) > 0
            AND reviewer_ref <> proposer_ref AND reviewed_at IS NOT NULL AND reviewed_at >= created_at
            AND review_rationale IS NOT NULL AND review_rationale = 'AGGREGATE_SIGNAL_RELEVANT')
    )
);
