package io.muzoo.ssc.gaugeit.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record AssetRiskAggregate(String stableKey, String selectedAlias, Group group,
                                 OpenAssignments openAssignments, BusinessExposure businessExposure,
                                 AssetCriticality assetCriticality, BigDecimal maxOpenFindingEpss) {
    public static final String POPULATION_METHOD = "fixture-complete-distinct-assets-v1";
    private static final Pattern KEY = Pattern.compile("asset-[0-9a-f]{12}");
    private static final Pattern ALIAS = Pattern.compile("alias-[0-9a-f]{12}");

    public enum Group { EDGE, INTERNAL }
    public enum BusinessExposure { CUSTOMER_FACING, INTERNAL_ONLY }
    public enum AssetCriticality { HIGH, STANDARD }

    public AssetRiskAggregate {
        if (stableKey == null || !KEY.matcher(stableKey).matches()) {
            throw new IllegalArgumentException("INVALID_ASSET_KEY");
        }
        if (selectedAlias == null || !ALIAS.matcher(selectedAlias).matches()) {
            throw new IllegalArgumentException("INVALID_ASSET_ALIAS");
        }
        Objects.requireNonNull(group);
        if (openAssignments.total() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("INVALID_ASSIGNMENT_COUNT");
        }
        if (maxOpenFindingEpss != null && (maxOpenFindingEpss.signum() < 0
                || maxOpenFindingEpss.compareTo(BigDecimal.ONE) > 0
                || maxOpenFindingEpss.scale() > 6 || openAssignments.total() == 0)) {
            throw new IllegalArgumentException("INVALID_EPSS_EVIDENCE");
        }
    }

    public record OpenAssignments(long total, long critical, long high, long medium, long low,
                                  long info, long unknown) {
        public static final OpenAssignments ZERO = new OpenAssignments(0, 0, 0, 0, 0, 0, 0);

        public OpenAssignments {
            long remaining = total;
            for (long count : new long[]{critical, high, medium, low, info, unknown}) {
                if (count < 0 || count > remaining) {
                    throw new IllegalArgumentException("INVALID_SEVERITY_PARTITION");
                }
                remaining -= count;
            }
            if (remaining != 0) throw new IllegalArgumentException("INVALID_SEVERITY_PARTITION");
        }

        public OpenAssignments plus(OpenAssignments other) {
            return new OpenAssignments(Math.addExact(total, other.total), critical + other.critical,
                high + other.high, medium + other.medium, low + other.low, info + other.info,
                unknown + other.unknown);
        }
    }

    public record Snapshot(UUID tenantId, Instant periodStartUtc, Instant periodEndUtc,
                           Instant sourceCutoffUtc, String producerRevision, String fixtureSha256,
                           long eligibleAssetCount, LocalDate epssAsOfDateUtc, List<AssetRiskAggregate> assets) {
        private static final Pattern REVISION = Pattern.compile("rev-[0-9a-f]{12}");
        private static final Pattern DIGEST = Pattern.compile("[0-9a-f]{64}");

        public Snapshot {
            Objects.requireNonNull(tenantId);
            if (!periodStartUtc.isBefore(periodEndUtc) || sourceCutoffUtc.isBefore(periodEndUtc)) {
                throw new IllegalArgumentException("INVALID_REPORTING_WINDOW");
            }
            if (!REVISION.matcher(producerRevision).matches() || !DIGEST.matcher(fixtureSha256).matches()) {
                throw new IllegalArgumentException("INVALID_PROVENANCE");
            }
            assets = List.copyOf(assets);
            if (eligibleAssetCount != assets.size()) {
                throw new IllegalArgumentException("ASSET_POPULATION_MISMATCH");
            }
            var keys = new HashSet<String>();
            var aliases = new HashSet<String>();
            for (var asset : assets) {
                if (!keys.add(asset.stableKey())) throw new IllegalArgumentException("DUPLICATE_ASSET_KEY");
                if (!aliases.add(asset.selectedAlias())) throw new IllegalArgumentException("AMBIGUOUS_ASSET_ALIAS");
            }
            boolean hasEpss = assets.stream().anyMatch(asset -> asset.maxOpenFindingEpss() != null);
            if (hasEpss != (epssAsOfDateUtc != null)
                    || hasEpss && epssAsOfDateUtc.isAfter(sourceCutoffUtc.atOffset(ZoneOffset.UTC).toLocalDate())) {
                throw new IllegalArgumentException("INVALID_EPSS_DATE");
            }
        }
    }
}
