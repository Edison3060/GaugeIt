package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.report.ExecutiveReportHtml;
import io.muzoo.ssc.gaugeit.report.ExecutiveReportTemplate;
import io.muzoo.ssc.gaugeit.report.ReportQuarter;
import io.muzoo.ssc.gaugeit.security.TenantGuard;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportApprovalService {
    private static final int MAX_REVISIONS_PER_TENANT = 100;
    private static final String REVISIONS = """
        FROM synthetic_report_revisions r
        LEFT JOIN synthetic_report_reviews a
          ON a.tenant_id = r.tenant_id AND a.revision_id = r.revision_id
        WHERE r.tenant_id = ?
        """;
    private static final String METADATA = """
        SELECT r.revision_id, r.template_revision, r.sha256, r.created_at, a.reviewed_at
        """ + REVISIONS;

    public record Revision(UUID revisionId, int templateRevision, String sha256, Instant createdAt,
                           Instant reviewedAt) {}
    public record Artifact(byte[] bytes, String sha256, int year, int quarter, String actor, String role) {}
    private record ReviewTarget(String sha256, String stagedBy, String reviewer) {}

    private final JdbcTemplate jdbc;
    private final TenantGuard guard;
    private final ExecutiveReportTemplate template;
    private final boolean enabled;

    public ReportApprovalService(JdbcTemplate jdbc, TenantGuard guard, ExecutiveReportTemplate template,
            @Value("${gaugeit.synthetic.preview.enabled:false}") boolean preview,
            @Value("${gaugeit.synthetic.report-archive.enabled:false}") boolean archive) {
        this.jdbc = jdbc;
        this.guard = guard;
        this.template = template;
        this.enabled = preview && archive;
    }

    public List<Revision> list(UUID tenant, ReportQuarter period, Authentication authentication) {
        var principal = guard.requireTenant(authentication, tenant, "CISO", "REVIEWER", "BOARD_VIEWER");
        requireEnabled();
        boolean boardOnly = principal.role().equals("BOARD_VIEWER");
        return jdbc.query(METADATA + """
            AND r.report_year = ? AND r.report_quarter = ?
            AND (NOT ? OR a.reviewed_at IS NOT NULL)
            ORDER BY r.created_at DESC, r.revision_id DESC LIMIT ?
            """, (rs, row) -> metadata(rs), tenant, period.year(), period.quarter(), boardOnly,
            MAX_REVISIONS_PER_TENANT);
    }

    @Transactional
    public Revision stage(UUID tenant, ReportQuarter period, Authentication authentication) {
        var principal = guard.requireTenantForMutation(authentication, tenant, "CISO");
        requireEnabled();
        jdbc.queryForObject("SELECT tenant_id FROM tenant_scopes WHERE tenant_id = ? FOR UPDATE", UUID.class, tenant);
        var draft = template.draft(tenant, period.year(), period.quarter());
        if (draft.source() == null || draft.coverage() == null
                || draft.limitations().contains(ExecutiveReportTemplate.Limitation.SOURCE_TIMING_UNVERIFIED)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT);
        }
        byte[] bytes = ExecutiveReportHtml.render(draft);
        String digest = ExecutiveReportHtml.digest(bytes);
        var existing = jdbc.query(METADATA + " AND r.report_year = ? AND r.report_quarter = ? AND r.sha256 = ?",
            (rs, row) -> metadata(rs), tenant, period.year(), period.quarter(), digest);
        if (!existing.isEmpty()) return existing.getFirst();
        Integer count = jdbc.queryForObject(
            "SELECT count(*) FROM synthetic_report_revisions WHERE tenant_id = ?", Integer.class, tenant);
        if (count >= MAX_REVISIONS_PER_TENANT) throw new ResponseStatusException(HttpStatus.CONFLICT);
        UUID id = UUID.randomUUID();
        String baseline = draft.riskChange() == null ? null : draft.riskChange().baselineSource().snapshotId();
        return jdbc.queryForObject("""
            INSERT INTO synthetic_report_revisions (tenant_id, revision_id, report_year, report_quarter,
                template_revision, snapshot_id, baseline_snapshot_id, sha256, html_bytes, staged_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING revision_id, template_revision, sha256, created_at, NULL::timestamptz AS reviewed_at
            """, (rs, row) -> metadata(rs), tenant, id, period.year(), period.quarter(), draft.templateRevision(),
            draft.source().snapshotId(), baseline, digest, bytes, principal.username());
    }

    @Transactional
    public void review(UUID tenant, UUID revision, String digest, Authentication authentication) {
        var principal = guard.requireTenantForMutation(authentication, tenant, "REVIEWER");
        requireEnabled();
        var targets = jdbc.query("""
            SELECT r.sha256, r.staged_by, a.reviewer
            """ + REVISIONS + " AND r.revision_id = ?",
            (rs, row) -> new ReviewTarget(rs.getString("sha256"), rs.getString("staged_by"), rs.getString("reviewer")),
            tenant, revision);
        if (targets.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        var target = targets.getFirst();
        if (target.stagedBy().equals(principal.username())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (!target.sha256().equals(digest)) throw new ResponseStatusException(HttpStatus.CONFLICT);
        if (target.reviewer() != null) {
            if (target.reviewer().equals(principal.username())) return;
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        int inserted = jdbc.update("""
            INSERT INTO synthetic_report_reviews (tenant_id, revision_id, sha256, staged_by, reviewer)
            VALUES (?, ?, ?, ?, ?) ON CONFLICT (tenant_id, revision_id) DO NOTHING
            """, tenant, revision, digest, target.stagedBy(), principal.username());
        if (inserted == 0) {
            String winner = jdbc.queryForObject("""
                SELECT reviewer FROM synthetic_report_reviews WHERE tenant_id = ? AND revision_id = ?
                """, String.class, tenant, revision);
            if (!principal.username().equals(winner)) throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    public Artifact read(UUID tenant, UUID revision, boolean reviewedOnly, Authentication authentication) {
        var principal = reviewedOnly
            ? guard.requireTenant(authentication, tenant, "CISO", "REVIEWER", "BOARD_VIEWER")
            : guard.requireTenant(authentication, tenant, "CISO", "REVIEWER");
        requireEnabled();
        var matches = jdbc.query("""
            SELECT r.html_bytes, r.sha256, r.report_year, r.report_quarter
            """ + REVISIONS + " AND r.revision_id = ? AND (NOT ? OR a.reviewed_at IS NOT NULL)",
            (rs, row) -> new Artifact(rs.getBytes("html_bytes"), rs.getString("sha256"), rs.getInt("report_year"),
                rs.getInt("report_quarter"), principal.username(), principal.role()), tenant, revision, reviewedOnly);
        if (matches.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        var artifact = matches.getFirst();
        if (artifact.bytes().length > ExecutiveReportHtml.MAX_BYTES
                || !artifact.sha256().equals(ExecutiveReportHtml.digest(artifact.bytes()))) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        return artifact;
    }

    private void requireEnabled() {
        if (!enabled) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private static Revision metadata(ResultSet rs) throws SQLException {
        var reviewed = rs.getObject("reviewed_at", OffsetDateTime.class);
        return new Revision(rs.getObject("revision_id", UUID.class), rs.getInt("template_revision"),
            rs.getString("sha256"), rs.getObject("created_at", OffsetDateTime.class).toInstant(),
            reviewed == null ? null : reviewed.toInstant());
    }
}
