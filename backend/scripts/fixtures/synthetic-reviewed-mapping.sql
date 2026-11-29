INSERT INTO synthetic_control_mappings
    (mapping_id, tenant_id, snapshot_id, framework_id, edition, control_id, proposer_ref, created_at,
     review_state, reviewer_ref, reviewed_at, review_rationale)
VALUES
    ('9b566cab-7d87-4d4c-9a60-00e6a3aa9e01', :'tenant', 'mttr-q1', 'ISO-27001', '2022', 'A.8.8',
     'fixture_ciso', '2026-04-03T11:00:00Z', 'REVIEWED', 'fixture_reviewer',
     '2026-04-03T12:00:00Z', 'AGGREGATE_SIGNAL_RELEVANT');
