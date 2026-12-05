BEGIN TRANSACTION ISOLATION LEVEL REPEATABLE READ READ ONLY;

WITH migration AS (
    SELECT string_agg(version, ',' ORDER BY installed_rank) = '1,2,3,4,5,6,7,8,9'
           AND bool_and(success AND version IS NOT NULL AND checksum IS NOT NULL)
           AND encode(sha256(convert_to(
               string_agg(version || ':' || checksum, ',' ORDER BY installed_rank), 'UTF8')), 'hex')
               = :'schema_sha' AS valid
    FROM flyway_schema_history
), snapshot AS (
    SELECT *
    FROM imported_snapshots
    WHERE tenant_id = :'tenant'::uuid AND snapshot_id = 'mttr-q1' AND synthetic
      AND source_namespace = 'PatchIt-mock'
      AND source_schema_version = 'gaugeit.patchit.provisional.2'
      AND producer_revision = 'synthetic-trend-v1'
      AND payload_sha256 = :'source_sha'
      AND reporting_timezone = 'UTC'
      AND reporting_start_utc = '2026-01-01T00:00:00Z'::timestamptz
      AND reporting_end_utc = '2026-04-01T00:00:00Z'::timestamptz
      AND source_cutoff_utc = '2026-04-02T00:00:00Z'::timestamptz
      AND population_method_id = 'distinct-eligible-assets-v0'
      AND affected_assets = 3 AND eligible_assets = 10 AND excluded_assets = 2
      AND tickets_sla_breached = 2 AND tickets_sla_evaluated = 8
      AND mttr_total_seconds = 5400 AND mttr_resolved = 3
), journal AS (
    SELECT 1
    FROM snapshot_import_attempts a JOIN snapshot s USING (tenant_id, snapshot_id, payload_sha256)
    WHERE a.synthetic AND a.outcome = 'IMPORTED'
), mapping AS (
    SELECT 1
    FROM synthetic_control_mappings JOIN snapshot USING (tenant_id, snapshot_id)
    WHERE mapping_id = '9b566cab-7d87-4d4c-9a60-00e6a3aa9e01'::uuid
      AND framework_id = 'ISO-27001' AND edition = '2022' AND control_id = 'A.8.8'
      AND review_state = 'REVIEWED' AND proposer_ref = 'fixture_ciso'
      AND reviewer_ref = 'fixture_reviewer' AND review_rationale = 'AGGREGATE_SIGNAL_RELEVANT'
      AND reviewed_at = '2026-04-03T12:00:00Z'::timestamptz
), report AS (
    SELECT 1
    FROM synthetic_report_revisions r
    JOIN synthetic_report_reviews USING (tenant_id, revision_id, sha256, staged_by)
    WHERE tenant_id = :'tenant'::uuid AND revision_id = :'revision'::uuid
      AND snapshot_id = 'mttr-q1' AND report_year = 2026 AND report_quarter = 1
      AND baseline_snapshot_id IS NULL AND template_revision = 1
      AND sha256 = :'report_sha' AND encode(sha256(r.html_bytes), 'hex') = :'report_sha'
      AND staged_by = 'fixture_ciso' AND reviewer = 'fixture_reviewer'
      AND reviewed_at = :'reviewed_at'::timestamptz AND reviewed_at >= created_at
), protections AS (
    SELECT count(*) = 4 AS valid
    FROM (VALUES ('imported_snapshots', 'imported_snapshots_immutable'),
                 ('snapshot_import_attempts', 'snapshot_import_attempts_immutable'),
                 ('synthetic_report_revisions', 'synthetic_report_revision_immutable'),
                 ('synthetic_report_reviews', 'synthetic_report_review_immutable'))
         AS required(table_name, trigger_name)
    JOIN pg_trigger t ON t.tgrelid = to_regclass('public.' || required.table_name)
        AND t.tgname = required.trigger_name AND t.tgenabled = 'O' AND NOT t.tgisinternal
)
SELECT CASE
    WHEN (SELECT valid FROM migration) IS NOT TRUE THEN 'SCHEMA_MISMATCH'
    WHEN NOT EXISTS (SELECT 1 FROM report) THEN 'REVIEWED_REPORT_MISMATCH'
    WHEN (SELECT count(*) FROM imported_snapshots) <> 1
      OR (SELECT count(*) FROM snapshot) <> 1
      OR (SELECT count(*) FROM snapshot_import_attempts) <> 1
      OR (SELECT count(*) FROM journal) <> 1
      OR NOT EXISTS (SELECT 1 FROM mapping)
      OR (SELECT valid FROM protections) IS NOT TRUE THEN 'EVIDENCE_MISMATCH'
    ELSE 'SYNTHETIC_RECOVERY_VERIFIED'
END;

COMMIT;
