package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Snapshot;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Group;
import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.OpenAssignments;
import io.muzoo.ssc.gaugeit.ingest.AssetRiskFixtureParser;
import io.muzoo.ssc.gaugeit.service.AssetRiskService;
import io.muzoo.ssc.gaugeit.service.AssetRiskService.CriticalityCounts;
import io.muzoo.ssc.gaugeit.service.AssetRiskService.EpssEvidence;
import io.muzoo.ssc.gaugeit.service.AssetRiskService.ExposureCounts;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class AssetRiskFixtureTest {
    private static final UUID TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final AssetRiskService service = new AssetRiskService();

    @Test
    void returnsExpectedGroupRanksAndIndependentMeasures() throws IOException {
        var q1 = service.summarize(TENANT, AssetRiskFixtureParser.read(bytes(1), TENANT));
        var q2 = service.summarize(TENANT, AssetRiskFixtureParser.read(bytes(2), TENANT));
        assertEquals("fixture-open-critical-assignment-count-v1", q1.methodId());
        assertEquals(q1.methodId(), q2.methodId());
        assertEquals("open ticket–asset assignments at source cutoff", q1.assignmentUnit());
        assertEquals("fixture-complete-distinct-assets-v1", q1.populationMethod());
        assertEquals(4, q1.eligibleAssets());
        assertEquals(4, q2.eligibleAssets());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), q1.sourceCutoffUtc());
        assertEquals(Instant.parse("2026-07-02T00:00:00Z"), q2.sourceCutoffUtc());

        var edge = q1.groups().getFirst();
        assertEquals(Group.EDGE, edge.measures().group());
        assertEquals(1, edge.criticalRank());
        assertEquals(2, edge.measures().eligibleAssets());
        assertEquals(2, edge.measures().assetsWithOpenAssignments());
        assertEquals(new OpenAssignments(6, 3, 1, 1, 0, 0, 1), edge.measures().openAssignments());
        assertEquals(new ExposureCounts(1, 0, 1), edge.measures().businessExposure());
        assertEquals(new CriticalityCounts(1, 0, 1), edge.measures().assetCriticality());
        assertEquals(new EpssEvidence(1, new BigDecimal("0.3700"), LocalDate.parse("2026-04-02")),
            edge.measures().epss());

        var internal = q1.groups().getLast();
        assertEquals(Group.INTERNAL, internal.measures().group());
        assertEquals(2, internal.criticalRank());
        assertEquals(2, internal.measures().eligibleAssets());
        assertEquals(1, internal.measures().assetsWithOpenAssignments());
        assertEquals(new OpenAssignments(3, 1, 2, 0, 0, 0, 0), internal.measures().openAssignments());
        assertEquals(new EpssEvidence(0, null, null), internal.measures().epss());

        assertEquals(List.of(Group.INTERNAL, Group.EDGE), q2.groups().stream()
            .map(group -> group.measures().group()).toList());
        assertEquals(List.of(1, 2), q2.groups().stream().map(group -> group.criticalRank()).toList());
        assertEquals(List.of(5L, 2L), q2.groups().stream()
            .map(group -> group.measures().openAssignments().critical()).toList());
        assertEquals(new EpssEvidence(2, new BigDecimal("0.4400"), LocalDate.parse("2026-07-02")),
            q2.groups().getFirst().measures().epss());
    }

    @Test
    void serializesOnlyGroupedMeasuresAndProvenance() throws IOException {
        var input = AssetRiskFixtureParser.read(bytes(1), TENANT);
        String json = mapper.writeValueAsString(service.summarize(TENANT, input));
        var output = mapper.readTree(json);
        assertEquals(input.fixtureSha256(), output.get("fixtureSha256").asString());
        assertEquals("rev-000000000001", output.get("producerRevision").asString());
        assertEquals("2026-01-01T00:00:00Z", output.get("periodStartUtc").asString());
        assertEquals("2026-04-01T00:00:00Z", output.get("periodEndUtc").asString());
        assertEquals("2026-04-02T00:00:00Z", output.get("sourceCutoffUtc").asString());
        var firstGroup = output.get("groups").get(0);
        assertEquals("EDGE", firstGroup.get("measures").get("group").asString());
        assertEquals(1, firstGroup.get("criticalRank").intValue());
        var missing = output.get("groups").get(1).get("measures").get("epss");
        assertTrue(missing.get("maxReportedProbability").isNull());
        assertTrue(missing.get("asOfDateUtc").isNull());
        assertFalse(json.contains("asset-000"));
        assertFalse(json.contains("alias-000"));
        assertNull(output.get("tenantId"));
    }

    @Test
    void missingClassificationAndEpssNeverFabricateScoresOrChangeRanks() throws IOException {
        var fixture = (ObjectNode) mapper.readTree(bytes(2));
        for (var asset : fixture.get("assets")) {
            ((ObjectNode) asset).putNull("assetCriticality").putNull("maxOpenFindingEpss").putNull("businessExposure");
        }
        fixture.putNull("epssAsOfDateUtc");
        var snapshot = read(fixture);
        var report = service.summarize(TENANT, snapshot);

        assertEquals(List.of(1, 2), report.groups().stream().map(group -> group.criticalRank()).toList());
        for (var group : report.groups()) {
            assertEquals(new ExposureCounts(0, 0, 2), group.measures().businessExposure());
            assertEquals(new CriticalityCounts(0, 0, 2), group.measures().assetCriticality());
            assertEquals(new EpssEvidence(0, null, null), group.measures().epss());
        }
        String json = mapper.writeValueAsString(report);
        assertFalse(json.contains("riskScore"));
        assertFalse(json.contains("certified"));
        assertEquals(4, snapshot.assets().size());
        assertEquals("TENANT_MISMATCH", assertThrows(IllegalArgumentException.class,
            () -> service.summarize(UUID.randomUUID(), snapshot)).getMessage());
    }

    @Test
    void tiesHaveEqualRanksAndZeroCriticalCountsRemainUnranked() throws IOException {
        var fixture = (ObjectNode) mapper.readTree(bytes(1));
        counts(fixture, 2).put("critical", 3).put("high", 0);
        var tied = service.summarize(TENANT, read(fixture));
        assertEquals(List.of(Group.EDGE, Group.INTERNAL), tied.groups().stream()
            .map(group -> group.measures().group()).toList());
        assertEquals(List.of(1, 1), tied.groups().stream().map(group -> group.criticalRank()).toList());

        for (int i = 0; i < fixture.get("assets").size(); i++) {
            var counts = counts(fixture, i);
            counts.put("unknown", counts.get("unknown").longValue() + counts.get("critical").longValue());
            counts.put("critical", 0);
        }
        var zero = service.summarize(TENANT, read(fixture));
        assertEquals(2, zero.groups().size());
        assertTrue(zero.groups().stream().allMatch(group -> group.criticalRank() == null));
        fixture.put("eligibleAssetCount", 0).putNull("epssAsOfDateUtc").putArray("assets");
        var empty = service.summarize(TENANT, read(fixture));
        assertEquals(0, empty.eligibleAssets());
        assertTrue(empty.groups().isEmpty());
    }

    @Test
    void rejectsUnsupportedScoringAndInconsistentSourceEvidence() throws IOException {
        reject("INVALID_SEVERITY_PARTITION", root -> counts(root, 0).put("critical", 4));
        reject("INVALID_COUNT", root -> counts(root, 0).put("critical", -1));
        reject("INVALID_ASSIGNMENT_COUNT", root -> counts(root, 0).put("total", 2_147_483_648L));
        reject("INVALID_BUSINESS_EXPOSURE", root -> asset(root, 0).put("businessExposure", "LOW"));
        reject("INVALID_ASSET_CRITICALITY", root -> asset(root, 0).put("assetCriticality", "UNVERIFIED"));
        reject("INVALID_EPSS_EVIDENCE", root -> asset(root, 0).put("maxOpenFindingEpss", "1.000001"));
        reject("INVALID_EPSS_EVIDENCE", root -> asset(root, 3).put("maxOpenFindingEpss", "0.1"));
        reject("INVALID_EPSS_DATE", root -> root.put("epssAsOfDateUtc", "2026-04-03"));
        reject("INVALID_EPSS_DATE", root -> root.put("epssAsOfDateUtc", "2026-02-30"));
        reject("INVALID_EPSS_DATE", root -> root.putNull("epssAsOfDateUtc"));
        reject("INVALID_FIELDS", root -> asset(root, 0).put("riskScore", 95));
        reject("INVALID_UTC", root -> root.put("periodEndUtc", "+12026-04-01T00:00:00Z"));
    }

    private void reject(String expected, Consumer<ObjectNode> change) throws IOException {
        var root = (ObjectNode) mapper.readTree(bytes(1));
        change.accept(root);
        assertEquals(expected, assertThrows(IllegalArgumentException.class, () -> read(root)).getMessage());
    }

    private Snapshot read(ObjectNode input) {
        return AssetRiskFixtureParser.read(mapper.writeValueAsBytes(input), TENANT);
    }

    private ObjectNode asset(ObjectNode root, int index) {
        return (ObjectNode) root.get("assets").get(index);
    }

    private ObjectNode counts(ObjectNode root, int index) {
        return (ObjectNode) asset(root, index).get("openAssignments");
    }

    private byte[] bytes(int quarter) throws IOException {
        try (var stream = getClass().getResourceAsStream("/fixtures/asset-risk-q" + quarter + ".json")) {
            assertNotNull(stream);
            return stream.readAllBytes();
        }
    }
}
