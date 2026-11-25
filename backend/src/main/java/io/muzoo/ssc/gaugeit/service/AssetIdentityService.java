package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Snapshot;
import java.util.UUID;

public final class AssetIdentityService {
    public enum Match { SAME_ASSET, DIFFERENT_ASSETS, UNKNOWN_ALIAS }

    public Match reconcile(UUID localTenant, Snapshot previous, String previousAlias,
                           Snapshot current, String currentAlias) {
        if (!previous.tenantId().equals(localTenant) || !current.tenantId().equals(localTenant)) {
            throw new IllegalArgumentException("TENANT_MISMATCH");
        }
        if (!previous.periodEndUtc().equals(current.periodStartUtc())
                || current.sourceCutoffUtc().isBefore(previous.sourceCutoffUtc())) {
            throw new IllegalArgumentException("INCOMPATIBLE_PERIODS");
        }
        var previousKey = resolve(previous, previousAlias);
        var currentKey = resolve(current, currentAlias);
        if (previousKey == null || currentKey == null) return Match.UNKNOWN_ALIAS;
        return previousKey.equals(currentKey) ? Match.SAME_ASSET : Match.DIFFERENT_ASSETS;
    }

    private String resolve(Snapshot snapshot, String alias) {
        return snapshot.assets().stream().filter(asset -> asset.selectedAlias().equals(alias))
            .map(AssetRiskAggregate::stableKey).findFirst().orElse(null);
    }
}
