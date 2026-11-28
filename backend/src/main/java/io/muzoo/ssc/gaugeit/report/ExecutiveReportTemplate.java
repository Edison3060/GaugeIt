package io.muzoo.ssc.gaugeit.report;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.domain.TicketTrendMetrics;
import io.muzoo.ssc.gaugeit.service.FreshnessService;
import io.muzoo.ssc.gaugeit.service.TrendService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ExecutiveReportTemplate {
    public record Interval(Instant startUtc, Instant endUtc, String timezone) {}
    public record Source(String snapshotId, String namespace, String schemaVersion, String producerRevision,
                         String digest, Interval interval, Instant cutoffUtc, Instant importedAtUtc) {}
    public record Coverage(String methodId, long affectedAssets, long eligibleAssets, long excludedAssets,
                           BigDecimal affectedPercent) {}
    public record Tickets(String methodId, long slaBreached, long slaEvaluated, BigDecimal slaBreachPercent,
                          long verifiedResolved) {}
    public enum Limitation {
        SYNTHETIC_EVIDENCE, HUMAN_REVIEW_REQUIRED, SOURCE_UNAVAILABLE, EMPTY_ASSET_POPULATION,
        TICKET_METRICS_UNAVAILABLE, EMPTY_SLA_POPULATION, STALE_SOURCE, SOURCE_TIMING_UNVERIFIED
    }
    public record Draft(int templateRevision, String status, String reviewer, UUID tenantId, int year, int quarter,
                        Interval interval, TrendService.Status windowStatus, Source source,
                        FreshnessService.Assessment freshness, Coverage coverage, Tickets tickets,
                        String exceptionsStatus, List<Limitation> limitations, List<String> recommendations) {}

    private final TrendService trends;
    private final FreshnessService freshness;

    public ExecutiveReportTemplate(TrendService trends, FreshnessService freshness) {
        this.trends = trends;
        this.freshness = freshness;
    }

    public Draft draft(UUID tenantId, int year, int quarter) {
        var buckets = trends.read(tenantId, year, TrendService.Cadence.QUARTERLY);
        var bucket = buckets.get(quarter - 1);
        var snapshot = bucket.snapshot();
        var assessment = freshness.assess(snapshot);
        var coverage = coverage(snapshot);
        var tickets = tickets(snapshot);
        var limitations = limitations(coverage, tickets, assessment.status());
        return new Draft(1, "DRAFT", null, tenantId, year, quarter,
            new Interval(bucket.startUtc(), bucket.endUtc(), "UTC"), bucket.status(), source(snapshot),
            assessment, coverage, tickets, "UNVERIFIED", limitations,
            List.of("Verify the reporting scope and source evidence before sharing this draft."));
    }

    private static List<Limitation> limitations(Coverage coverage, Tickets tickets, FreshnessService.Status timing) {
        var limits = new ArrayList<>(List.of(Limitation.SYNTHETIC_EVIDENCE, Limitation.HUMAN_REVIEW_REQUIRED));
        if (coverage == null) {
            limits.add(Limitation.SOURCE_UNAVAILABLE);
        } else {
            if (coverage.eligibleAssets() == 0) limits.add(Limitation.EMPTY_ASSET_POPULATION);
            if (tickets == null) limits.add(Limitation.TICKET_METRICS_UNAVAILABLE);
            else if (tickets.slaEvaluated() == 0) limits.add(Limitation.EMPTY_SLA_POPULATION);
            switch (timing) {
                case STALE -> limits.add(Limitation.STALE_SOURCE);
                case MISSING_IMPORT_TIME, INVALID_TIME_ORDER -> limits.add(Limitation.SOURCE_TIMING_UNVERIFIED);
                default -> { }
            }
        }
        return List.copyOf(limits);
    }

    static Source source(PostureSnapshot snapshot) {
        if (snapshot == null) return null;
        return new Source(snapshot.snapshotId(), snapshot.sourceNamespace(), snapshot.sourceSchemaVersion(),
            snapshot.producerRevision(), snapshot.payloadSha256(),
            new Interval(snapshot.reportingStartUtc(), snapshot.reportingEndUtc(), snapshot.reportingTimezone()),
            snapshot.sourceCutoffUtc(), snapshot.ingestedAt());
    }

    private static Coverage coverage(PostureSnapshot snapshot) {
        if (snapshot == null) return null;
        var metrics = snapshot.metrics();
        return new Coverage(metrics.populationMethodId(), metrics.affectedAssets(), metrics.eligibleAssets(),
            metrics.excludedAssets(), metrics.affectedPercent().orElse(null));
    }

    private static Tickets tickets(PostureSnapshot snapshot) {
        if (snapshot == null || snapshot.tickets() == null) return null;
        var tickets = snapshot.tickets();
        return new Tickets(TicketTrendMetrics.METHOD, tickets.slaBreachedAtCutoff(), tickets.slaEvaluatedAtCutoff(),
            tickets.slaBreachPercent().orElse(null), tickets.verifiedResolvedInWindow());
    }
}
