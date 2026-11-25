package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Group;
import io.muzoo.ssc.gaugeit.ingest.AssetRiskFixtureParser;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class AssetHeatmapPreview {
    private static final int MINIMUM_COHORT = 3;

    public enum Status { OBSERVED, NO_EVIDENCE, WITHHELD }

    public record Period(Instant startUtc, Instant endUtc, Instant cutoffUtc, String fixtureSha256) {}
    public record Assignments(long critical, long high, long medium, long low, long info, long unknown) {}
    public record Row(Group group, int eligibleAssets, Assignments assignments) {}
    public record View(Status status, Period period, List<Row> groups, String methodId, String populationMethod) {}

    private AssetHeatmapPreview() {}

    public static View fromFixture(UUID tenant, byte[] bytes) {
        AssetRiskService.Review review;
        try {
            var snapshot = AssetRiskFixtureParser.read(bytes, tenant);
            review = new AssetRiskService().summarize(tenant, snapshot);
        } catch (IllegalArgumentException invalidFixture) {
            return noEvidence();
        }
        if (review.groups().isEmpty()) return noEvidence();
        if (review.groups().stream().anyMatch(group -> group.measures().eligibleAssets() < MINIMUM_COHORT)) {
            return view(Status.WITHHELD, null, List.of());
        }

        var rows = review.groups().stream()
            .map(AssetRiskService.RankedGroup::measures)
            .sorted(Comparator.comparing(AssetRiskService.GroupMeasures::group))
            .map(group -> {
                var counts = group.openAssignments();
                return new Row(group.group(), group.eligibleAssets(), new Assignments(counts.critical(),
                    counts.high(), counts.medium(), counts.low(), counts.info(), counts.unknown()));
            }).toList();
        return view(Status.OBSERVED, new Period(review.periodStartUtc(), review.periodEndUtc(),
            review.sourceCutoffUtc(), review.fixtureSha256()), rows);
    }

    public static View noEvidence() {
        return view(Status.NO_EVIDENCE, null, List.of());
    }

    private static View view(Status status, Period period, List<Row> groups) {
        return new View(status, period, groups, AssetRiskService.METHOD_ID, AssetRiskAggregate.POPULATION_METHOD);
    }
}
