package io.muzoo.ssc.gaugeit.repository;

import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.domain.MttrMetrics;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.domain.TicketTrendMetrics;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * Internal synthetic-only persistence; intentionally NOT wired to an HTTP endpoint.
 * Callers must authenticate/authorize tenants in Phase 03 before any production use.
 */
@Repository
public class SnapshotRepository {
    private static final int MAX_PAGE_SIZE = 100;
    private static final int TREND_QUERY_TIMEOUT_SECONDS = 2;
    private static final int MAX_OFFSET = 10_000;
    private final JdbcTemplate jdbc;
    private final RowMapper<PostureSnapshot> mapper = (rs, rowNum) -> fromRow(rs);

    public SnapshotRepository(JdbcTemplate jdbc) {
        this.jdbc = Objects.requireNonNull(jdbc);
    }

    public void insert(PostureSnapshot snapshot) {
        insertWithSeverity(snapshot, null, null, null, null, null, null, null);
    }

    public void insertPatchItExport(PostureSnapshot snapshot,
                                    long openCritical, long openHigh, long openMedium,
                                    long openLow, long openInfo, long riskAccepted, long reopenedInPeriod) {
        insertWithSeverity(snapshot, openCritical, openHigh, openMedium, openLow, openInfo,
            riskAccepted, reopenedInPeriod);
    }

    private void insertWithSeverity(PostureSnapshot snapshot,
                                    Long openCritical, Long openHigh, Long openMedium,
                                    Long openLow, Long openInfo, Long riskAccepted, Long reopenedInPeriod) {
        Objects.requireNonNull(snapshot);
        if (snapshot.ingestedAt() != null) {
            throw new IllegalArgumentException("Ingestion timestamp must be database-owned");
        }
        boolean synthetic = !PostureSnapshot.PATCHIT_EXPORT_VERSION.equals(snapshot.sourceSchemaVersion());
        TicketTrendMetrics tickets = snapshot.tickets();
        MttrMetrics mttr = tickets == null ? null : tickets.mttr();
        jdbc.update("""
            INSERT INTO imported_snapshots (
                tenant_id, snapshot_id, source_namespace, source_schema_version,
                producer_revision, payload_sha256, reporting_start_utc, reporting_end_utc,
                source_cutoff_utc, reporting_timezone, population_method_id,
                eligible_assets, affected_assets, excluded_assets, synthetic,
                ticket_population, tickets_open, tickets_verified_resolved, tickets_sla_evaluated, tickets_sla_breached,
                mttr_method, mttr_cohort, mttr_policy, mttr_total_seconds, mttr_resolved,
                open_critical, open_high, open_medium, open_low, open_info, risk_accepted, reopened_in_period
            ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """,
            snapshot.tenantId(), snapshot.snapshotId(), snapshot.sourceNamespace(),
            snapshot.sourceSchemaVersion(), snapshot.producerRevision(), snapshot.payloadSha256(),
            Timestamp.from(snapshot.reportingStartUtc()), Timestamp.from(snapshot.reportingEndUtc()),
            Timestamp.from(snapshot.sourceCutoffUtc()), snapshot.reportingTimezone(),
            snapshot.metrics().populationMethodId(), snapshot.metrics().eligibleAssets(),
            snapshot.metrics().affectedAssets(), snapshot.metrics().excludedAssets(), synthetic,
            tickets == null ? null : tickets.populationAtCutoff(),
            tickets == null ? null : tickets.openAtCutoff(),
            tickets == null ? null : tickets.verifiedResolvedInWindow(),
            tickets == null ? null : tickets.slaEvaluatedAtCutoff(),
            tickets == null ? null : tickets.slaBreachedAtCutoff(),
            mttr == null ? null : mttr.methodId(), mttr == null ? null : mttr.cohortId(),
            mttr == null ? null : mttr.policyRevision(), mttr == null ? null : mttr.totalResolutionSeconds(),
            mttr == null ? null : mttr.resolvedTickets(),
            openCritical, openHigh, openMedium, openLow, openInfo, riskAccepted, reopenedInPeriod);
    }

    public Optional<PostureSnapshot> findById(UUID tenantId, String snapshotId) {
        Objects.requireNonNull(tenantId, "tenantId");
        if (snapshotId == null || snapshotId.isBlank()) throw new IllegalArgumentException("Invalid snapshotId");
        List<PostureSnapshot> rows = jdbc.query("""
            SELECT * FROM imported_snapshots WHERE tenant_id = ? AND snapshot_id = ?
            """, mapper, tenantId, snapshotId);
        return rows.stream().findFirst();
    }

    public List<PostureSnapshot> findPage(UUID tenantId, int limit, int offset) {
        Objects.requireNonNull(tenantId, "tenantId");
        validatePage(limit, offset);
        return List.copyOf(jdbc.query("""
            SELECT * FROM imported_snapshots
            WHERE tenant_id = ?
            ORDER BY ingested_at DESC, snapshot_id ASC
            LIMIT ? OFFSET ?
            """, mapper, tenantId, limit, offset));
    }

    public boolean overlapsPeriod(PostureSnapshot candidate) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
            SELECT EXISTS (
                SELECT 1 FROM imported_snapshots
                WHERE tenant_id = ? AND source_namespace = ?
                  AND reporting_start_utc < ? AND reporting_end_utc > ?
            )
            """, Boolean.class, candidate.tenantId(), candidate.sourceNamespace(),
            Timestamp.from(candidate.reportingEndUtc()), Timestamp.from(candidate.reportingStartUtc())));
    }

    public boolean hasCutoffInversion(PostureSnapshot candidate) {
        var cutoff = Timestamp.from(candidate.sourceCutoffUtc());
        return Boolean.TRUE.equals(jdbc.queryForObject("""
            SELECT EXISTS (
                SELECT 1 FROM imported_snapshots
                WHERE tenant_id = ? AND source_namespace = ?
                  AND source_cutoff_utc >= reporting_end_utc
                  AND ((reporting_end_utc <= ? AND source_cutoff_utc > ?)
                    OR (reporting_start_utc >= ? AND source_cutoff_utc < ?))
            )
            """, Boolean.class, candidate.tenantId(), candidate.sourceNamespace(),
            Timestamp.from(candidate.reportingStartUtc()), cutoff,
            Timestamp.from(candidate.reportingEndUtc()), cutoff));
    }

    public List<PostureSnapshot> findCompletePeriods(UUID tenantId, String sourceNamespace,
                                                      int limit, int offset) {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(sourceNamespace, "sourceNamespace");
        validatePage(limit, offset);
        return List.copyOf(jdbc.query("""
            SELECT * FROM imported_snapshots
            WHERE tenant_id = ? AND source_namespace = ?
              AND source_cutoff_utc >= reporting_end_utc
            ORDER BY reporting_start_utc, reporting_end_utc, snapshot_id
            LIMIT ? OFFSET ?
            """, mapper, tenantId, sourceNamespace, limit, offset));
    }

    public List<PostureSnapshot> findTrendCandidates(UUID tenantId, String sourceNamespace,
                                                     Instant start, Instant end, int limit) {
        validatePage(limit, 0);
        return List.copyOf(jdbc.query("""
            SELECT * FROM imported_snapshots
            WHERE tenant_id = ? AND source_namespace = ? AND synthetic IS TRUE
              AND reporting_start_utc < ? AND reporting_end_utc > ?
            ORDER BY reporting_start_utc, reporting_end_utc, source_cutoff_utc, snapshot_id
            LIMIT ?
            """, statement -> {
                statement.setObject(1, tenantId);
                statement.setString(2, sourceNamespace);
                statement.setTimestamp(3, Timestamp.from(end));
                statement.setTimestamp(4, Timestamp.from(start));
                statement.setInt(5, limit);
                int existingTimeout = statement.getQueryTimeout();
                statement.setQueryTimeout(existingTimeout > 0
                    ? Math.min(existingTimeout, TREND_QUERY_TIMEOUT_SECONDS) : TREND_QUERY_TIMEOUT_SECONDS);
            }, mapper));
    }

    public static void validatePage(int limit, int offset) {
        if (limit < 1 || limit > MAX_PAGE_SIZE || offset < 0 || offset > MAX_OFFSET) {
            throw new IllegalArgumentException("Pagination out of bounds");
        }
    }

    private static PostureSnapshot fromRow(ResultSet rs) throws SQLException {
        return new PostureSnapshot(
            rs.getObject("tenant_id", UUID.class), rs.getString("snapshot_id"),
            rs.getString("source_namespace"), rs.getString("source_schema_version"),
            rs.getString("producer_revision"), rs.getString("payload_sha256").trim(),
            rs.getTimestamp("reporting_start_utc").toInstant(),
            rs.getTimestamp("reporting_end_utc").toInstant(),
            rs.getTimestamp("source_cutoff_utc").toInstant(),
            rs.getString("reporting_timezone"),
            new MetricValue(rs.getString("population_method_id"), rs.getLong("eligible_assets"),
                rs.getLong("affected_assets"), rs.getLong("excluded_assets")),
            rs.getTimestamp("ingested_at").toInstant(), ticketMetrics(rs)
        );
    }

    private static TicketTrendMetrics ticketMetrics(ResultSet rs) throws SQLException {
        Long population = rs.getObject("ticket_population", Long.class);
        if (population == null) return null;
        String method = rs.getString("mttr_method");
        MttrMetrics mttr = method == null ? null : new MttrMetrics(method,
            rs.getString("mttr_cohort"), rs.getString("mttr_policy"),
            rs.getLong("mttr_total_seconds"), rs.getLong("mttr_resolved"));
        return new TicketTrendMetrics(population, rs.getLong("tickets_open"),
            rs.getLong("tickets_verified_resolved"), rs.getLong("tickets_sla_evaluated"),
            rs.getLong("tickets_sla_breached"), mttr);
    }
}
