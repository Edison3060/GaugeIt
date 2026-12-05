package io.muzoo.ssc.gaugeit.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Set;

public record MttrMetrics(String methodId, String cohortId, String policyRevision,
    long totalResolutionSeconds, long resolvedTickets) {

    private static final Set<String> METHODS = Set.of("synthetic-import-to-verified-v1", "synthetic-triage-to-verified-v1");
    private static final String ALL_VERIFIED = "synthetic-all-verified-v1";
    private static final Set<String> COHORTS = Set.of(ALL_VERIFIED, "synthetic-standard-verified-v1");
    private static final Set<String> POLICIES = Set.of("synthetic-policy-v1", "synthetic-policy-v2");
    private static final long MAX_SAFE_INTEGER = 9_007_199_254_740_991L;

    public MttrMetrics {
        if (methodId == null || cohortId == null || policyRevision == null
            || !METHODS.contains(methodId) || !COHORTS.contains(cohortId) || !POLICIES.contains(policyRevision)) {
            throw new IllegalArgumentException("UNKNOWN_METHOD");
        }
        if (totalResolutionSeconds < 0 || totalResolutionSeconds > MAX_SAFE_INTEGER
            || resolvedTickets < 0 || resolvedTickets > MAX_SAFE_INTEGER
            || resolvedTickets == 0 && totalResolutionSeconds != 0) {
            throw new IllegalArgumentException("INVALID_COUNTS");
        }
    }

    public void requireWithin(long verified) {
        if (resolvedTickets > verified || ALL_VERIFIED.equals(cohortId) && resolvedTickets != verified) {
            throw new IllegalArgumentException("INVALID_COUNTS");
        }
    }

    public BigDecimal meanSeconds() {
        return resolvedTickets == 0 ? null : BigDecimal.valueOf(totalResolutionSeconds)
            .divide(BigDecimal.valueOf(resolvedTickets), MathContext.DECIMAL128);
    }
}
