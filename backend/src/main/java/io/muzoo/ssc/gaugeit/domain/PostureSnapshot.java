package io.muzoo.ssc.gaugeit.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Immutable projection of one synthetic offline source snapshot.
 * Not an authenticated import DTO, business API or proof of real PatchIt semantics.
 */
public record PostureSnapshot(
    UUID tenantId,
    String snapshotId,
    String sourceNamespace,
    String sourceSchemaVersion,
    String producerRevision,
    String payloadSha256,
    Instant reportingStartUtc,
    Instant reportingEndUtc,
    Instant sourceCutoffUtc,
    String reportingTimezone,
    MetricValue metrics,
    Instant ingestedAt,
    TicketTrendMetrics tickets
) {
    public static final String PROVISIONAL_VERSION = "gaugeit.patchit.provisional.0";
    public static final String PROVISIONAL_TREND_VERSION = "gaugeit.patchit.provisional.1";
    public static final String PROVISIONAL_MTTR_VERSION = "gaugeit.patchit.provisional.2";
    public static final String PATCHIT_EXPORT_VERSION = "patchit-posture-export/0";
    private static final Pattern SHA256 = Pattern.compile("[0-9a-f]{64}");

    public PostureSnapshot(UUID tenantId, String snapshotId, String sourceNamespace,
                           String sourceSchemaVersion, String producerRevision, String payloadSha256,
                           Instant reportingStartUtc, Instant reportingEndUtc, Instant sourceCutoffUtc,
                           String reportingTimezone, MetricValue metrics, Instant ingestedAt) {
        this(tenantId, snapshotId, sourceNamespace, sourceSchemaVersion, producerRevision, payloadSha256,
            reportingStartUtc, reportingEndUtc, sourceCutoffUtc, reportingTimezone, metrics, ingestedAt, null);
    }

    public PostureSnapshot {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(reportingStartUtc, "reportingStartUtc");
        Objects.requireNonNull(reportingEndUtc, "reportingEndUtc");
        Objects.requireNonNull(sourceCutoffUtc, "sourceCutoffUtc");
        Objects.requireNonNull(metrics, "metrics");
        checkText(snapshotId, 128, "snapshotId");
        checkText(sourceNamespace, 128, "sourceNamespace");
        checkText(producerRevision, 128, "producerRevision");
        if (PATCHIT_EXPORT_VERSION.equals(sourceSchemaVersion)) {
            if (tickets == null) {
                throw new IllegalArgumentException("Unsupported source schema");
            }
        } else {
            String expectedVersion = tickets == null ? PROVISIONAL_VERSION
                : tickets.mttr() == null ? PROVISIONAL_TREND_VERSION : PROVISIONAL_MTTR_VERSION;
            if (!expectedVersion.equals(sourceSchemaVersion)) {
                throw new IllegalArgumentException("Unsupported source schema");
            }
        }
        if (payloadSha256 == null || !SHA256.matcher(payloadSha256).matches()) {
            throw new IllegalArgumentException("Invalid payload digest");
        }
        if (!reportingStartUtc.isBefore(reportingEndUtc)) {
            throw new IllegalArgumentException("Invalid reporting interval");
        }
        if (!"UTC".equals(reportingTimezone)) {
            throw new IllegalArgumentException("Unsupported reporting timezone");
        }
        // ingestedAt is null for inserts, populated by PostgreSQL on readback.
    }

    private static void checkText(String text, int max, String field) {
        if (text == null || text.isBlank() || text.length() > max) {
            throw new IllegalArgumentException("Invalid " + field);
        }
    }
}
