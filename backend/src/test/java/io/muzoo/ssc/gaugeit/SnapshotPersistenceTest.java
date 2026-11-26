package io.muzoo.ssc.gaugeit;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SnapshotPersistenceTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired Flyway flyway;

    private void tenant(UUID id) {
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", id);
    }

    private void syntheticSnapshot(UUID id, String snapshotId) {
        jdbc.update("""
            INSERT INTO imported_snapshots (
                tenant_id, snapshot_id, source_namespace, source_schema_version, producer_revision,
                payload_sha256, reporting_start_utc, reporting_end_utc, source_cutoff_utc,
                population_method_id, eligible_assets, affected_assets, excluded_assets, synthetic
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            id, snapshotId, "PatchIt-mock", "gaugeit.patchit.provisional.0", "test-producer-revision",
            "a".repeat(64), Timestamp.from(Instant.parse("2026-01-01T00:00:00Z")),
            Timestamp.from(Instant.parse("2026-04-01T00:00:00Z")),
            Timestamp.from(Instant.parse("2026-04-02T00:00:00Z")),
            "distinct-eligible-assets-v0", 10L, 3L, 2L, true);
    }

    @Test
    @Transactional
    void knownSyntheticSnapshotPersistsExactNumbersAndUtcCutoff() {
        UUID id = UUID.randomUUID();
        tenant(id);
        syntheticSnapshot(id, "synthetic-q1");
        Map<String, Object> row = jdbc.queryForMap("""
            SELECT eligible_assets, affected_assets, excluded_assets, source_cutoff_utc,
                   reporting_start_utc, reporting_end_utc, source_schema_version, payload_sha256
            FROM imported_snapshots WHERE tenant_id = ? AND snapshot_id = ?
            """, id, "synthetic-q1");
        assertEquals(10L, ((Number) row.get("eligible_assets")).longValue());
        assertEquals(3L, ((Number) row.get("affected_assets")).longValue());
        assertEquals(2L, ((Number) row.get("excluded_assets")).longValue());
        assertEquals(30.0, 100.0 * ((Number)row.get("affected_assets")).longValue()
            / ((Number)row.get("eligible_assets")).longValue());
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"),
            ((Timestamp)row.get("reporting_start_utc")).toInstant());
        assertEquals(Instant.parse("2026-04-01T00:00:00Z"),
            ((Timestamp)row.get("reporting_end_utc")).toInstant());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"),
            ((Timestamp)row.get("source_cutoff_utc")).toInstant());
        assertEquals("gaugeit.patchit.provisional.0", row.get("source_schema_version"));
        assertEquals("a".repeat(64), ((String)row.get("payload_sha256")).trim());
    }

    @Test
    @Transactional
    void sameOpaqueSnapshotIdCanBelongToDifferentTenantsWithoutCollision() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        tenant(first);
        tenant(second);
        syntheticSnapshot(first, "synthetic-q1");
        syntheticSnapshot(second, "synthetic-q1");
        assertEquals(2, jdbc.queryForObject(
            "SELECT count(*) FROM imported_snapshots WHERE snapshot_id = 'synthetic-q1' AND tenant_id IN (?,?)",
            Integer.class, first, second));
    }

    @Test
    void repeatingIdenticalFlywayMigrationIsNoOp() {
        var versionBefore = flyway.info().current().getVersion();
        var migration = flyway.migrate();
        assertEquals(0, migration.migrationsExecuted);
        assertEquals(versionBefore, flyway.info().current().getVersion());
    }
}
