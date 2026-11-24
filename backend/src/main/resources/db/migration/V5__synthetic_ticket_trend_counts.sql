ALTER TABLE imported_snapshots
    ADD COLUMN ticket_population BIGINT,
    ADD COLUMN tickets_open BIGINT,
    ADD COLUMN tickets_verified_resolved BIGINT,
    ADD COLUMN tickets_sla_evaluated BIGINT,
    ADD COLUMN tickets_sla_breached BIGINT,
    DROP CONSTRAINT only_provisional_source_version,
    ADD CONSTRAINT versioned_synthetic_ticket_counts CHECK (
        CASE source_schema_version
            WHEN 'gaugeit.patchit.provisional.0' THEN
                num_nonnulls(ticket_population, tickets_open, tickets_verified_resolved,
                    tickets_sla_evaluated, tickets_sla_breached) = 0
            WHEN 'gaugeit.patchit.provisional.1' THEN
                num_nonnulls(ticket_population, tickets_open, tickets_verified_resolved,
                    tickets_sla_evaluated, tickets_sla_breached) = 5
                AND ticket_population BETWEEN 0 AND 9007199254740991
                AND tickets_open BETWEEN 0 AND ticket_population
                AND tickets_verified_resolved BETWEEN 0 AND ticket_population
                AND tickets_sla_evaluated BETWEEN 0 AND ticket_population
                AND tickets_sla_breached BETWEEN 0 AND tickets_sla_evaluated
            ELSE FALSE
        END
    );
