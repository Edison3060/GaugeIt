package io.muzoo.ssc.gaugeit;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SnapshotConstraintsTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;

    private UUID tenant() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", id);
        return id;
    }

    private void snapshot(UUID id, String name, String version, long affected, boolean windowValid) {
        Timestamp start = Timestamp.from(Instant.parse("2026-01-01T00:00:00Z"));
        Timestamp end = Timestamp.from(Instant.parse(
            windowValid ? "2026-04-01T00:00:00Z" : "2025-12-31T00:00:00Z"));
        jdbc.update("""
            INSERT INTO imported_snapshots (
                tenant_id, snapshot_id, source_namespace, source_schema_version, producer_revision,
                payload_sha256, reporting_start_utc, reporting_end_utc, source_cutoff_utc,
                population_method_id, eligible_assets, affected_assets, excluded_assets, synthetic
            ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """, id, name, "PatchIt-mock", version, "synthetic-revision",
            "a".repeat(64), start, end, Timestamp.from(Instant.parse("2026-04-02T00:00:00Z")),
            "distinct-eligible-assets-v0", 10L, affected, 2L, true);
    }

    @Test @Transactional
    void sameTenantAndSnapshotIdCannotBeImportedTwice() {
        UUID id = tenant();
        snapshot(id, "same", "gaugeit.patchit.provisional.0", 3, true);
        assertThrows(DataAccessException.class,
            () -> snapshot(id, "same", "gaugeit.patchit.provisional.0", 3, true));
    }

    @Test @Transactional
    void unknownProducerSchemaVersionIsDeniedAtDatabaseBoundary() {
        UUID id = tenant();
        assertThrows(DataAccessException.class,
            () -> snapshot(id, "bad-version", "unapproved-real-v7", 3, true));
    }

    @Test @Transactional
    void negativeCountsCannotBeInserted() {
        UUID id = tenant();
        assertThrows(DataAccessException.class,
            () -> snapshot(id, "negative", "gaugeit.patchit.provisional.0", -1, true));
    }

    @Test @Transactional
    void invalidReportingIntervalCannotBeInserted() {
        UUID id = tenant();
        assertThrows(DataAccessException.class,
            () -> snapshot(id, "reversed", "gaugeit.patchit.provisional.0", 3, false));
    }

    @Test @Transactional
    void immutableSnapshotCannotBeUpdated() {
        UUID id = tenant();
        snapshot(id, "immutable", "gaugeit.patchit.provisional.0", 3, true);
        assertThrows(DataAccessException.class,
            () -> jdbc.update("UPDATE imported_snapshots SET affected_assets = 0 WHERE tenant_id = ? AND snapshot_id = ?",
                id, "immutable"));
    }

    @Test @Transactional
    void immutableSnapshotCannotBeDeleted() {
        UUID id = tenant();
        snapshot(id, "immutable-delete", "gaugeit.patchit.provisional.0", 3, true);
        assertThrows(DataAccessException.class,
            () -> jdbc.update("DELETE FROM imported_snapshots WHERE tenant_id = ? AND snapshot_id = ?",
                id, "immutable-delete"));
    }

    @Test @Transactional
    void mappingCannotPointToAnotherTenantsSnapshot() {
        UUID owner = tenant();
        UUID attacker = tenant();
        snapshot(owner, "same-ref", "gaugeit.patchit.provisional.0", 3, true);
        assertThrows(DataAccessException.class, () -> jdbc.update("""
            INSERT INTO control_mappings(mapping_id, tenant_id, snapshot_id, framework_id,
               framework_version, control_id, review_state, limitations)
            VALUES (?, ?, ?, 'Example-Framework', 'draft-v0', 'EX-1', 'CANDIDATE', 'Synthetic only')
            """, UUID.randomUUID(), attacker, "same-ref"));
    }

    @Test @Transactional
    void validatedOrCertifiedMappingStateIsRejected() {
        UUID owner = tenant();
        snapshot(owner, "no-cert", "gaugeit.patchit.provisional.0", 3, true);
        assertThrows(DataAccessException.class, () -> jdbc.update("""
            INSERT INTO control_mappings(mapping_id, tenant_id, snapshot_id, framework_id,
               framework_version, control_id, review_state, limitations)
            VALUES (?, ?, ?, 'Example-Framework', 'draft-v0', 'EX-1', 'VALIDATED', 'Synthetic only')
            """, UUID.randomUUID(), owner, "no-cert"));
    }

    @Test
    void unrecognizedAppliedFlywayVersionFailsValidationInThrowawaySchema() {
        // Only the ephemeral CI PostgreSQL service is used. Never run this test on production.
        String schema = "jr030_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.execute("CREATE SCHEMA " + schema);
        try {
            Flyway isolated = Flyway.configure().dataSource(dataSource).schemas(schema)
                .defaultSchema(schema).locations("classpath:db/migration")
                .ignoreMigrationPatterns(new String[0]).load();
            isolated.migrate();
            // Do not hard-code rank 2: additive V2 already occupies the next history row.
            int nextRank = jdbc.queryForObject(
                "SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM " + schema + ".flyway_schema_history",
                Integer.class);
            jdbc.update("INSERT INTO " + schema + """
                .flyway_schema_history (installed_rank, version, description, type, script,
                checksum, installed_by, execution_time, success)
                VALUES (?, '999', 'unknown', 'SQL', 'V999__unknown.sql', 0, 'ci', 0, true)
                """, nextRank);
            assertThrows(FlywayException.class, isolated::validate);
        } finally {
            jdbc.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }
}
