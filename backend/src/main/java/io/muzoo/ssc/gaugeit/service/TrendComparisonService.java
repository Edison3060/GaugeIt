package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.MttrMetrics;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import java.math.BigDecimal;
import java.math.MathContext;

public final class TrendComparisonService {
    public enum Status {
        AVAILABLE, ZERO_BASELINE, NO_PREVIOUS_WINDOW, MISSING_BASELINE_MTTR,
        METHOD_CHANGED, COHORT_CHANGED, POLICY_CHANGED, NO_RESOLVED_TICKETS
    }

    public record Comparison(Status status, BigDecimal absoluteChangeSeconds, BigDecimal percentChange) {}

    private TrendComparisonService() {}

    public static Comparison compare(PostureSnapshot previous, PostureSnapshot current) {
        var now = mttr(current);
        if (now == null) return null;
        if (previous == null || !previous.reportingEndUtc().equals(current.reportingStartUtc())
            || !previous.tenantId().equals(current.tenantId())
            || !previous.sourceNamespace().equals(current.sourceNamespace())) {
            return unavailable(Status.NO_PREVIOUS_WINDOW);
        }
        var before = mttr(previous);
        if (before == null) return unavailable(Status.MISSING_BASELINE_MTTR);
        if (!before.methodId().equals(now.methodId())) return unavailable(Status.METHOD_CHANGED);
        if (!before.cohortId().equals(now.cohortId())) return unavailable(Status.COHORT_CHANGED);
        if (!before.policyRevision().equals(now.policyRevision())) return unavailable(Status.POLICY_CHANGED);
        if (before.resolvedTickets() == 0 || now.resolvedTickets() == 0) {
            return unavailable(Status.NO_RESOLVED_TICKETS);
        }

        BigDecimal baselineTotal = BigDecimal.valueOf(before.totalResolutionSeconds());
        BigDecimal baselineCount = BigDecimal.valueOf(before.resolvedTickets());
        BigDecimal currentCount = BigDecimal.valueOf(now.resolvedTickets());
        BigDecimal baselineScaled = baselineTotal.multiply(currentCount);
        BigDecimal difference = BigDecimal.valueOf(now.totalResolutionSeconds())
            .multiply(baselineCount).subtract(baselineScaled);
        BigDecimal absolute = difference.divide(baselineCount.multiply(currentCount), MathContext.DECIMAL128);
        if (baselineTotal.signum() == 0) return new Comparison(Status.ZERO_BASELINE, absolute, null);
        BigDecimal percent = difference.movePointRight(2).divide(baselineScaled, MathContext.DECIMAL128);
        return new Comparison(Status.AVAILABLE, absolute, percent);
    }

    private static MttrMetrics mttr(PostureSnapshot snapshot) {
        return snapshot == null || snapshot.tickets() == null ? null : snapshot.tickets().mttr();
    }

    private static Comparison unavailable(Status status) {
        return new Comparison(status, null, null);
    }
}
