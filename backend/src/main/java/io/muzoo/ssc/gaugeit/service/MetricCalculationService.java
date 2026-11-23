package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.MetricDefinition;
import io.muzoo.ssc.gaugeit.domain.RemediationMethod;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Optional;

public final class MetricCalculationService {
    public enum Status {
        AVAILABLE, MISSING_METHOD, MISSING_MEASURE, UNKNOWN_METHOD, MIXED_METHODS,
        NO_RESOLVED_TICKETS, NO_SLA_ASSESSED_TICKETS
    }

    public record Aggregates(String mttrMethodId, Long totalResolutionSeconds, Long resolvedTickets,
        String slaMethodId, Long slaBreaches, Long slaAssessedTickets) {}

    public record Measure(String methodId, Optional<BigDecimal> value, Status status) {}

    public record Result(Measure meanResolutionSeconds, Measure slaBreachPercent) {}

    private MetricCalculationService() {}

    public static Result calculate(Aggregates input) {
        Long total = input.totalResolutionSeconds();
        Long resolved = input.resolvedTickets();
        Long breaches = input.slaBreaches();
        Long assessed = input.slaAssessedTickets();
        requireNonnegative(total, resolved, breaches, assessed);
        if (total != null && resolved != null && resolved == 0 && total > 0
                || breaches != null && assessed != null && breaches > assessed) {
            throw new IllegalArgumentException("INVALID_REMEDIATION_COUNTS");
        }

        String mttrMethod = input.mttrMethodId();
        String slaMethod = input.slaMethodId();
        if (mttrMethod != null && slaMethod != null && !mttrMethod.equals(slaMethod)) {
            return new Result(unavailable(null, Status.MIXED_METHODS), unavailable(null, Status.MIXED_METHODS));
        }

        Status mttr = status(mttrMethod, total, resolved, Status.NO_RESOLVED_TICKETS);
        Status sla = status(slaMethod, breaches, assessed, Status.NO_SLA_ASSESSED_TICKETS);

        var mean = mttr == Status.AVAILABLE
            ? new Measure(mttrMethod, Optional.of(BigDecimal.valueOf(total)
                .divide(BigDecimal.valueOf(resolved), MathContext.DECIMAL128)), mttr)
            : unavailable(mttrMethod, mttr);
        var rate = sla == Status.AVAILABLE
            ? new Measure(slaMethod, MetricDefinition.percentage(breaches, assessed), sla)
            : unavailable(slaMethod, sla);
        return new Result(mean, rate);
    }

    private static Status status(String methodId, Long numerator, Long count, Status zeroCount) {
        if (methodId == null) return Status.MISSING_METHOD;
        if (RemediationMethod.find(methodId).isEmpty()) return Status.UNKNOWN_METHOD;
        if (numerator == null || count == null) return Status.MISSING_MEASURE;
        return count == 0 ? zeroCount : Status.AVAILABLE;
    }

    private static Measure unavailable(String method, Status status) {
        return new Measure(RemediationMethod.find(method).map(RemediationMethod::id).orElse(null),
            Optional.empty(), status);
    }

    private static void requireNonnegative(Long... amounts) {
        for (Long amount : amounts) {
            if (amount != null && amount < 0) {
                throw new IllegalArgumentException("INVALID_REMEDIATION_COUNTS");
            }
        }
    }
}
