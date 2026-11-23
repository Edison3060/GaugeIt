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
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
        var input = freshInput();
        latest(input).put("affectedAssets", 0);
        var result = review(input);
        assertTrue(result.comparisonAvailable());
        assertEquals(0L, result.windows().getLast().affectedAssets());
        assertEquals(172_800L, result.windows().getLast().sourceAgeSeconds());
    }

    @Test void noSourceCoverageNeverReturnsTheAssertedZero() throws IOException {
        var input = freshInput();
        var latest = latest(input);
        latest.put("affectedAssets", 0);
        latest.putArray("coveredPartitions");
        var unavailable = review(input);
        var point = unavailable.windows().getLast();
        assertEquals(0, point.coveredPartitions());
        assertEquals(List.of(Reason.MISSING_COVERAGE), codes(point));
        assertNull(point.affectedAssets());
        assertNull(point.eligibleAssets());
        assertFalse(unavailable.comparisonAvailable());

        latest.putNull("coveredPartitions");
        var unknown = review(input).windows().getLast();
        assertNull(unknown.coveredPartitions());
        assertNull(unknown.affectedAssets());
        assertEquals(List.of(Reason.MISSING_COVERAGE), codes(unknown));
    }

    @Test void missingExpectedWindowIsExplicitAndBlocksComparison() throws IOException {
        var input = freshInput();
        observations(input).remove(1);
        var result = review(input);
        assertEquals(2, result.windows().size());
        var missing = result.windows().getLast();
        assertEquals(List.of(Reason.MISSING_WINDOW), codes(missing));
        assertNull(missing.sourceCutoffUtc());
        assertNull(missing.affectedAssets());
        assertFalse(result.comparisonAvailable());
    }

    @Test void suppressesInsufficientUnknownAndIncompatibleEvidenceSeparately() throws IOException {
        var input = freshInput();
        var latest = latest(input);
        latest.put("eligibleAssets", 3);
        latest.put("methodId", "future-revision");
        assertEquals(List.of(Reason.INSUFFICIENT_DENOMINATOR, Reason.INCOMPATIBLE_METHODOLOGY),
            codes(review(input).windows().getLast()));
        assertNull(review(input).windows().getLast().affectedAssets());

        latest.putNull("eligibleAssets");
        latest.putNull("affectedAssets");
        latest.put("methodId", "affected-assets-v1");
        latest.put("sourceId", "other-source");
        assertEquals(List.of(Reason.MISSING_DENOMINATOR, Reason.MISSING_MEASURE, Reason.INCOMPATIBLE_SOURCE),
            codes(review(input).windows().getLast()));
        assertNull(review(input).windows().getLast().affectedAssets());
    }

    @Test void flagsInvertedAndFutureCutoffsInAnyInputOrder() throws IOException {
        var input = freshInput();
        ((ObjectNode) observations(input).get(0)).put("sourceCutoffUtc", "2026-07-04T00:00:00Z");
        var ordered = review(input).windows();
        assertEquals(List.of(Reason.CUTOFF_ORDER), codes(ordered.getFirst()));
        assertEquals(List.of(Reason.CUTOFF_ORDER), codes(ordered.getLast()));
        assertNull(ordered.getFirst().affectedAssets());

        latest(input).put("sourceCutoffUtc", "2026-07-06T00:00:00Z");
        var observations = observations(input);
        var prior = observations.remove(0);
        observations.add(prior);
        var result = review(input);
        assertEquals("2026-01-01T00:00:00Z", result.windows().getFirst().periodStartUtc());
        assertEquals(List.of(Reason.FUTURE_CUTOFF), codes(result.windows().getLast()));
        assertNull(result.windows().getLast().sourceAgeSeconds());
        assertNull(result.windows().getLast().affectedAssets());
        assertFalse(result.comparisonAvailable());
    }

    @Test void rejectsInvalidObservationInputsWithoutAlteringThePlan() throws IOException {
        var input = freshInput();
        latest(input).putArray("coveredPartitions").add("east").add("east");
        rejects("DUPLICATE_COVERAGE_PARTITION", input);
        latest(input).putArray("coveredPartitions").add("unknown");
        rejects("UNKNOWN_COVERAGE_PARTITION", input);
        latest(input).putArray("coveredPartitions").add("east").add("west");
        latest(input).put("affectedAssets", 9);
        rejects("INVALID_COUNTS", input);
        latest(input).put("affectedAssets", 2);
        latest(input).put("eligibleAssets", 9_007_199_254_740_992L);
        rejects("INVALID_COUNT", input);
        latest(input).put("eligibleAssets", 8);
        latest(input).put("periodStartUtc", "2026-04-02T00:00:00Z");
        rejects("UNEXPECTED_WINDOW", input);
        latest(input).put("periodStartUtc", "2026-04-01T00:00:00Z");
        observations(input).add(latest(input).deepCopy());
        rejects("DUPLICATE_WINDOW", input);
        var valid = review(freshInput());
        assertTrue(valid.comparisonAvailable());
        assertEquals(2L, valid.windows().getLast().affectedAssets());
    }

    private static void rejects(String code, ObjectNode input) {
        assertEquals(code, assertThrows(IllegalArgumentException.class, () -> review(input)).getMessage());
    }

    private static ObjectNode freshInput() throws IOException {
        var input = input();
        var latest = latest(input);
        latest.put("sourceCutoffUtc", "2026-07-03T00:00:00Z");
        latest.putArray("coveredPartitions").add("east").add("west");
        return input;
    }

    private static ArrayNode observations(ObjectNode input) {
        return (ArrayNode) input.get("observations");
    }

    private static List<Reason> codes(QualityReview.WindowReview point) {
        return point.caveats().stream().map(Caveat::code).toList();
    }

    private static ObjectNode input() throws IOException {
        return (ObjectNode) JSON.readTree(fixture());
    }

    private static ObjectNode latest(ObjectNode input) {
        return (ObjectNode) observations(input).get(1);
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
