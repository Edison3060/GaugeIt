package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.domain.MetricDefinition;
import io.muzoo.ssc.gaugeit.security.TenantGuard;
import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.HtmlUtils;

@RestController
public class ExecutiveDashboardController {
    private final TenantGuard guard;
    private final JdbcTemplate jdbc;

    public ExecutiveDashboardController(TenantGuard guard, JdbcTemplate jdbc) {
        this.guard = guard;
        this.jdbc = jdbc;
    }

    public record SnapshotSummary(
            String snapshotId,
            String sourceNamespace,
            String sourceSchemaVersion,
            boolean synthetic,
            String reportingStartUtc,
            String reportingEndUtc,
            String sourceCutoffUtc,
            String ingestedAt,
            long eligibleAssets,
            long affectedAssets,
            long excludedAssets,
            BigDecimal affectedPercent,
            Long ticketPopulation,
            Long ticketsOpen,
            Long ticketsVerifiedResolved,
            Long ticketsSlaEvaluated,
            Long ticketsSlaBreached,
            Long openCritical,
            Long openHigh,
            Long openMedium,
            Long openLow,
            Long openInfo,
            Long riskAccepted,
            Long reopenedInPeriod,
            Long meanResolutionSeconds) {}

    public record ControlMappingRow(
            UUID mappingId,
            String snapshotId,
            String frameworkId,
            String frameworkVersion,
            String controlId,
            String reviewState,
            String reviewerRef,
            String reviewedAt,
            String limitations) {}

    public record CreateControlMappingRequest(
            String snapshotId,
            String frameworkId,
            String frameworkVersion,
            String controlId,
            String limitations,
            boolean reviewed) {}

    @GetMapping(path = "/api/v1/tenants/{tenantId}/executive-dashboard", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> dashboard(
            @PathVariable UUID tenantId, Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER", "BOARD_VIEWER");
        String orgName = jdbc.query(
                "SELECT organization_name FROM tenant_scopes WHERE tenant_id = ?",
                (rs, row) -> rs.getString("organization_name"), tenantId)
                .stream().findFirst().orElse("Security Organization");
        List<SnapshotSummary> snapshots = loadSnapshots(tenantId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of(
                        "tenantId", tenantId.toString(),
                        "organizationName", orgName != null ? orgName : "Security Organization",
                        "snapshots", snapshots));
    }

    @GetMapping(path = "/api/v1/tenants/{tenantId}/controls", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ControlMappingRow>> listControls(
            @PathVariable UUID tenantId, Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER", "BOARD_VIEWER");
        List<ControlMappingRow> rows = jdbc.query("""
                SELECT mapping_id, snapshot_id, framework_id, framework_version, control_id,
                       review_state, reviewer_ref, reviewed_at, limitations
                FROM control_mappings
                WHERE tenant_id = ?
                ORDER BY created_at DESC, mapping_id DESC
                LIMIT 200
                """, (rs, row) -> new ControlMappingRow(
                rs.getObject("mapping_id", UUID.class),
                rs.getString("snapshot_id"),
                rs.getString("framework_id"),
                rs.getString("framework_version"),
                rs.getString("control_id"),
                rs.getString("review_state"),
                rs.getString("reviewer_ref"),
                iso(rs.getTimestamp("reviewed_at")),
                rs.getString("limitations")), tenantId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(rows);
    }

    @PostMapping(path = "/api/v1/tenants/{tenantId}/controls",
            consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ControlMappingRow> createControl(
            @PathVariable UUID tenantId,
            @RequestBody CreateControlMappingRequest body,
            Authentication authentication) {
        TenantPrincipal actor = guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER");
        if (body == null || blank(body.snapshotId()) || blank(body.frameworkId())
                || blank(body.frameworkVersion()) || blank(body.controlId()) || blank(body.limitations())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "snapshotId, frameworkId, frameworkVersion, controlId, and limitations are required.");
        }
        Boolean exists = jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM imported_snapshots WHERE tenant_id = ? AND snapshot_id = ?)",
                Boolean.class, tenantId, body.snapshotId().trim());
        if (!Boolean.TRUE.equals(exists)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Snapshot not found for tenant.");
        }
        UUID mappingId = UUID.randomUUID();
        String state = body.reviewed() ? "REVIEWED" : "CANDIDATE";
        String reviewer = body.reviewed() ? actor.username() : null;
        Instant reviewedAt = body.reviewed() ? Instant.now() : null;
        jdbc.update("""
                INSERT INTO control_mappings (
                    mapping_id, tenant_id, snapshot_id, framework_id, framework_version,
                    control_id, review_state, reviewer_ref, reviewed_at, limitations
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                mappingId, tenantId, body.snapshotId().trim(), body.frameworkId().trim(),
                body.frameworkVersion().trim(), body.controlId().trim(), state,
                reviewer, reviewedAt == null ? null : Timestamp.from(reviewedAt),
                body.limitations().trim());
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(new ControlMappingRow(
                        mappingId, body.snapshotId().trim(), body.frameworkId().trim(),
                        body.frameworkVersion().trim(), body.controlId().trim(),
                        state, reviewer, reviewedAt == null ? null : reviewedAt.toString(),
                        body.limitations().trim()));
    }

    @GetMapping(path = "/api/v1/tenants/{tenantId}/executive-brief", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> executiveBrief(
            @PathVariable UUID tenantId, Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER", "BOARD_VIEWER");
        List<SnapshotSummary> snapshots = loadSnapshots(tenantId);
        if (snapshots.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Import a PatchIt snapshot before generating a brief.");
        }
        SnapshotSummary latest = snapshots.get(0);
        String html = buildExecutiveBriefHtml(latest, snapshots.size());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.TEXT_HTML)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("gaugeit-executive-brief.html").build().toString())
                .body(html);
    }

    private List<SnapshotSummary> loadSnapshots(UUID tenantId) {
        return jdbc.query("""
                SELECT snapshot_id, source_namespace, source_schema_version, synthetic,
                       reporting_start_utc, reporting_end_utc, source_cutoff_utc, ingested_at,
                       eligible_assets, affected_assets, excluded_assets,
                       ticket_population, tickets_open, tickets_verified_resolved,
                       tickets_sla_evaluated, tickets_sla_breached,
                       open_critical, open_high, open_medium, open_low, open_info,
                       risk_accepted, reopened_in_period, mttr_total_seconds, mttr_resolved
                FROM imported_snapshots
                WHERE tenant_id = ?
                ORDER BY ingested_at DESC, snapshot_id ASC
                LIMIT 50
                """, (rs, row) -> {
            long eligible = rs.getLong("eligible_assets");
            long affected = rs.getLong("affected_assets");
            BigDecimal pct = MetricDefinition.percentage(affected, eligible).orElse(null);
            Long mttrTotal = rs.getObject("mttr_total_seconds", Long.class);
            Long mttrResolved = rs.getObject("mttr_resolved", Long.class);
            Long meanSecs = (mttrTotal != null && mttrResolved != null && mttrResolved > 0)
                    ? mttrTotal / mttrResolved : null;
            return new SnapshotSummary(
                    rs.getString("snapshot_id"),
                    rs.getString("source_namespace"),
                    rs.getString("source_schema_version"),
                    rs.getBoolean("synthetic"),
                    iso(rs.getTimestamp("reporting_start_utc")),
                    iso(rs.getTimestamp("reporting_end_utc")),
                    iso(rs.getTimestamp("source_cutoff_utc")),
                    iso(rs.getTimestamp("ingested_at")),
                    eligible,
                    affected,
                    rs.getLong("excluded_assets"),
                    pct,
                    rs.getObject("ticket_population", Long.class),
                    rs.getObject("tickets_open", Long.class),
                    rs.getObject("tickets_verified_resolved", Long.class),
                    rs.getObject("tickets_sla_evaluated", Long.class),
                    rs.getObject("tickets_sla_breached", Long.class),
                    rs.getObject("open_critical", Long.class),
                    rs.getObject("open_high", Long.class),
                    rs.getObject("open_medium", Long.class),
                    rs.getObject("open_low", Long.class),
                    rs.getObject("open_info", Long.class),
                    rs.getObject("risk_accepted", Long.class),
                    rs.getObject("reopened_in_period", Long.class),
                    meanSecs);
        }, tenantId);
    }

    public static String buildExecutiveBriefHtml(SnapshotSummary s, int totalSnapshots) {
        String snapId = HtmlUtils.htmlEscape(s.snapshotId());
        String source = HtmlUtils.htmlEscape(s.sourceNamespace() + " (" + s.sourceSchemaVersion() + ")");
        String window = HtmlUtils.htmlEscape(s.reportingStartUtc() + " to " + s.reportingEndUtc());
        String pct = s.affectedPercent() == null ? "N/A" : s.affectedPercent().toPlainString() + "%";
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8"/>
                  <title>GaugeIt Executive Security Posture Brief</title>
                  <style>
                    body { font-family: system-ui, sans-serif; color: #0f172a; max-width: 820px; margin: 2rem auto; padding: 0 1.5rem; }
                    h1 { margin-bottom: 0.25rem; }
                    .meta { color: #475569; font-size: 0.9rem; margin-bottom: 1.5rem; }
                    .grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 1rem; margin-bottom: 1.5rem; }
                    .card { border: 1px solid #cbd5e1; border-radius: 8px; padding: 1rem; }
                    .label { font-size: 0.75rem; text-transform: uppercase; color: #64748b; }
                    .value { font-size: 1.5rem; font-weight: 700; margin-top: 0.25rem; }
                  </style>
                </head>
                <body>
                  <h1>Executive Security Posture Brief</h1>
                  <p class="meta">Source: %s &middot; Snapshot: <code>%s</code> &middot; Period: %s &middot; Total snapshots tracked: %d</p>
                  <div class="grid">
                    <div class="card"><div class="label">Exposed Assets</div><div class="value">%d / %d (%s)</div></div>
                    <div class="card"><div class="label">Open Tickets</div><div class="value">%s</div></div>
                    <div class="card"><div class="label">Verified Resolved</div><div class="value">%s</div></div>
                    <div class="card"><div class="label">SLA Breaches</div><div class="value">%s</div></div>
                    <div class="card"><div class="label">Risk Accepted</div><div class="value">%s</div></div>
                    <div class="card"><div class="label">Open Critical / High</div><div class="value">%s / %s</div></div>
                  </div>
                </body>
                </html>
                """.formatted(
                source, snapId, window, totalSnapshots,
                s.affectedAssets(), s.eligibleAssets(), pct,
                fmt(s.ticketsOpen()), fmt(s.ticketsVerifiedResolved()),
                fmt(s.ticketsSlaBreached()), fmt(s.riskAccepted()),
                fmt(s.openCritical()), fmt(s.openHigh()));
    }

    private static String fmt(Long value) {
        return value == null ? "0" : value.toString();
    }

    private static String iso(Timestamp ts) {
        return ts == null ? null : ts.toInstant().toString();
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> handleStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .cacheControl(CacheControl.noStore())
                .body(Map.of("error", ex.getReason() != null ? ex.getReason() : "Request failed."));
    }
}
