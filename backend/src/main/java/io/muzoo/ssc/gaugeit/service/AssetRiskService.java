package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.AssetCriticality;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.BusinessExposure;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Group;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.OpenAssignments;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Snapshot;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class AssetRiskService {
    public static final String METHOD_ID = "fixture-open-critical-assignment-count-v1";
    public static final String ASSIGNMENT_UNIT = "open ticket–asset assignments at source cutoff";

    public record ExposureCounts(long customerFacingAssets, long internalOnlyAssets, long unavailableAssets) {}
    public record CriticalityCounts(long highAssets, long standardAssets, long unavailableAssets) {}
    public record EpssEvidence(long assetsWithReportedEpss, BigDecimal maxReportedProbability, LocalDate asOfDateUtc) {}
    public record GroupMeasures(Group group, int eligibleAssets, long assetsWithOpenAssignments,
                                OpenAssignments openAssignments, ExposureCounts businessExposure,
                                CriticalityCounts assetCriticality, EpssEvidence epss) {}
    public record RankedGroup(Integer criticalRank, GroupMeasures measures) {}

    public record Review(String methodId, String assignmentUnit, String populationMethod, long eligibleAssets,
                         Instant periodStartUtc, Instant periodEndUtc, Instant sourceCutoffUtc,
                         String producerRevision, String fixtureSha256, List<RankedGroup> groups) {
        public Review {
            groups = List.copyOf(groups);
        }
    }

    public Review summarize(UUID localTenant, Snapshot snapshot) {
        if (!snapshot.tenantId().equals(localTenant)) throw new IllegalArgumentException("TENANT_MISMATCH");
        var grouped = snapshot.assets().stream().collect(Collectors.groupingBy(
            AssetRiskAggregate::group, () -> new EnumMap<>(Group.class), Collectors.toList()));
        var groups = grouped.entrySet().stream()
            .map(group -> summarizeGroup(group.getKey(), group.getValue(), snapshot.epssAsOfDateUtc()))
            .sorted(Comparator.<GroupMeasures>comparingLong(group -> group.openAssignments().critical()).reversed()
                .thenComparing(GroupMeasures::group))
            .toList();
        return new Review(METHOD_ID, ASSIGNMENT_UNIT, AssetRiskAggregate.POPULATION_METHOD,
            snapshot.eligibleAssetCount(), snapshot.periodStartUtc(), snapshot.periodEndUtc(),
            snapshot.sourceCutoffUtc(), snapshot.producerRevision(), snapshot.fixtureSha256(), rank(groups));
    }

    private static GroupMeasures summarizeGroup(Group group, List<AssetRiskAggregate> assets, LocalDate epssDate) {
        var counts = assets.stream().map(AssetRiskAggregate::openAssignments)
            .reduce(OpenAssignments.ZERO, OpenAssignments::plus);
        long withOpen = assets.stream().filter(asset -> asset.openAssignments().total() > 0).count();
        var exposure = classifications(assets, AssetRiskAggregate::businessExposure, BusinessExposure.class);
        var criticality = classifications(assets, AssetRiskAggregate::assetCriticality, AssetCriticality.class);
        long customerFacing = exposure.getOrDefault(BusinessExposure.CUSTOMER_FACING, 0L);
        long internal = exposure.getOrDefault(BusinessExposure.INTERNAL_ONLY, 0L);
        long high = criticality.getOrDefault(AssetCriticality.HIGH, 0L);
        long standard = criticality.getOrDefault(AssetCriticality.STANDARD, 0L);
        var epss = assets.stream().map(AssetRiskAggregate::maxOpenFindingEpss).filter(Objects::nonNull).toList();
        var maxEpss = epss.stream().max(BigDecimal::compareTo).orElse(null);
        return new GroupMeasures(group, assets.size(), withOpen, counts,
            new ExposureCounts(customerFacing, internal, assets.size() - customerFacing - internal),
            new CriticalityCounts(high, standard, assets.size() - high - standard),
            new EpssEvidence(epss.size(), maxEpss, epss.isEmpty() ? null : epssDate));
    }

    private static <T extends Enum<T>> Map<T, Long> classifications(
            List<AssetRiskAggregate> assets, Function<AssetRiskAggregate, T> classify, Class<T> type) {
        var results = new EnumMap<T, Long>(type);
        for (var asset : assets) {
            T category = classify.apply(asset);
            if (category != null) results.merge(category, 1L, Long::sum);
        }
        return results;
    }

    private static List<RankedGroup> rank(List<GroupMeasures> groups) {
        var ranked = new ArrayList<RankedGroup>();
        long precedingCount = -1;
        int rank = 0;
        for (var group : groups) {
            long count = group.openAssignments().critical();
            if (count != precedingCount) rank = ranked.size() + 1;
            ranked.add(new RankedGroup(count == 0 ? null : rank, group));
            precedingCount = count;
        }
        return ranked;
    }
}
