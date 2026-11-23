package io.muzoo.ssc.gaugeit.ingest;

import io.muzoo.ssc.gaugeit.service.DataQualityService;
import io.muzoo.ssc.gaugeit.service.DataQualityService.Observation;
import io.muzoo.ssc.gaugeit.service.DataQualityService.Plan;
import io.muzoo.ssc.gaugeit.service.DataQualityService.Window;
import io.muzoo.ssc.gaugeit.web.QualityReview;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import tools.jackson.databind.JsonNode;

public final class QualityFixtureParser {
    private static final String VERSION = "gaugeit.quality.fixture.1";
    private static final Set<String> FIELDS = Set.of("schemaVersion", "synthetic", "tenantId", "seriesId", "observations");
    private static final Set<String> OBSERVATION_FIELDS = Set.of("periodStartUtc", "periodEndUtc", "sourceCutoffUtc",
        "sourceId", "methodId", "populationId", "coveredPartitions", "eligibleAssets", "affectedAssets");

    private QualityFixtureParser() {}

    public static QualityReview review(byte[] fixture, UUID tenant, Plan plan) {
        var input = SyntheticMetricFixture.read(fixture, VERSION, tenant, FIELDS);
        if (!plan.seriesId().equals(SyntheticMetricFixture.id(input.get("seriesId")))) {
            throw new IllegalArgumentException("SERIES_MISMATCH");
        }
        var rows = input.get("observations");
        if (!rows.isArray()) throw new IllegalArgumentException("INVALID_OBSERVATIONS");
        var observations = new ArrayList<Observation>();
        for (JsonNode row : rows) observations.add(observation(row));
        return QualityReview.from(tenant, plan.seriesId(), SyntheticMetricFixture.sha256(fixture),
            DataQualityService.assess(plan, observations));
    }

    private static Observation observation(JsonNode row) {
        SyntheticMetricFixture.requireFields(row, OBSERVATION_FIELDS);
        var window = new Window(SyntheticMetricFixture.utc(row.get("periodStartUtc")),
            SyntheticMetricFixture.utc(row.get("periodEndUtc")));
        return new Observation(window, SyntheticMetricFixture.utc(row.get("sourceCutoffUtc")),
            SyntheticMetricFixture.id(row.get("sourceId")), nullableId(row.get("methodId")),
            nullableId(row.get("populationId")), partitions(row.get("coveredPartitions")),
            SyntheticMetricFixture.nullableCount(row.get("eligibleAssets")),
            SyntheticMetricFixture.nullableCount(row.get("affectedAssets")));
    }

    private static String nullableId(JsonNode node) {
        return node.isNull() ? null : SyntheticMetricFixture.id(node);
    }

    private static Set<String> partitions(JsonNode node) {
        if (node.isNull()) return null;
        if (!node.isArray()) throw new IllegalArgumentException("INVALID_COVERAGE");
        var partitions = new HashSet<String>();
        for (JsonNode item : node) {
            if (!partitions.add(SyntheticMetricFixture.id(item))) {
                throw new IllegalArgumentException("DUPLICATE_COVERAGE_PARTITION");
            }
        }
        return partitions;
    }
}
