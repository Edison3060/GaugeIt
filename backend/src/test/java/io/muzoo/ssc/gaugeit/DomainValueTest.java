package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DomainValueTest {
    private static PostureSnapshot snapshot(MetricValue metrics) {
        return new PostureSnapshot(UUID.randomUUID(), "synthetic-q1", "PatchIt-mock",
            PostureSnapshot.PROVISIONAL_VERSION, "synthetic-revision", "a".repeat(64),
            Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-04-01T00:00:00Z"),
            Instant.parse("2026-04-02T00:00:00Z"), "UTC", metrics, null);
    }

    @Test void referenceCountsAndSourceCutoffAreExact() {
        var item = snapshot(new MetricValue(MetricValue.PROVISIONAL_METHOD, 10, 3, 2));
        assertEquals(0, item.metrics().affectedPercent().orElseThrow()
            .compareTo(new java.math.BigDecimal("30")));
        assertEquals(2, item.metrics().excludedAssets());
        assertEquals("2026-04-02T00:00:00Z", item.sourceCutoffUtc().toString());
        assertEquals("UTC", item.reportingTimezone());
    }

    @Test void zeroDenominatorIsNotReportedAsZeroRisk() {
        assertTrue(new MetricValue(MetricValue.PROVISIONAL_METHOD, 0, 0, 0)
            .affectedPercent().isEmpty());
    }
}
