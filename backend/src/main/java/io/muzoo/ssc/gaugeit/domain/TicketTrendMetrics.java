package io.muzoo.ssc.gaugeit.domain;

import java.math.BigDecimal;
import java.util.Optional;

public record TicketTrendMetrics(long populationAtCutoff, long openAtCutoff,
    long verifiedResolvedInWindow, long slaEvaluatedAtCutoff, long slaBreachedAtCutoff, MttrMetrics mttr) {

    public static final String METHOD = "synthetic-distinct-ticket-window-v1";
    private static final long MAX_SAFE_INTEGER = 9_007_199_254_740_991L;

    public TicketTrendMetrics(long populationAtCutoff, long openAtCutoff, long verifiedResolvedInWindow,
                              long slaEvaluatedAtCutoff, long slaBreachedAtCutoff) {
        this(populationAtCutoff, openAtCutoff, verifiedResolvedInWindow, slaEvaluatedAtCutoff, slaBreachedAtCutoff, null);
    }

    public TicketTrendMetrics {
        if (populationAtCutoff < 0 || populationAtCutoff > MAX_SAFE_INTEGER
            || openAtCutoff < 0 || openAtCutoff > populationAtCutoff
            || verifiedResolvedInWindow < 0 || verifiedResolvedInWindow > populationAtCutoff
            || slaEvaluatedAtCutoff < 0 || slaEvaluatedAtCutoff > populationAtCutoff
            || slaBreachedAtCutoff < 0 || slaBreachedAtCutoff > slaEvaluatedAtCutoff) {
            throw new IllegalArgumentException("INVALID_COUNTS");
        }
        if (mttr != null) mttr.requireWithin(verifiedResolvedInWindow);
    }

    public Optional<BigDecimal> slaBreachPercent() {
        return MetricDefinition.percentage(slaBreachedAtCutoff, slaEvaluatedAtCutoff);
    }
}
