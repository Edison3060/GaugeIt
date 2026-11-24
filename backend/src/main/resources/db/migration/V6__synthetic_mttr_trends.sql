ALTER TABLE imported_snapshots
    ADD COLUMN mttr_method VARCHAR(64),
    ADD COLUMN mttr_cohort VARCHAR(64),
    ADD COLUMN mttr_policy VARCHAR(64),
    ADD COLUMN mttr_total_seconds BIGINT,
    ADD COLUMN mttr_resolved BIGINT,
    DROP CONSTRAINT versioned_synthetic_ticket_counts,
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
            ELSE FALSE
        END
    ),
    ADD CONSTRAINT versioned_synthetic_mttr CHECK (
        CASE WHEN source_schema_version = 'gaugeit.patchit.provisional.2' THEN
            num_nonnulls(mttr_method, mttr_cohort, mttr_policy, mttr_total_seconds, mttr_resolved) = 5
            AND mttr_method IN ('synthetic-import-to-verified-v1', 'synthetic-triage-to-verified-v1')
            AND mttr_cohort IN ('synthetic-all-verified-v1', 'synthetic-standard-verified-v1')
            AND mttr_policy IN ('synthetic-policy-v1', 'synthetic-policy-v2')
            AND mttr_total_seconds BETWEEN 0 AND 9007199254740991
            AND mttr_resolved BETWEEN 0 AND tickets_verified_resolved
            AND (mttr_resolved > 0 OR mttr_total_seconds = 0)
            AND (mttr_cohort <> 'synthetic-all-verified-v1' OR mttr_resolved = tickets_verified_resolved)
        ELSE
            num_nonnulls(mttr_method, mttr_cohort, mttr_policy, mttr_total_seconds, mttr_resolved) = 0
        END
    );
