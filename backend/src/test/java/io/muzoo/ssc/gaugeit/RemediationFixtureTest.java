package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.ingest.RemediationFixtureParser;
import io.muzoo.ssc.gaugeit.service.MetricCalculationService.Result;
import io.muzoo.ssc.gaugeit.service.MetricCalculationService.Status;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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


    @Test void zeroResolvedDoesNotSuppressAnIndependentSlaRate() throws IOException {
        String original = new String(fixture(), StandardCharsets.UTF_8);
        var result = review(original.replace("43200", "0").replace("\"resolvedTickets\": 3",
            "\"resolvedTickets\": 0"));
        assertEquals(Status.NO_RESOLVED_TICKETS, result.meanResolutionSeconds().status());
        assertTrue(result.meanResolutionSeconds().value().isEmpty());
        assertEquals(new BigDecimal("25"), result.slaBreachPercent().value().orElseThrow());
    }

    @Test void rejectsPoolingAndDoesNotFallbackToUnknownMethods() throws IOException {
        String original = new String(fixture(), StandardCharsets.UTF_8);
        var mixed = review(original.replaceFirst(METHOD, "other-revision"));
        assertEquals(Status.MIXED_METHODS, mixed.meanResolutionSeconds().status());
        assertEquals(Status.MIXED_METHODS, mixed.slaBreachPercent().status());
        assertTrue(mixed.meanResolutionSeconds().value().isEmpty());
        assertTrue(mixed.slaBreachPercent().value().isEmpty());
        assertNull(mixed.meanResolutionSeconds().methodId());

        var unknown = review(original.replace(METHOD, "other-revision"));
        assertEquals(Status.UNKNOWN_METHOD, unknown.meanResolutionSeconds().status());
        assertEquals(Status.UNKNOWN_METHOD, unknown.slaBreachPercent().status());
        assertTrue(unknown.meanResolutionSeconds().value().isEmpty());
        assertTrue(unknown.slaBreachPercent().value().isEmpty());
    }

    @Test void missingMeasuresAndEmptySlaCohortRemainUnavailable() throws IOException {
        String original = new String(fixture(), StandardCharsets.UTF_8);
        var missing = review(original.replace("\"resolvedTickets\": 3", "\"resolvedTickets\": null")
            .replace("\"breaches\": 1", "\"breaches\": 0")
            .replace("\"assessedTickets\": 4", "\"assessedTickets\": 0"));
        assertEquals(Status.MISSING_MEASURE, missing.meanResolutionSeconds().status());
        assertEquals(Status.NO_SLA_ASSESSED_TICKETS, missing.slaBreachPercent().status());
        assertTrue(missing.meanResolutionSeconds().value().isEmpty());
        assertTrue(missing.slaBreachPercent().value().isEmpty());

        var absentMethod = review(original.replaceFirst("\"" + METHOD + "\"", "null"));
        assertEquals(Status.MISSING_METHOD, absentMethod.meanResolutionSeconds().status());
        assertEquals(Status.AVAILABLE, absentMethod.slaBreachPercent().status());
    }

    @Test void validatesBoundaryBeforeReturningValues() throws IOException {
        String original = new String(fixture(), StandardCharsets.UTF_8);
        rejects("INVALID_JSON", original + "{}");
        rejects("INVALID_JSON", original.replace("\"synthetic\": true", "\"synthetic\": true, \"synthetic\": true"));
        rejects("UNSUPPORTED_FIXTURE", original.replace("\"synthetic\": true", "\"synthetic\": false"));
        rejects("TENANT_MISMATCH", original.replace(TENANT.toString(),
            "00000000-0000-4000-8000-000000000002"));
        rejects("INVALID_UTC", original.replace("2026-04-02T00:00:00Z", "2026-04-02T00:00:00+00:00"));
        rejects("INVALID_REPORTING_WINDOW", original.replace("2026-04-02", "2026-03-30"));
        rejects("INVALID_REMEDIATION_COUNTS", original.replace("\"resolvedTickets\": 3", "\"resolvedTickets\": 0"));
        rejects("INVALID_REMEDIATION_COUNTS", original.replace("\"breaches\": 1", "\"breaches\": 5"));
        rejects("INVALID_REMEDIATION_COUNTS", original.replace("43200", "43200.0"));
        rejects("INVALID_REMEDIATION_COUNTS", original.replace("43200", "9007199254740992"));
        rejects("INVALID_SIZE", " ".repeat(8193));
        assertEquals(Status.AVAILABLE, review(original).meanResolutionSeconds().status());
    }

    private static void rejects(String reason, String candidate) {
        var exception = assertThrows(IllegalArgumentException.class, () -> review(candidate));
        assertEquals(reason, exception.getMessage());
    }

    private static Result review(String candidate) {
        return RemediationFixtureParser.review(candidate.getBytes(StandardCharsets.UTF_8), TENANT).metrics();
    }

    private static byte[] fixture() throws IOException {
        try (var input = Objects.requireNonNull(RemediationFixtureTest.class
                .getResourceAsStream("/fixtures/remediation-fixture-v1.json"))) {
            return input.readAllBytes();
        }
    }
}
