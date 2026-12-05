package io.muzoo.ssc.gaugeit.domain;

import java.time.Instant;
import java.util.UUID;

public record ControlMapping(UUID id, FrameworkVersion reference, Source source,
                             ReviewState reviewState, Instant createdAtUtc, Review review) {
    public enum ReviewState { CANDIDATE, REVIEWED }
    public enum ReviewRationale { AGGREGATE_SIGNAL_RELEVANT }

    public record Review(String actor, Instant reviewedAtUtc, ReviewRationale rationale) {}

    public record Source(String snapshotId, String sourceNamespace, String schemaVersion, String producerRevision,
                         String digest, Instant startUtc, Instant endUtc, Instant cutoffUtc,
                         String reportingTimezone, String populationMethodId, long affectedAssets,
                         long eligibleAssets, long excludedAssets) {
        public static Source from(PostureSnapshot snapshot) {
            var metrics = snapshot.metrics();
            return new Source(snapshot.snapshotId(), snapshot.sourceNamespace(), snapshot.sourceSchemaVersion(),
                snapshot.producerRevision(), snapshot.payloadSha256(), snapshot.reportingStartUtc(),
                snapshot.reportingEndUtc(), snapshot.sourceCutoffUtc(), snapshot.reportingTimezone(),
                metrics.populationMethodId(), metrics.affectedAssets(), metrics.eligibleAssets(),
                metrics.excludedAssets());
        }
    }

    public String evidenceCategory() {
        return "SYNTHETIC_AGGREGATE_POSTURE";
    }

    public String limitations() {
        return "MAPPING_ONLY_NO_CONTROL_TEST";
    }
}
