package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.MttrMetrics;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class ReportNarrativeService {
    public enum Metric { AFFECTED_ASSETS, SLA_BREACHES, VERIFIED_RESOLUTIONS }

    public record Claim(Metric metric, String snapshotId, String text) {}
    public record Mean(long totalSeconds, long resolvedTickets, BigDecimal meanSeconds) {}
    public record RiskChange(String methodId, String cohortId, String policyRevision, Mean baseline,
                             Mean selected, BigDecimal changeSeconds, BigDecimal percentChange, String text) {}

    public List<Claim> summarize(PostureSnapshot current) {
        var coverage = current.metrics();
        var tickets = current.tickets();
        var claims = new ArrayList<Claim>();
        if (coverage.eligibleAssets() > 0) {
            claims.add(new Claim(Metric.AFFECTED_ASSETS, current.snapshotId(),
                String.format(Locale.ROOT, "%d of %d eligible distinct assets were affected at the source cutoff.",
                    coverage.affectedAssets(), coverage.eligibleAssets())));
        }
        if (tickets != null) {
            if (tickets.slaEvaluatedAtCutoff() > 0) {
                claims.add(new Claim(Metric.SLA_BREACHES, current.snapshotId(),
                    String.format(Locale.ROOT, "%d of %d evaluated tickets breached SLA at the source cutoff.",
                        tickets.slaBreachedAtCutoff(), tickets.slaEvaluatedAtCutoff())));
            }
            claims.add(new Claim(Metric.VERIFIED_RESOLUTIONS, current.snapshotId(),
                String.format(Locale.ROOT, "%d ticket resolutions were independently verified during the selected window.",
                    tickets.verifiedResolvedInWindow())));
        }
        return List.copyOf(claims);
    }

    public RiskChange compare(PostureSnapshot previous, PostureSnapshot current) {
        var comparison = TrendComparisonService.compare(previous, current);
        if (comparison == null || comparison.absoluteChangeSeconds() == null) return null;

        var baseline = mean(previous.tickets().mttr());
        var currentMetrics = current.tickets().mttr();
        var selected = mean(currentMetrics);
        int sign = comparison.absoluteChangeSeconds().signum();
        String direction = switch (sign) {
            case -1 -> "decreased";
            case 1 -> "increased";
            default -> "was unchanged";
        };
        String text = "Mean verified remediation time %s between the two measured quarters."
            .formatted(direction);
        return new RiskChange(currentMetrics.methodId(), currentMetrics.cohortId(), currentMetrics.policyRevision(),
            baseline, selected, comparison.absoluteChangeSeconds(), comparison.percentChange(), text);
    }

    private static Mean mean(MttrMetrics metrics) {
        return new Mean(metrics.totalResolutionSeconds(), metrics.resolvedTickets(), metrics.meanSeconds());
    }
}
