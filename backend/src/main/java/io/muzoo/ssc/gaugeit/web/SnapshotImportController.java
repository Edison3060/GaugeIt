package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.ingest.PatchItMetricsParser;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.security.TenantGuard;
import io.muzoo.ssc.gaugeit.service.DenominatorService;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile({"synthetic-import", "prod", "dev"})
@ConditionalOnProperty(name = "gaugeit.synthetic.import.enabled", havingValue = "true")
public class SnapshotImportController {
    private static final Set<String> VALIDATION_CODES = Set.of(
        "INVALID_SIZE", "INVALID_JSON", "INVALID_FIELDS", "UNKNOWN_VERSION",
        "INVALID_SOURCE", "NON_SYNTHETIC_SOURCE", "INVALID_ID", "TENANT_MISMATCH",
        "INVALID_UTC", "INVALID_WINDOW", "INVALID_CUTOFF", "UNKNOWN_METHOD", "INVALID_COUNTS",
        "INVALID_PROVENANCE", "INCOMPLETE_CUTOFF", "OVERLAPPING_WINDOW", "CUTOFF_REGRESSION");
    private static final UUID ANY_AUTHENTICATED_TENANT = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private final TenantGuard guard;
    private final SnapshotImportService importer;
    private final SnapshotRepository snapshots;
    private final PatchItMetricsParser parser;
    private final UUID fixtureTenant;
    private final String sourceAlias;

    public SnapshotImportController(TenantGuard guard, SnapshotImportService importer,
        SnapshotRepository snapshots, PatchItMetricsParser parser,
        @Value("${gaugeit.synthetic.import.tenant-id}") UUID fixtureTenant,
        @Value("${gaugeit.synthetic.import.source-alias}") String sourceAlias) {
        this.guard = guard;
        this.importer = importer;
        this.snapshots = snapshots;
        this.parser = parser;
        this.fixtureTenant = fixtureTenant;
        this.sourceAlias = sourceAlias;
    }

    public record Review(String outcome, int accepted, int skipped, int invalid,
                         List<String> warnings, SnapshotFacts snapshot) {}

    public record SnapshotFacts(String snapshotId, String sourceNamespace, String sourceSchemaVersion,
        String producerRevision, String sourceDigest, Instant reportingStartUtc, Instant reportingEndUtc,
        Instant sourceCutoffUtc, Instant producerReportAtUtc, Instant ingestedAt, String reportingTimezone,
        String populationMethodId, long affectedAssets, long eligibleAssets, long excludedAssets,
        BigDecimal affectedPercent, String freshness) {
        static SnapshotFacts from(PostureSnapshot snapshot, DenominatorService.Result denominator) {
            var metrics = snapshot.metrics();
            return new SnapshotFacts(snapshot.snapshotId(), snapshot.sourceNamespace(),
                snapshot.sourceSchemaVersion(), snapshot.producerRevision(), snapshot.payloadSha256(),
                snapshot.reportingStartUtc(), snapshot.reportingEndUtc(), snapshot.sourceCutoffUtc(),
                null, snapshot.ingestedAt(), snapshot.reportingTimezone(), metrics.populationMethodId(),
                metrics.affectedAssets(), metrics.eligibleAssets(), metrics.excludedAssets(),
                denominator.affectedPercent().orElse(null), "UNASSESSED");
        }
    }

    @PostMapping(path = "/api/v1/tenants/{tenantId}/imports",
        consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Review> review(@PathVariable UUID tenantId, HttpServletRequest request,
                                        Authentication authentication) throws IOException {
        guard.requireTenant(authentication, tenantId, "CISO");
        boolean prodMultiTenant = ANY_AUTHENTICATED_TENANT.equals(fixtureTenant);
        if (!prodMultiTenant && !fixtureTenant.equals(tenantId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        int maxBytes = prodMultiTenant ? PatchItMetricsParser.MAX_EXPORT_BYTES : PatchItMetricsParser.MAX_BYTES;
        if (request.getContentLengthLong() > maxBytes) {
            return rejected(HttpStatus.valueOf(413), "INVALID", "INVALID_SIZE");
        }
        byte[] bytes = request.getInputStream().readNBytes(maxBytes + 1);
        if (bytes.length > maxBytes) {
            return rejected(HttpStatus.valueOf(413), "INVALID", "INVALID_SIZE");
        }
        boolean isRealPatchIt = parser.isPatchItExport(bytes);
        SnapshotImportService.Result result;
        try {
            result = isRealPatchIt
                ? importer.importPatchItExport(bytes, tenantId)
                : importer.importSynthetic(bytes, tenantId, sourceAlias);
        } catch (IllegalArgumentException invalid) {
            String code = invalid.getMessage();
            if (code == null || !VALIDATION_CODES.contains(code)) throw invalid;
            return rejected(HttpStatus.BAD_REQUEST, "INVALID", code);
        }

        return switch (result.outcome()) {
            case DUPLICATE -> ResponseEntity.ok(new Review("DUPLICATE", 0, 1, 0,
                List.of("DUPLICATE"), null));
            case CONFLICT -> rejected(HttpStatus.CONFLICT, "CONFLICT", "CONFLICT");
            case IMPORTED -> {
                var snapshot = snapshots.findById(tenantId, result.snapshotId()).orElseThrow();
                var warnings = isRealPatchIt
                    ? new ArrayList<String>()
                    : new ArrayList<>(List.of("SYNTHETIC_ONLY", "REPORT_TIME_UNAVAILABLE", "FRESHNESS_UNASSESSED"));
                var denominator = DenominatorService.fromImported(snapshot.metrics());
                if (denominator.status() == DenominatorService.Status.ZERO_DENOMINATOR) {
                    warnings.add(denominator.status().name());
                }
                yield ResponseEntity.ok(new Review("IMPORTED", 1, 0, 0,
                    List.copyOf(warnings), SnapshotFacts.from(snapshot, denominator)));
            }
        };
    }

    private static ResponseEntity<Review> rejected(HttpStatus status, String outcome, String warning) {
        return ResponseEntity.status(status).body(new Review(outcome, 0, 0, 1,
            List.of(warning), null));
    }
}
