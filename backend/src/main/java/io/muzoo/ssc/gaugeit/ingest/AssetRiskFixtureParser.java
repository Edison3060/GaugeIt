package io.muzoo.ssc.gaugeit.ingest;

import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.AssetCriticality;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.BusinessExposure;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Group;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.OpenAssignments;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Snapshot;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;

public final class AssetRiskFixtureParser {
    private static final String VERSION = "gaugeit.asset-risk.fixture.1";
    private static final Set<String> FIELDS = Set.of("schemaVersion", "synthetic", "tenantId",
        "periodStartUtc", "periodEndUtc", "sourceCutoffUtc", "producerRevision",
        "populationMethod", "eligibleAssetCount", "epssAsOfDateUtc", "assets");
    private static final Set<String> ASSET_FIELDS = Set.of("stableKey", "selectedAlias", "group",
        "openAssignments", "businessExposure", "assetCriticality", "maxOpenFindingEpss");
    private static final Set<String> COUNT_FIELDS = Set.of("total", "critical", "high", "medium", "low",
        "info", "unknown");
    private static final Pattern PROBABILITY = Pattern.compile("0(?:\\.[0-9]{1,6})?|1(?:\\.0{1,6})?");
    private static final Pattern DATE = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");

    private AssetRiskFixtureParser() {}

    public static Snapshot read(byte[] fixture, UUID localTenant) {
        JsonNode input = SyntheticMetricFixture.read(fixture, VERSION, localTenant, FIELDS);
        if (!AssetRiskAggregate.POPULATION_METHOD.equals(SyntheticMetricFixture.text(input.get("populationMethod")))) {
            throw new IllegalArgumentException("INVALID_POPULATION_METHOD");
        }
        var start = utc(input.get("periodStartUtc"));
        var end = utc(input.get("periodEndUtc"));
        var cutoff = utc(input.get("sourceCutoffUtc"));
        if (cutoff.isBefore(end)) throw new IllegalArgumentException("INVALID_CUTOFF");
        Long population = SyntheticMetricFixture.nullableCount(input.get("eligibleAssetCount"));
        if (population == null) throw new IllegalArgumentException("INVALID_ASSET_POPULATION");
        var rows = input.get("assets");
        if (!rows.isArray()) throw new IllegalArgumentException("INVALID_ASSETS");
        var assets = new ArrayList<AssetRiskAggregate>();
        for (JsonNode row : rows) assets.add(asset(row));
        return new Snapshot(localTenant, start, end, cutoff,
            SyntheticMetricFixture.id(input.get("producerRevision")), SyntheticMetricFixture.sha256(fixture),
            population, date(input.get("epssAsOfDateUtc")), assets);
    }

    private static AssetRiskAggregate asset(JsonNode row) {
        SyntheticMetricFixture.requireFields(row, ASSET_FIELDS);
        var counts = row.get("openAssignments");
        SyntheticMetricFixture.requireFields(counts, COUNT_FIELDS);
        return new AssetRiskAggregate(SyntheticMetricFixture.text(row.get("stableKey")),
            SyntheticMetricFixture.text(row.get("selectedAlias")),
            enumValue(Group.class, row.get("group"), "INVALID_ASSET_GROUP"),
            new OpenAssignments(count(counts, "total"), count(counts, "critical"), count(counts, "high"),
                count(counts, "medium"), count(counts, "low"), count(counts, "info"), count(counts, "unknown")),
            nullableEnum(BusinessExposure.class, row.get("businessExposure"), "INVALID_BUSINESS_EXPOSURE"),
            nullableEnum(AssetCriticality.class, row.get("assetCriticality"), "INVALID_ASSET_CRITICALITY"),
            probability(row.get("maxOpenFindingEpss")));
    }

    private static long count(JsonNode counts, String name) {
        Long value = SyntheticMetricFixture.nullableCount(counts.get(name));
        if (value == null || value > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("INVALID_ASSIGNMENT_COUNT");
        }
        return value;
    }

    private static <T extends Enum<T>> T nullableEnum(Class<T> type, JsonNode node, String error) {
        return node.isNull() ? null : enumValue(type, node, error);
    }

    private static <T extends Enum<T>> T enumValue(Class<T> type, JsonNode node, String error) {
        String value = SyntheticMetricFixture.text(node);
        for (T option : type.getEnumConstants()) {
            if (option.name().equals(value)) return option;
        }
        throw new IllegalArgumentException(error);
    }

    private static BigDecimal probability(JsonNode node) {
        if (node.isNull()) return null;
        String value = SyntheticMetricFixture.text(node);
        if (value == null || !PROBABILITY.matcher(value).matches()) {
            throw new IllegalArgumentException("INVALID_EPSS_EVIDENCE");
        }
        return new BigDecimal(value);
    }

    private static Instant utc(JsonNode node) {
        String value = SyntheticMetricFixture.text(node);
        if (value == null || value.length() != 20 || value.startsWith("0000")) {
            throw new IllegalArgumentException("INVALID_UTC");
        }
        return SyntheticMetricFixture.utc(node);
    }

    private static LocalDate date(JsonNode node) {
        if (node.isNull()) return null;
        String value = SyntheticMetricFixture.text(node);
        if (value != null && DATE.matcher(value).matches()) {
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException ignored) {
                throw new IllegalArgumentException("INVALID_EPSS_DATE");
            }
        }
        throw new IllegalArgumentException("INVALID_EPSS_DATE");
    }
}
