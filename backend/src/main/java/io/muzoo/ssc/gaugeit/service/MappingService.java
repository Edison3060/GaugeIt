package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.ControlMapping;
import io.muzoo.ssc.gaugeit.domain.ControlMapping.ReviewRationale;
import io.muzoo.ssc.gaugeit.domain.ControlMapping.ReviewState;
import io.muzoo.ssc.gaugeit.domain.FrameworkVersion;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.security.TenantGuard;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile({"synthetic-compliance", "prod", "dev"})
@ConditionalOnProperty(name = "gaugeit.synthetic.compliance.enabled", havingValue = "true")
public class MappingService {
    private static final UUID FIXTURE_TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final int MAX_REPORT_ROWS = 32;
    private static final Pattern SNAPSHOT_ID = Pattern.compile("[A-Za-z0-9_-]{1,128}");

    public enum Rejection {
        UNKNOWN_REFERENCE, SNAPSHOT_UNAVAILABLE, MAPPING_UNAVAILABLE, MAPPING_NOT_REVIEWABLE,
        RATIONALE_REQUIRED, REVIEW_REQUIRED, DIRECT_CONTROL_TEST_REQUIRED
    }

    public static final class MappingException extends RuntimeException {
        private final Rejection reason;

        private MappingException(Rejection reason) {
            super(reason.name());
            this.reason = reason;
        }

        public Rejection reason() {
            return reason;
        }
    }

    private record MappingRow(UUID id, FrameworkVersion.Key key, String snapshotId, ReviewState state,
                              Instant createdAt, ControlMapping.Review review) {
        ControlMapping project(FrameworkVersion reference, PostureSnapshot snapshot) {
            return new ControlMapping(id, reference, ControlMapping.Source.from(snapshot), state, createdAt, review);
        }
    }

    private record ReportRow(FrameworkVersion.Key key, String snapshotId, ReviewState state, Instant reviewedAt) {}

    private final JdbcTemplate jdbc;
    private final FrameworkRegistry registry;
    private final SnapshotRepository snapshots;
    private final TenantGuard guard;

    public MappingService(JdbcTemplate jdbc, FrameworkRegistry registry, SnapshotRepository snapshots,
                          TenantGuard guard) {
        this.jdbc = jdbc;
        this.registry = registry;
        this.snapshots = snapshots;
        this.guard = guard;
    }

    @Transactional
    public ControlMapping propose(Authentication authentication, UUID tenant, String snapshotId,
                                  FrameworkVersion.Key key) {
        requireFixtureTenant(tenant);
        var proposer = guard.requireTenantForMutation(authentication, tenant, "CISO");
        var reference = requireReference(key);
        var snapshot = requireSnapshot(tenant, snapshotId);
        jdbc.update("""
            INSERT INTO synthetic_control_mappings
                (mapping_id, tenant_id, snapshot_id, framework_id, edition, control_id, proposer_ref)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (tenant_id, snapshot_id, framework_id, edition, control_id) DO NOTHING
            """, UUID.randomUUID(), tenant, snapshotId, key.frameworkId(), key.edition(), key.controlId(),
            proposer.username());
        return jdbc.query("""
            SELECT * FROM synthetic_control_mappings
            WHERE tenant_id = ? AND snapshot_id = ? AND framework_id = ? AND edition = ? AND control_id = ?
            """, MappingService::mapRow, tenant, snapshotId, key.frameworkId(), key.edition(),
            key.controlId()).stream().findFirst().map(row -> row.project(reference, snapshot))
            .orElseThrow(() -> new MappingException(Rejection.MAPPING_UNAVAILABLE));
    }

    @Transactional(readOnly = true)
    public ControlMapping read(Authentication authentication, UUID tenant, UUID id) {
        requireFixtureTenant(tenant);
        guard.requireTenant(authentication, tenant, "CISO", "REVIEWER");
        return requireMapping(tenant, id);
    }

    @Transactional(readOnly = true)
    public FrameworkReport report(Authentication authentication, UUID tenant) {
        requireFixtureTenant(tenant);
        guard.requireTenant(authentication, tenant, "CISO", "REVIEWER");
        var rows = jdbc.query("""
            SELECT r.framework_id, r.edition, r.control_id, m.snapshot_id, m.review_state, m.reviewed_at
            FROM framework_control_references r
            LEFT JOIN synthetic_control_mappings m
                ON m.tenant_id = ? AND m.framework_id = r.framework_id
                AND m.edition = r.edition AND m.control_id = r.control_id
            ORDER BY r.framework_id, r.edition, r.control_id, m.snapshot_id
            LIMIT ?
            """, (row, index) -> {
                var key = new FrameworkVersion.Key(row.getString("framework_id"), row.getString("edition"),
                    row.getString("control_id"));
                var state = row.getString("review_state");
                var reviewed = row.getTimestamp("reviewed_at");
                return new ReportRow(key, row.getString("snapshot_id"),
                    state == null ? null : ReviewState.valueOf(state), reviewed == null ? null : reviewed.toInstant());
            }, tenant, MAX_REPORT_ROWS + 1);

        if (rows.isEmpty() || rows.size() > MAX_REPORT_ROWS) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }

        var controls = new LinkedHashMap<FrameworkVersion.Key, List<FrameworkReport.Mapping>>();
        var sources = new HashMap<String, ControlMapping.Source>();
        for (var row : rows) {
            var mappings = controls.computeIfAbsent(row.key(), key -> new ArrayList<>());
            if (row.snapshotId() == null) continue;
            var source = sources.computeIfAbsent(row.snapshotId(), id ->
                ControlMapping.Source.from(requireSnapshot(tenant, id)));
            mappings.add(new FrameworkReport.Mapping(row.state(), row.reviewedAt(),
                ControlEvidenceService.assess(row.state()), source));
        }
        var entries = controls.entrySet().stream()
            .map(entry -> {
                var key = entry.getKey();
                var reportKey = new FrameworkReport.ControlKey(key.frameworkId(), key.edition(), key.controlId());
                return new FrameworkReport.Control(reportKey, List.copyOf(entry.getValue()));
            })
            .toList();
        return new FrameworkReport(FrameworkReport.DataStatus.SYNTHETIC_ADVISORY, entries);
    }

    @Transactional
    public ControlMapping review(Authentication authentication, UUID tenant, UUID id,
                                 FrameworkVersion.Key confirmedKey, ReviewRationale rationale) {
        requireFixtureTenant(tenant);
        var reviewer = guard.requireTenantForMutation(authentication, tenant, "REVIEWER");
        requireReference(confirmedKey);
        if (rationale == null) {
            throw new MappingException(Rejection.RATIONALE_REQUIRED);
        }
        int changed = jdbc.update("""
            UPDATE synthetic_control_mappings
            SET review_state = 'REVIEWED', reviewer_ref = ?, reviewed_at = clock_timestamp(),
                review_rationale = ?
            WHERE tenant_id = ? AND mapping_id = ? AND review_state = 'CANDIDATE' AND proposer_ref <> ?
              AND framework_id = ? AND edition = ? AND control_id = ?
            """, reviewer.username(), rationale.name(), tenant, id, reviewer.username(),
            confirmedKey.frameworkId(), confirmedKey.edition(), confirmedKey.controlId());
        if (changed == 0) {
            throw new MappingException(Rejection.MAPPING_NOT_REVIEWABLE);
        }
        return requireMapping(tenant, id);
    }

    @Transactional(readOnly = true)
    public void requestValidation(Authentication authentication, UUID tenant, UUID id) {
        requireFixtureTenant(tenant);
        guard.requireTenant(authentication, tenant, "REVIEWER");
        var assessment = ControlEvidenceService.assess(requireMapping(tenant, id).reviewState());
        throw new MappingException(switch (assessment.validationRequirement()) {
            case REVIEW_REQUIRED -> Rejection.REVIEW_REQUIRED;
            case DIRECT_CONTROL_TEST_REQUIRED -> Rejection.DIRECT_CONTROL_TEST_REQUIRED;
        });
    }

    private ControlMapping requireMapping(UUID tenant, UUID id) {
        return jdbc.query("""
            SELECT * FROM synthetic_control_mappings WHERE tenant_id = ? AND mapping_id = ?
            """, MappingService::mapRow, tenant, id).stream().findFirst()
            .map(row -> row.project(requireReference(row.key()), requireSnapshot(tenant, row.snapshotId())))
            .orElseThrow(() -> new MappingException(Rejection.MAPPING_UNAVAILABLE));
    }

    private FrameworkVersion requireReference(FrameworkVersion.Key key) {
        return registry.find(key).orElseThrow(() -> new MappingException(Rejection.UNKNOWN_REFERENCE));
    }

    private PostureSnapshot requireSnapshot(UUID tenant, String snapshotId) {
        if (snapshotId == null || !SNAPSHOT_ID.matcher(snapshotId).matches()) {
            throw new MappingException(Rejection.SNAPSHOT_UNAVAILABLE);
        }
        return snapshots.findById(tenant, snapshotId)
            .filter(snapshot -> "PatchIt-mock".equals(snapshot.sourceNamespace()))
            .filter(snapshot -> PostureSnapshot.PROVISIONAL_VERSION.equals(snapshot.sourceSchemaVersion()))
            .filter(snapshot -> !snapshot.sourceCutoffUtc().isBefore(snapshot.reportingEndUtc()))
            .filter(snapshot -> snapshot.metrics().affectedAssets() > 0)
            .orElseThrow(() -> new MappingException(Rejection.SNAPSHOT_UNAVAILABLE));
    }

    private static MappingRow mapRow(ResultSet row, int index) throws SQLException {
        var key = new FrameworkVersion.Key(row.getString("framework_id"), row.getString("edition"),
            row.getString("control_id"));
        var state = ReviewState.valueOf(row.getString("review_state"));
        var review = state == ReviewState.REVIEWED
            ? new ControlMapping.Review(row.getString("reviewer_ref"), row.getTimestamp("reviewed_at").toInstant(),
                ReviewRationale.valueOf(row.getString("review_rationale")))
            : null;
        return new MappingRow(row.getObject("mapping_id", UUID.class), key, row.getString("snapshot_id"),
            state, row.getTimestamp("created_at").toInstant(), review);
    }

    private static void requireFixtureTenant(UUID tenant) {
        if (!FIXTURE_TENANT.equals(tenant)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
