package io.muzoo.ssc.gaugeit.repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Internal synthetic-only immutable attempt metadata; never raw JSON or authenticated import API. */
@Repository
public class ImportJournalRepository {
    private final JdbcTemplate jdbc;

    public record Attempt(UUID attemptId, UUID tenantId, String sourceNamespace,
                          String snapshotId, String digest, String outcome, Instant attemptedAt) { }

    public ImportJournalRepository(JdbcTemplate jdbc) {
        this.jdbc = Objects.requireNonNull(jdbc);
    }

    /** Lock the tenant row within the caller's transaction to serialize per-tenant imports. */
    public void lockTenant(UUID tenantId) {
        Objects.requireNonNull(tenantId, "tenantId");
        List<UUID> rows = jdbc.query("SELECT tenant_id FROM tenant_scopes WHERE tenant_id = ? FOR UPDATE",
            (rs, index) -> rs.getObject(1, UUID.class), tenantId);
        if (rows.isEmpty()) throw new IllegalArgumentException("TENANT_UNPROVISIONED");
    }

    /** Fail-closed preliminary overlap guard; signed overlap policy is reserved to JR-071+. */
    public void rejectOverlappingPeriod(UUID tenantId, String sourceNamespace,
                                         Instant start, Instant end) {
        long overlaps = jdbc.queryForObject("""
            SELECT count(*) FROM imported_snapshots
            WHERE tenant_id = ? AND source_namespace = ?
              AND reporting_start_utc < ? AND reporting_end_utc > ?
            """, Long.class, tenantId, sourceNamespace, Timestamp.from(end), Timestamp.from(start));
        if (overlaps != 0) throw new IllegalArgumentException("OVERLAPPING_WINDOW");
    }

    public void record(UUID tenantId, String sourceNamespace, String snapshotId,
                       String digest, String outcome) {
        jdbc.update("""
            INSERT INTO snapshot_import_attempts (
                attempt_id, tenant_id, source_namespace, snapshot_id,
                payload_sha256, outcome, synthetic
            ) VALUES (?, ?, ?, ?, ?, ?, TRUE)
            """, UUID.randomUUID(), tenantId, sourceNamespace, snapshotId, digest, outcome);
    }

    public List<Attempt> findAttempts(UUID tenantId, String snapshotId) {
        Objects.requireNonNull(tenantId, "tenantId");
        if (snapshotId == null || snapshotId.isBlank()) throw new IllegalArgumentException("INVALID_ID");
        return List.copyOf(jdbc.query("""
            SELECT attempt_id, tenant_id, source_namespace, snapshot_id,
                   payload_sha256, outcome, attempted_at
            FROM snapshot_import_attempts
            WHERE tenant_id = ? AND snapshot_id = ?
            ORDER BY attempted_at ASC, attempt_id ASC
            """, (rs, index) -> new Attempt(rs.getObject("attempt_id", UUID.class),
                rs.getObject("tenant_id", UUID.class), rs.getString("source_namespace"),
                rs.getString("snapshot_id"), rs.getString("payload_sha256").trim(),
                rs.getString("outcome"), rs.getTimestamp("attempted_at").toInstant()),
            tenantId, snapshotId));
    }
}
