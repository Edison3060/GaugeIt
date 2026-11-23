package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.ingest.RemediationFixtureParser;
import io.muzoo.ssc.gaugeit.service.MetricCalculationService.Status;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RemediationFixtureTest {
    private static final UUID TENANT = UUID.fromString("2136d631-c40b-4a81-8c58-21c23c617f03");
    private static final String METHOD = "fixture-remediation-v1";

    @Test void knownDurationsAndSlaCountsUseSeparatePopulations() throws IOException {
        var review = RemediationFixtureParser.review(fixture(), TENANT);
        assertEquals(TENANT, review.tenantId());
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), review.periodStartUtc());
        assertEquals(Instant.parse("2026-04-01T00:00:00Z"), review.periodEndUtc());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), review.sourceCutoffUtc());
        var mean = review.metrics().meanResolutionSeconds();
        assertEquals(METHOD, mean.methodId());
        assertEquals(Status.AVAILABLE, mean.status());
        assertEquals(new BigDecimal("14400"), mean.value().orElseThrow());
        var sla = review.metrics().slaBreachPercent();
        assertEquals(METHOD, sla.methodId());
        assertEquals(Status.AVAILABLE, sla.status());
        assertEquals(new BigDecimal("25"), sla.value().orElseThrow());
    }

    private static byte[] fixture() throws IOException {
        try (var input = Objects.requireNonNull(RemediationFixtureTest.class
                .getResourceAsStream("/fixtures/remediation-fixture-v1.json"))) {
            return input.readAllBytes();
        }
    }
}
