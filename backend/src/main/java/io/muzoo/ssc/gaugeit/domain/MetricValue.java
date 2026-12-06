package io.muzoo.ssc.gaugeit.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * Synthetic-only aggregate counts. Exclusions are outside the eligible denominator.
 * Percentages are derived in process and are never stored as source facts.
 */
public record MetricValue(String populationMethodId, long eligibleAssets, long affectedAssets, long excludedAssets) {
    public static final String PROVISIONAL_METHOD = "distinct-eligible-assets-v0";
    public static final String PATCHIT_METHOD = "patchit-posture-metrics/0";
    public static final String PATCHIT_AGGREGATION_METHOD = "patchit-posture-aggregation/0";

    public MetricValue {
        Objects.requireNonNull(populationMethodId, "populationMethodId");
        if (!PROVISIONAL_METHOD.equals(populationMethodId)
                && !PATCHIT_METHOD.equals(populationMethodId)
                && !PATCHIT_AGGREGATION_METHOD.equals(populationMethodId)) {
            throw new IllegalArgumentException("Unsupported population method");
        }
        if (eligibleAssets < 0 || affectedAssets < 0 || excludedAssets < 0 || affectedAssets > eligibleAssets) {
            throw new IllegalArgumentException("Invalid aggregate counts");
        }
    }

    /** Missing denominator is N/A rather than 0% or a safety assertion. */
    public Optional<BigDecimal> affectedPercent() {
        return MetricDefinition.percentage(affectedAssets, eligibleAssets);
    }
}
