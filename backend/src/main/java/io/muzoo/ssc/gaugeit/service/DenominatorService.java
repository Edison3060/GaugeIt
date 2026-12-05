package io.muzoo.ssc.gaugeit.service;

import static io.muzoo.ssc.gaugeit.domain.MetricDefinition.FIXTURE_COVERED_ASSETS_V1;
import static io.muzoo.ssc.gaugeit.domain.MetricDefinition.NET_ELIGIBLE_V0;

import io.muzoo.ssc.gaugeit.domain.MetricDefinition;
import io.muzoo.ssc.gaugeit.domain.MetricValue;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public final class DenominatorService {
    private static final Pattern SCOPE_ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");

    public enum Status {
        AVAILABLE, ZERO_DENOMINATOR, MISSING_DENOMINATOR
    }

    public record Result(MetricDefinition definition, String coverageScopeId,
        Long denominatorAssets, Optional<BigDecimal> affectedPercent, Status status) {}

    private DenominatorService() {}

    public static Result fromImported(MetricValue metrics) {
        Objects.requireNonNull(metrics);
        return result(NET_ELIGIBLE_V0, null, metrics.eligibleAssets(), metrics.affectedAssets());
    }

    public static Result fromCoveredFixture(String scopeId, Long grossEligibleAssets,
        long excludedAssets, long affectedAssets) {
        if (scopeId == null || !SCOPE_ID.matcher(scopeId).matches()) {
            throw new IllegalArgumentException("INVALID_COVERAGE_SCOPE");
        }
        if (affectedAssets < 0 || excludedAssets < 0) {
            throw new IllegalArgumentException("INVALID_COUNTS");
        }
        if (grossEligibleAssets == null) {
            return new Result(FIXTURE_COVERED_ASSETS_V1, scopeId, null,
                Optional.empty(), Status.MISSING_DENOMINATOR);
        }
        if (grossEligibleAssets < excludedAssets) {
            throw new IllegalArgumentException("INVALID_COUNTS");
        }
        long netEligible = grossEligibleAssets - excludedAssets;
        if (affectedAssets > netEligible) {
            throw new IllegalArgumentException("INVALID_COUNTS");
        }
        return result(FIXTURE_COVERED_ASSETS_V1, scopeId, netEligible, affectedAssets);
    }

    private static Result result(MetricDefinition definition, String scopeId,
        long denominator, long affectedAssets) {
        return new Result(definition, scopeId, denominator,
            MetricDefinition.percentage(affectedAssets, denominator),
            denominator == 0 ? Status.ZERO_DENOMINATOR : Status.AVAILABLE);
    }
}
