package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.security.TenantGuard;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Synthetic-only test preview disabled by default; no real reports or certification. */
@RestController
@RequestMapping("/api/v1/tenants/{tenantId}")
public class TenantPreviewController {
    public record SnapshotPreview(String snapshotId, String sourceNamespace,
        String sourceSchemaVersion, Instant reportingStartUtc, Instant reportingEndUtc,
        Instant sourceCutoffUtc, String reportingTimezone, String populationMethodId,
        long eligibleAssets, long affectedAssets, long excludedAssets,
        BigDecimal affectedPercent, String dataStatus) {}
    public record MappingPreview(UUID mappingId, String snapshotId,
        String reviewState, String assurance) {}

    private final TenantGuard guard;
    private final SnapshotRepository snapshots;
    private final JdbcTemplate jdbc;
    private final boolean enabled;

    public TenantPreviewController(TenantGuard guard, SnapshotRepository snapshots,
                                   JdbcTemplate jdbc,
                                   @Value("${gaugeit.synthetic.preview.enabled:false}") boolean enabled) {
        this.guard = guard;
        this.snapshots = snapshots;
        this.jdbc = jdbc;
        this.enabled = enabled;
    }

    private void requirePreview() {
        if (!enabled) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping(path = "/snapshots", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<SnapshotPreview> snapshots(@PathVariable UUID tenantId,
        @RequestParam(name = "limit", defaultValue = "20") int limit,
        @RequestParam(name = "offset", defaultValue = "0") int offset,
        Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER", "BOARD_VIEWER");
        requirePreview();
        SnapshotRepository.validatePage(limit, offset);
        return snapshots.findPage(tenantId, limit, offset).stream()
            .map(TenantPreviewController::snapshotView).toList();
    }


    @GetMapping(path = "/snapshots/{snapshotId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public SnapshotPreview snapshotById(@PathVariable UUID tenantId,
                                        @PathVariable String snapshotId,
                                        Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER", "BOARD_VIEWER");
        requirePreview();
        if (snapshotId.isBlank() || snapshotId.length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return snapshots.findById(tenantId, snapshotId)
            .map(TenantPreviewController::snapshotView)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping(path = "/mappings", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<MappingPreview> mappings(@PathVariable UUID tenantId,
        @RequestParam(name = "limit", defaultValue = "20") int limit,
        @RequestParam(name = "offset", defaultValue = "0") int offset,
        Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER");
        requirePreview();
        SnapshotRepository.validatePage(limit, offset);
        return List.copyOf(jdbc.query("""
            SELECT m.mapping_id, m.snapshot_id, m.review_state
            FROM control_mappings m
            JOIN imported_snapshots s ON s.tenant_id = m.tenant_id
                AND s.snapshot_id = m.snapshot_id
            WHERE m.tenant_id = ? AND s.synthetic IS TRUE
            ORDER BY m.created_at DESC, m.mapping_id
            LIMIT ? OFFSET ?
            """, (rs, index) -> new MappingPreview(
                rs.getObject("mapping_id", UUID.class), rs.getString("snapshot_id"),
                rs.getString("review_state"), "NOT_CERTIFIED"),
            tenantId, limit, offset));
    }

    @GetMapping(path = "/reports/{reportId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public void reportsUnavailable(@PathVariable UUID tenantId, @PathVariable UUID reportId,
                                   Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO", "BOARD_VIEWER");
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private static SnapshotPreview snapshotView(PostureSnapshot snapshot) {
        var metric = snapshot.metrics();
        return new SnapshotPreview(snapshot.snapshotId(), snapshot.sourceNamespace(),
            snapshot.sourceSchemaVersion(), snapshot.reportingStartUtc(),
            snapshot.reportingEndUtc(), snapshot.sourceCutoffUtc(),
            snapshot.reportingTimezone(), metric.populationMethodId(),
            metric.eligibleAssets(), metric.affectedAssets(), metric.excludedAssets(),
            metric.affectedPercent().orElse(null), "SYNTHETIC_NOT_APPROVED");
    }
}
