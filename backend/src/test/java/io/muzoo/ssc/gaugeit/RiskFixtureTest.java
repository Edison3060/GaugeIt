package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.SeveritySummary.Label;
import io.muzoo.ssc.gaugeit.ingest.RiskFixtureParser;
import io.muzoo.ssc.gaugeit.service.PostureMetricsService.Counts;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskFixtureTest {
    private static final UUID TENANT = UUID.fromString("2136d631-c40b-4a81-8c58-21c23c617f03");

    @Test void multipleFindingsDoNotChangeTicketCardinality() throws IOException {
        var review = RiskFixtureParser.review(fixture(), TENANT);
        assertEquals(TENANT, review.tenantId());
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), review.periodStartUtc());
        assertEquals(Instant.parse("2026-04-01T00:00:00Z"), review.periodEndUtc());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), review.sourceCutoffUtc());
        assertEquals("CVSS:4.0/CVSS-B", review.severityMethod());
        assertEquals("2774ac1c67b59c9cf3f61f842f019c2de55af37e618dba5977371c35aa25f276", review.fixtureSha256());
        assertEquals(new Counts(3, 2, 1, 1, 1, 1), review.metrics().tickets());
        var severity = review.metrics().findings();
        assertEquals(4, severity.totalFindings());
        assertEquals(3, severity.scoredFindings());
        assertEquals(1, severity.excludedUnscoredFindings());
        assertEquals(Map.of(Label.NONE, 0L, Label.LOW, 0L, Label.MEDIUM, 1L, Label.HIGH, 1L,
            Label.CRITICAL, 1L), severity.byCvssBaseSeverity());
    }

    private static byte[] fixture() throws IOException {
        try (var input = Objects.requireNonNull(RiskFixtureTest.class.getResourceAsStream("/fixtures/risk-fixture-v1.json"))) {
            return input.readAllBytes();
        }
    }
}
