package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.service.DataQualityService.Assessment;
import io.muzoo.ssc.gaugeit.service.DataQualityService.Point;
import io.muzoo.ssc.gaugeit.service.DataQualityService.Reason;
import java.util.List;
import java.util.UUID;

public record QualityReview(UUID tenantId, String seriesId, String fixtureSha256, boolean comparisonAvailable,
    List<WindowReview> windows) {

    public record Caveat(Reason code, String message) {}

    public record WindowReview(String periodStartUtc, String periodEndUtc, String sourceCutoffUtc,
        Long sourceAgeSeconds, int requiredPartitions, Integer coveredPartitions, Long eligibleAssets,
        Long affectedAssets, List<Caveat> caveats) {}

    public static QualityReview from(UUID tenantId, String seriesId, String fixtureSha256, Assessment assessment) {
        return new QualityReview(tenantId, seriesId, fixtureSha256, assessment.comparisonAvailable(),
            assessment.points().stream().map(QualityReview::window).toList());
    }

    private static WindowReview window(Point point) {
        return new WindowReview(point.window().startUtc().toString(), point.window().endUtc().toString(),
            point.cutoffUtc() == null ? null : point.cutoffUtc().toString(), point.sourceAgeSeconds(),
            point.requiredPartitions(), point.coveredPartitions(), point.eligibleAssets(), point.affectedAssets(),
            point.reasons().stream().map(QualityReview::caveat).toList());
    }

    private static Caveat caveat(Reason reason) {
        String message = switch (reason) {
            case MISSING_WINDOW -> "No snapshot covers this reporting window.";
            case MISSING_COVERAGE -> "Source coverage is unavailable.";
            case PARTIAL_COVERAGE -> "Only part of the required source scope was covered.";
            case MISSING_DENOMINATOR -> "The eligible asset count is unavailable.";
            case INSUFFICIENT_DENOMINATOR -> "The eligible asset count is below the review threshold.";
            case MISSING_MEASURE -> "The affected asset count is unavailable.";
            case INCOMPATIBLE_METHODOLOGY -> "The calculation method or population revision differs from the review plan.";
            case INCOMPATIBLE_SOURCE -> "The source differs from the review plan.";
            case CUTOFF_ORDER -> "Source cutoffs do not follow reporting-window order.";
            case FUTURE_CUTOFF -> "The source cutoff is after the review time.";
            case STALE -> "The latest source cutoff exceeds the permitted age.";
        };
        return new Caveat(reason, message);
    }
}
