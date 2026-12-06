-- V10: Allow production PatchIt posture exports (patchit-posture-export/0) alongside
-- existing synthetic provisional fixtures, and support email accounts with display/organization names.

ALTER TABLE tenant_scopes
    ADD COLUMN IF NOT EXISTS organization_name VARCHAR(120);

ALTER TABLE app_users
    ALTER COLUMN username TYPE VARCHAR(254),
    ADD COLUMN IF NOT EXISTS display_name VARCHAR(120);

ALTER TABLE app_users
    DROP CONSTRAINT IF EXISTS app_username_nonempty,
    ADD CONSTRAINT app_username_nonempty CHECK (length(trim(username)) BETWEEN 3 AND 254);

ALTER TABLE tenant_memberships
    ALTER COLUMN username TYPE VARCHAR(254);

ALTER TABLE imported_snapshots
    DROP CONSTRAINT IF EXISTS synthetic_snapshots_only,
    DROP CONSTRAINT IF EXISTS versioned_synthetic_ticket_counts,
    DROP CONSTRAINT IF EXISTS versioned_synthetic_mttr,
    ADD COLUMN IF NOT EXISTS open_critical BIGINT,
    ADD COLUMN IF NOT EXISTS open_high BIGINT,
    ADD COLUMN IF NOT EXISTS open_medium BIGINT,
    ADD COLUMN IF NOT EXISTS open_low BIGINT,
    ADD COLUMN IF NOT EXISTS open_info BIGINT,
    ADD COLUMN IF NOT EXISTS risk_accepted BIGINT,
    ADD COLUMN IF NOT EXISTS reopened_in_period BIGINT,
    ADD CONSTRAINT versioned_synthetic_ticket_counts CHECK (
        CASE
            WHEN source_schema_version = 'gaugeit.patchit.provisional.0' THEN
                num_nonnulls(ticket_population, tickets_open, tickets_verified_resolved,
                    tickets_sla_evaluated, tickets_sla_breached) = 0
            WHEN source_schema_version IN ('gaugeit.patchit.provisional.1', 'gaugeit.patchit.provisional.2') THEN
                num_nonnulls(ticket_population, tickets_open, tickets_verified_resolved,
                    tickets_sla_evaluated, tickets_sla_breached) = 5
                AND ticket_population BETWEEN 0 AND 9007199254740991
                AND tickets_open BETWEEN 0 AND ticket_population
                AND tickets_verified_resolved BETWEEN 0 AND ticket_population
                AND tickets_sla_evaluated BETWEEN 0 AND ticket_population
                AND tickets_sla_breached BETWEEN 0 AND tickets_sla_evaluated
            WHEN source_schema_version = 'patchit-posture-export/0' THEN
                num_nonnulls(ticket_population, tickets_open, tickets_verified_resolved,
                    tickets_sla_evaluated, tickets_sla_breached) = 5
                AND ticket_population BETWEEN 0 AND 9007199254740991
                AND tickets_open BETWEEN 0 AND 9007199254740991
                AND tickets_verified_resolved BETWEEN 0 AND 9007199254740991
                AND tickets_sla_evaluated BETWEEN 0 AND 9007199254740991
                AND tickets_sla_breached BETWEEN 0 AND 9007199254740991
            ELSE FALSE
        END
    ),
    ADD CONSTRAINT versioned_synthetic_mttr CHECK (
        CASE
            WHEN source_schema_version = 'gaugeit.patchit.provisional.2' THEN
                num_nonnulls(mttr_method, mttr_cohort, mttr_policy, mttr_total_seconds, mttr_resolved) = 5
                AND mttr_method IN ('synthetic-import-to-verified-v1', 'synthetic-triage-to-verified-v1')
                AND mttr_cohort IN ('synthetic-all-verified-v1', 'synthetic-standard-verified-v1')
                AND mttr_policy IN ('synthetic-policy-v1', 'synthetic-policy-v2')
                AND mttr_total_seconds BETWEEN 0 AND 9007199254740991
                AND mttr_resolved BETWEEN 0 AND tickets_verified_resolved
                AND (mttr_resolved > 0 OR mttr_total_seconds = 0)
                AND (mttr_cohort <> 'synthetic-all-verified-v1' OR mttr_resolved = tickets_verified_resolved)
            WHEN source_schema_version = 'patchit-posture-export/0' THEN
                num_nonnulls(mttr_method, mttr_cohort, mttr_policy, mttr_total_seconds, mttr_resolved) IN (0, 5)
            ELSE
                num_nonnulls(mttr_method, mttr_cohort, mttr_policy, mttr_total_seconds, mttr_resolved) = 0
        END
    );

ALTER TABLE snapshot_import_attempts
    DROP CONSTRAINT IF EXISTS attempt_synthetic_only,
    DROP CONSTRAINT IF EXISTS attempt_source_only_provisional,
    ADD CONSTRAINT attempt_source_allowed CHECK (source_namespace IN ('PatchIt-mock', 'PatchIt'));
