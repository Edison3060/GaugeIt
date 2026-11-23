package io.muzoo.ssc.gaugeit.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Optional;

public enum MetricDefinition {
    NET_ELIGIBLE_V0(MetricValue.PROVISIONAL_METHOD),
    FIXTURE_COVERED_ASSETS_V1("fixture-covered-assets-v1");

    private final String id;

    MetricDefinition(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<BigDecimal> percentage(long numerator, long denominator) {
        if (denominator == 0) return Optional.empty();
        return Optional.of(BigDecimal.valueOf(numerator)
            .multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(denominator), MathContext.DECIMAL128));
    }
}
