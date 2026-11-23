package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.MetricDefinition;
import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.service.DenominatorService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DenominatorServiceTest {
    @Test void coveredFixtureSubtractsExclusionsOnce() {
        var result = DenominatorService.fromCoveredFixture("synthetic-q1-scan", 10L, 2, 2);
        assertEquals("fixture-covered-assets-v1", result.definition().id());
        assertEquals("synthetic-q1-scan", result.coverageScopeId());
        assertEquals(8L, result.denominatorAssets());
        assertEquals(new BigDecimal("25"), result.affectedPercent().orElseThrow());
        assertEquals(DenominatorService.Status.AVAILABLE, result.status());
    }

    @Test void legacyImportRetainsNetDenominatorAndUnknownScope() {
        var original = new MetricValue(MetricValue.PROVISIONAL_METHOD, 10, 3, 2);
        var result = DenominatorService.fromImported(original);
        assertEquals(MetricDefinition.NET_ELIGIBLE_V0, result.definition());
        assertNull(result.coverageScopeId());
        assertEquals(10L, result.denominatorAssets());
        assertEquals(new BigDecimal("30"), result.affectedPercent().orElseThrow());
        assertEquals(2, original.excludedAssets());
    }

    @Test void explicitZeroAndMissingDenominatorsHaveDistinctUnavailableStatuses() {
        var zero = DenominatorService.fromCoveredFixture("full-exclusion", 10L, 10, 0);
        assertEquals(0L, zero.denominatorAssets());
        assertTrue(zero.affectedPercent().isEmpty());
        assertEquals(DenominatorService.Status.ZERO_DENOMINATOR, zero.status());

        var missing = DenominatorService.fromCoveredFixture("partial", null, 2, 0);
        assertNull(missing.denominatorAssets());
        assertTrue(missing.affectedPercent().isEmpty());
        assertEquals(DenominatorService.Status.MISSING_DENOMINATOR, missing.status());

        var observedZero = DenominatorService.fromCoveredFixture("covered", 10L, 2, 0);
        assertEquals(BigDecimal.ZERO, observedZero.affectedPercent().orElseThrow());
    }

    @Test void rejectsInconsistentCountsAndUnlabeledScope() {
        assertThrows(IllegalArgumentException.class,
            () -> DenominatorService.fromCoveredFixture("covered", 1L, 2, 0));
        assertThrows(IllegalArgumentException.class,
            () -> DenominatorService.fromCoveredFixture("covered", 10L, 2, 9));
        assertThrows(IllegalArgumentException.class,
            () -> DenominatorService.fromCoveredFixture("covered", null, -1, 0));
        assertThrows(IllegalArgumentException.class,
            () -> DenominatorService.fromCoveredFixture("covered", 10L, 0, -1));
        assertThrows(IllegalArgumentException.class,
            () -> DenominatorService.fromCoveredFixture(null, 10L, 0, 0));
    }
}
