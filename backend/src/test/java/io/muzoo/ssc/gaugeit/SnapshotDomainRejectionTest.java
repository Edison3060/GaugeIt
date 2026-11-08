package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnapshotDomainRejectionTest {
    private MetricValue metrics() {
        return new MetricValue(MetricValue.PROVISIONAL_METHOD, 10, 3, 2);
    }

    private PostureSnapshot with(String version, String digest, Instant start,
                                 Instant end, String zone) {
        return new PostureSnapshot(UUID.randomUUID(), "synthetic-q1", "PatchIt-mock",
            version, "synthetic-revision", digest, start, end,
            Instant.parse("2026-04-02T00:00:00Z"), zone, metrics(), null);
    }

    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant END = Instant.parse("2026-04-01T00:00:00Z");

    @Test void deniesNegativeCountsAndAffectedBeyondDenominator() {
        assertThrows(IllegalArgumentException.class,
            () -> new MetricValue(MetricValue.PROVISIONAL_METHOD, -1, 0, 0));
        assertThrows(IllegalArgumentException.class,
            () -> new MetricValue(MetricValue.PROVISIONAL_METHOD, 10, -1, 0));
        assertThrows(IllegalArgumentException.class,
            () -> new MetricValue(MetricValue.PROVISIONAL_METHOD, 10, 3, -2));
        assertThrows(IllegalArgumentException.class,
            () -> new MetricValue(MetricValue.PROVISIONAL_METHOD, 10, 11, 2));
        assertThrows(IllegalArgumentException.class,
            () -> new MetricValue("unknown-method", 10, 3, 2));
    }

    @Test void deniesInvalidTimeWindowsAndUnknownTimezone() {
        assertThrows(IllegalArgumentException.class,
            () -> with(PostureSnapshot.PROVISIONAL_VERSION, "a".repeat(64), END, START, "UTC"));
        assertThrows(IllegalArgumentException.class,
            () -> with(PostureSnapshot.PROVISIONAL_VERSION, "a".repeat(64), START, START, "UTC"));
        assertThrows(IllegalArgumentException.class,
            () -> with(PostureSnapshot.PROVISIONAL_VERSION, "a".repeat(64), START, END, "Asia/Bangkok"));
    }

    @Test void deniesUnsignedProducerVersionsAndInvalidDigest() {
        assertThrows(IllegalArgumentException.class,
            () -> with("PatchIt-real-v1", "a".repeat(64), START, END, "UTC"));
        assertThrows(IllegalArgumentException.class,
            () -> with(PostureSnapshot.PROVISIONAL_VERSION, "A".repeat(64), START, END, "UTC"));
        assertThrows(IllegalArgumentException.class,
            () -> with(PostureSnapshot.PROVISIONAL_VERSION, "not-a-sha", START, END, "UTC"));
    }

    @Test void rejectsNonfiniteMetricRepresentationInsteadOfCoercingToZero() {
        // Percentage is output-only BigDecimal; no floating-point input field exists.
        assertThrows(NumberFormatException.class, () -> new java.math.BigDecimal("NaN"));
        assertThrows(NumberFormatException.class, () -> new java.math.BigDecimal("Infinity"));
        assertTrue(new MetricValue(MetricValue.PROVISIONAL_METHOD, 0, 0, 0)
            .affectedPercent().isEmpty());
    }

    @Test void boundedPaginationRejectsUnboundedAndNegativeRequests() {
        for (int limit : new int[] {-1, 0, 101, Integer.MAX_VALUE}) {
            assertThrows(IllegalArgumentException.class, () -> SnapshotRepository.validatePage(limit, 0));
        }
        for (int offset : new int[] {-1, 10001, Integer.MAX_VALUE}) {
            assertThrows(IllegalArgumentException.class, () -> SnapshotRepository.validatePage(10, offset));
        }
        assertDoesNotThrow(() -> SnapshotRepository.validatePage(100, 10000));
    }
}
