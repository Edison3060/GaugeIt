package io.muzoo.ssc.gaugeit.ingest;

import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Group;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Snapshot;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;
import tools.jackson.databind.JsonNode;

public final class AssetRiskFixtureParser {
    private static final String VERSION = "gaugeit.asset-risk.fixture.1";
    private static final String POPULATION = "fixture-complete-distinct-assets-v1";
    private static final Set<String> FIELDS = Set.of("schemaVersion", "synthetic", "tenantId",
        "periodStartUtc", "periodEndUtc", "sourceCutoffUtc", "producerRevision",
        "populationMethod", "eligibleAssetCount", "assets");
    private static final Set<String> ASSET_FIELDS = Set.of("stableKey", "selectedAlias", "group");

    private AssetRiskFixtureParser() {}

    public static Snapshot read(byte[] fixture, UUID localTenant) {
        JsonNode input = SyntheticMetricFixture.read(fixture, VERSION, localTenant, FIELDS);
        if (!POPULATION.equals(SyntheticMetricFixture.text(input.get("populationMethod")))) {
            throw new IllegalArgumentException("INVALID_POPULATION_METHOD");
        }
        var start = SyntheticMetricFixture.utc(input.get("periodStartUtc"));
        var end = SyntheticMetricFixture.utc(input.get("periodEndUtc"));
        var cutoff = SyntheticMetricFixture.cutoff(input.get("sourceCutoffUtc"), end);
        Long population = SyntheticMetricFixture.nullableCount(input.get("eligibleAssetCount"));
        if (population == null) throw new IllegalArgumentException("INVALID_ASSET_POPULATION");
        var rows = input.get("assets");
        if (!rows.isArray()) throw new IllegalArgumentException("INVALID_ASSETS");
        var assets = new ArrayList<AssetRiskAggregate>();
        for (JsonNode row : rows) {
            SyntheticMetricFixture.requireFields(row, ASSET_FIELDS);
            assets.add(new AssetRiskAggregate(SyntheticMetricFixture.text(row.get("stableKey")),
                SyntheticMetricFixture.text(row.get("selectedAlias")), group(row.get("group"))));
        }
        return new Snapshot(localTenant, start, end, cutoff,
            SyntheticMetricFixture.id(input.get("producerRevision")), SyntheticMetricFixture.sha256(fixture),
            population, assets);
    }

    private static Group group(JsonNode node) {
        String value = SyntheticMetricFixture.text(node);
        if (value != null) {
            for (var group : Group.values()) {
                if (group.name().equals(value)) return group;
            }
        }
        throw new IllegalArgumentException("INVALID_ASSET_GROUP");
    }
}
