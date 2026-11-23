package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.MetricDefinition;
import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.service.DenominatorService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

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
}
