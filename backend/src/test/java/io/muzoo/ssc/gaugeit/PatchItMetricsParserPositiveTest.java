package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.ingest.PatchItMetricsParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PatchItMetricsParserPositiveTest {
    static byte[] fixture() throws IOException {
        try (var stream = PatchItMetricsParserPositiveTest.class.getResourceAsStream(
                "/fixtures/patchit-provisional-valid.json")) {
            assertNotNull(stream, "synthetic test fixture must be on classpath");
            return stream.readAllBytes();
        }
    }

    @Test
    void exactSyntheticQ1FieldsOriginalBytesAndThirtyPercent() throws Exception {
        byte[] bytes = fixture();
        UUID localTenant = UUID.randomUUID();
        var parsed = new PatchItMetricsParser().parse(bytes, localTenant, "tenant-a");
        var row = parsed.snapshot();
        assertEquals(localTenant, row.tenantId());
        assertEquals("tenant-a", parsed.sourceTenantId());
        assertEquals(bytes.length, parsed.sourceBytes());
        assertEquals("synthetic-q1", row.snapshotId());
        assertEquals("PatchIt-mock", row.sourceNamespace());
        assertEquals("synthetic-fixture-1", row.producerRevision());
        assertEquals("gaugeit.patchit.provisional.0", row.sourceSchemaVersion());
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), row.reportingStartUtc());
        assertEquals(Instant.parse("2026-04-01T00:00:00Z"), row.reportingEndUtc());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), row.sourceCutoffUtc());
        assertEquals("UTC", row.reportingTimezone());
        assertEquals(10, row.metrics().eligibleAssets());
        assertEquals(3, row.metrics().affectedAssets());
        assertEquals(2, row.metrics().excludedAssets());
        assertEquals(0, row.metrics().affectedPercent().orElseThrow()
            .compareTo(new java.math.BigDecimal("30")));
        assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)),
            row.payloadSha256());
        assertNull(row.ingestedAt());
    }

    @Test
    void zeroDenominatorIsAbsentNotFalseZeroRisk() throws Exception {
        String value = new String(fixture(), StandardCharsets.UTF_8)
            .replace("\\\"eligibleAssets\\\": 10", "\\\"eligibleAssets\\\": 0")
            .replace("\\\"affectedAssets\\\": 3", "\\\"affectedAssets\\\": 0");
        var parsed = new PatchItMetricsParser().parse(value.getBytes(StandardCharsets.UTF_8),
            UUID.randomUUID(), "tenant-a");
        assertEquals(0, parsed.snapshot().metrics().eligibleAssets());
        assertTrue(parsed.snapshot().metrics().affectedPercent().isEmpty());
    }
}
