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
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TrendController {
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
        guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER", "BOARD_VIEWER");
        if (!enabled) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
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
