package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.ingest.QualityFixtureParser;
import io.muzoo.ssc.gaugeit.service.DataQualityService.Plan;
import io.muzoo.ssc.gaugeit.service.DataQualityService.Reason;
import io.muzoo.ssc.gaugeit.service.DataQualityService.Window;
import io.muzoo.ssc.gaugeit.web.QualityReview;
import io.muzoo.ssc.gaugeit.web.QualityReview.Caveat;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QualityFixtureTest {
    private static final UUID TENANT = UUID.fromString("2136d631-c40b-4a81-8c58-21c23c617f03");
    private static final Plan PLAN = new Plan("affected-assets", "patchit-fixture", "affected-assets-v1",
        "fixture-estate-v1", List.of(
            window("2026-01-01T00:00:00Z", "2026-04-01T00:00:00Z"),
            window("2026-04-01T00:00:00Z", "2026-07-01T00:00:00Z")),
        Set.of("east", "west"), Instant.parse("2026-07-05T00:00:00Z"), 172_800, 5);
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Test void serializedReviewShowsPartialCoverageAndStaleCutoff() throws IOException {
        var review = QualityFixtureParser.review(fixture(), TENANT, PLAN);
        assertFalse(review.comparisonAvailable());
        assertEquals(TENANT, review.tenantId());
        var historical = review.windows().getFirst();
        assertEquals(3L, historical.affectedAssets());
        assertEquals(10L, historical.eligibleAssets());
        assertTrue(historical.caveats().isEmpty());

        var current = review.windows().getLast();
        assertEquals("2026-04-01T00:00:00Z", current.periodStartUtc());
        assertEquals("2026-07-01T00:00:00Z", current.periodEndUtc());
        assertEquals("2026-07-01T00:00:00Z", current.sourceCutoffUtc());
        assertEquals(345_600L, current.sourceAgeSeconds());
        assertEquals(1, current.coveredPartitions());
        assertEquals(2, current.requiredPartitions());
        assertEquals(List.of(Reason.PARTIAL_COVERAGE, Reason.STALE), codes(current));
        assertNull(current.affectedAssets());
        assertNull(current.eligibleAssets());

        var json = JSON.readTree(JSON.writeValueAsBytes(review));
        var serialized = json.get("windows").get(1);
        assertTrue(serialized.get("affectedAssets").isNull());
        assertTrue(serialized.get("eligibleAssets").isNull());
        assertEquals("PARTIAL_COVERAGE", serialized.get("caveats").get(0).get("code").asString());
        assertEquals("Only part of the required source scope was covered.",
            serialized.get("caveats").get(0).get("message").asString());
        assertEquals("The latest source cutoff exceeds the permitted age.",
            serialized.get("caveats").get(1).get("message").asString());
    }

    @Test void completeCompatibleWindowsAdmitMeasuredZeroAtFreshnessBoundary() throws IOException {
        var input = input();
        var latest = latest(input);
        latest.put("sourceCutoffUtc", "2026-07-03T00:00:00Z");
        latest.putArray("coveredPartitions").add("east").add("west");
        latest.put("affectedAssets", 0);
        var result = review(input);
        assertTrue(result.comparisonAvailable());
        assertEquals(0L, result.windows().getLast().affectedAssets());
        assertEquals(172_800L, result.windows().getLast().sourceAgeSeconds());
    }

    private static List<Reason> codes(QualityReview.WindowReview point) {
        return point.caveats().stream().map(Caveat::code).toList();
    }

    private static ObjectNode input() throws IOException {
        return (ObjectNode) JSON.readTree(fixture());
    }

    private static ObjectNode latest(ObjectNode input) {
        return (ObjectNode) input.get("observations").get(1);
    }

    private static QualityReview review(ObjectNode input) {
        return QualityFixtureParser.review(JSON.writeValueAsBytes(input), TENANT, PLAN);
    }

    private static Window window(String start, String end) {
        return new Window(Instant.parse(start), Instant.parse(end));
    }

    private static byte[] fixture() throws IOException {
        try (var input = Objects.requireNonNull(QualityFixtureTest.class
                .getResourceAsStream("/fixtures/quality-fixture-v1.json"))) {
            return input.readAllBytes();
        }
    }
}
