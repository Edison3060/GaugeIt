package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.domain.TicketTrendMetrics;
import io.muzoo.ssc.gaugeit.security.TenantGuard;
import io.muzoo.ssc.gaugeit.service.FreshnessService;
import io.muzoo.ssc.gaugeit.service.TrendComparisonService;
import io.muzoo.ssc.gaugeit.service.TrendService;
import io.muzoo.ssc.gaugeit.service.TrendService.Cadence;
import io.muzoo.ssc.gaugeit.service.TrendService.Status;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TrendController {
    private static final Set<String> DASHBOARD_FIELDS = Set.of("year", "quarter", "source", "metric");

    public enum DashboardMetric { AFFECTED_ASSETS, SLA_BREACHES, VERIFIED_RESOLUTIONS }
    public record DashboardQuarter(UUID tenantId, int year, int quarter, String source, DashboardMetric metric,
        String dataStatus, Period period, FreshnessService.Assessment freshness, Long selectedCount) {}

    public record Series(int year, Cadence cadence, String dataStatus, List<Period> buckets,
                         FreshnessService.Assessment freshness) {}
    public record Period(Instant startUtc, Instant endUtc, Status status, Observation observation,
                         TrendComparisonService.Comparison mttrComparison) {}
    public record Observation(String snapshotId, String sourceSchemaVersion, String producerRevision,
        String sourceDigest, Instant sourceCutoffUtc, String populationMethodId, long eligibleAssets,
        long affectedAssets, long excludedAssets, BigDecimal affectedPercent, Tickets tickets, Mttr mttr) {}
    public record Mttr(String methodId, String cohortId, String policyRevision, long totalResolutionSeconds,
        long resolvedTickets, BigDecimal meanSeconds) {}
    public record Tickets(String methodId, long populationAtCutoff, long openAtCutoff,
        long verifiedResolvedInWindow, long slaEvaluatedAtCutoff, long slaBreachedAtCutoff,
        BigDecimal slaBreachPercent) {}

    private final TenantGuard guard;
    private final TrendService trends;
    private final FreshnessService freshness;
    private final boolean enabled;

    public TrendController(TenantGuard guard, TrendService trends, FreshnessService freshness,
                           @Value("${gaugeit.synthetic.preview.enabled:false}") boolean enabled) {
        this.guard = guard;
        this.trends = trends;
        this.freshness = freshness;
        this.enabled = enabled;
    }

    @GetMapping(path = "/api/v1/tenants/{tenantId}/trends", produces = MediaType.APPLICATION_JSON_VALUE)
    public Series read(@PathVariable UUID tenantId, @RequestParam int year,
                       @RequestParam Cadence cadence, Authentication authentication) {
        requirePreview(tenantId, authentication);
        if (year < 1 || year > 9998) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var periods = new ArrayList<Period>();
        PostureSnapshot previous = null;
        PostureSnapshot latest = null;
        for (var bucket : trends.read(tenantId, year, cadence)) {
            var current = bucket.snapshot();
            periods.add(new Period(bucket.startUtc(), bucket.endUtc(), bucket.status(),
                current == null ? null : observation(current), TrendComparisonService.compare(previous, current)));
            previous = current;
            if (current != null) latest = current;
        }
        return new Series(year, cadence, "SYNTHETIC_NOT_APPROVED", List.copyOf(periods), freshness.assess(latest));
    }

    @GetMapping(path = "/api/v1/tenants/{tenantId}/dashboard", produces = MediaType.APPLICATION_JSON_VALUE)
    public DashboardQuarter readQuarter(@PathVariable UUID tenantId,
            @RequestParam MultiValueMap<String, String> selectors, Authentication authentication) {
        requirePreview(tenantId, authentication);
        if (!selectors.keySet().equals(DASHBOARD_FIELDS)
                || selectors.values().stream().anyMatch(values -> values.size() != 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        String yearText = selectors.getFirst("year");
        String quarterText = selectors.getFirst("quarter");
        String source = selectors.getFirst("source");
        if (!yearText.matches("[1-9][0-9]{0,3}") || !quarterText.matches("[1-4]")
                || !TrendService.SOURCE.equals(source)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        int year = Integer.parseInt(yearText);
        int quarter = Integer.parseInt(quarterText);
        if (year > 9998) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        DashboardMetric metric;
        try {
            metric = DashboardMetric.valueOf(selectors.getFirst("metric"));
        } catch (IllegalArgumentException invalid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        var buckets = trends.read(tenantId, year, Cadence.QUARTERLY);
        var bucket = buckets.get(quarter - 1);
        var snapshot = bucket.snapshot();
        var previous = quarter == 1 ? null : buckets.get(quarter - 2).snapshot();
        var projection = snapshot == null ? null : observation(snapshot);
        var period = new Period(bucket.startUtc(), bucket.endUtc(), bucket.status(), projection,
            TrendComparisonService.compare(previous, snapshot));
        return new DashboardQuarter(tenantId, year, quarter, source, metric, "SYNTHETIC_NOT_APPROVED",
            period, freshness.assess(snapshot), selectedCount(metric, projection));
    }

    private void requirePreview(UUID tenantId, Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER", "BOARD_VIEWER");
        if (!enabled) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private static Long selectedCount(DashboardMetric metric, Observation observation) {
        if (observation == null) return null;
        var tickets = observation.tickets();
        return switch (metric) {
            case AFFECTED_ASSETS -> observation.affectedAssets();
            case SLA_BREACHES -> tickets == null ? null : Long.valueOf(tickets.slaBreachedAtCutoff());
            case VERIFIED_RESOLUTIONS -> tickets == null ? null : Long.valueOf(tickets.verifiedResolvedInWindow());
        };
    }

    private static Observation observation(PostureSnapshot snapshot) {
        var assets = snapshot.metrics();
        var tickets = snapshot.tickets();
        var mttr = tickets == null ? null : tickets.mttr();
        return new Observation(snapshot.snapshotId(), snapshot.sourceSchemaVersion(), snapshot.producerRevision(),
            snapshot.payloadSha256(), snapshot.sourceCutoffUtc(), assets.populationMethodId(),
            assets.eligibleAssets(), assets.affectedAssets(), assets.excludedAssets(),
            assets.affectedPercent().orElse(null), tickets == null ? null : new Tickets(TicketTrendMetrics.METHOD,
                tickets.populationAtCutoff(), tickets.openAtCutoff(), tickets.verifiedResolvedInWindow(),
                tickets.slaEvaluatedAtCutoff(), tickets.slaBreachedAtCutoff(), tickets.slaBreachPercent().orElse(null)),
            mttr == null ? null : new Mttr(mttr.methodId(), mttr.cohortId(), mttr.policyRevision(),
                mttr.totalResolutionSeconds(), mttr.resolvedTickets(), mttr.meanSeconds()));
    }
}
