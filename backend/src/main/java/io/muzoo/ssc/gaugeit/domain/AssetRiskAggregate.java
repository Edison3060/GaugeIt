package io.muzoo.ssc.gaugeit.domain;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record AssetRiskAggregate(String stableKey, String selectedAlias, Group group) {
    private static final Pattern KEY = Pattern.compile("asset-[0-9a-f]{12}");
    private static final Pattern ALIAS = Pattern.compile("alias-[0-9a-f]{12}");

    public enum Group { EDGE, INTERNAL }

    public AssetRiskAggregate {
        if (stableKey == null || !KEY.matcher(stableKey).matches()) {
            throw new IllegalArgumentException("INVALID_ASSET_KEY");
        }
        if (selectedAlias == null || !ALIAS.matcher(selectedAlias).matches()) {
            throw new IllegalArgumentException("INVALID_ASSET_ALIAS");
        }
        Objects.requireNonNull(group);
    }

    public record Snapshot(UUID tenantId, Instant periodStartUtc, Instant periodEndUtc,
                           Instant sourceCutoffUtc, String producerRevision, String fixtureSha256,
                           long eligibleAssetCount, List<AssetRiskAggregate> assets) {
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
        }
    }
}
