package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import io.muzoo.ssc.gaugeit.service.TrendService;
import io.muzoo.ssc.gaugeit.service.TrendService.Cadence;
import io.muzoo.ssc.gaugeit.service.TrendService.Status;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TrendChronologyIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotImportService importer;
    @Autowired TrendService trends;

    @Test
    void exactQuarterReadsBackInCalendarOrderWithOriginalCutoffsAndDenominators() throws Exception {
        var tenant = provision();
        byte[] q2 = PeriodChronologyIntegrationTest.q2();
        var second = importer.importSynthetic(q2, tenant, "tenant-a");
        var first = importer.importSynthetic(PatchItMetricsParserPositiveTest.fixture(), tenant, "tenant-a");

        var quarters = trends.read(tenant, 2026, Cadence.QUARTERLY);
        assertEquals(4, quarters.size());
        assertEquals(Status.OBSERVED, quarters.get(0).status());
        assertEquals(Status.OBSERVED, quarters.get(1).status());
        var q1 = quarters.get(0);
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), q1.startUtc());
        assertEquals(Instant.parse("2026-04-01T00:00:00Z"), q1.endUtc());
        assertEquals(q1.endUtc(), quarters.get(1).startUtc());
        assertEquals(first.sourceDigest(), q1.snapshot().payloadSha256());
        assertEquals(second.sourceDigest(), quarters.get(1).snapshot().payloadSha256());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), q1.snapshot().sourceCutoffUtc());
        assertEquals(Instant.parse("2026-07-02T00:00:00Z"), quarters.get(1).snapshot().sourceCutoffUtc());
        assertEquals(3, q1.snapshot().metrics().affectedAssets());
        assertEquals(10, q1.snapshot().metrics().eligibleAssets());
        assertEquals(6, quarters.get(1).snapshot().metrics().affectedAssets());
        assertEquals(20, quarters.get(1).snapshot().metrics().eligibleAssets());
        assertEquals(0, new BigDecimal("30").compareTo(q1.snapshot().metrics().affectedPercent().orElseThrow()));
        assertEquals(Status.MISSING_WINDOW, quarters.get(2).status());
        assertNull(quarters.get(2).snapshot());

        var months = trends.read(tenant, 2026, Cadence.MONTHLY);
        assertEquals(12, months.size());
        assertEquals(Status.UNALIGNED_WINDOW, months.get(0).status());
        assertNull(months.get(0).snapshot());
        assertTrue(trends.read(provision(), 2026, Cadence.QUARTERLY).stream()
            .allMatch(bucket -> bucket.status() == Status.MISSING_WINDOW && bucket.snapshot() == null));
    }

    private UUID provision() {
        UUID tenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        return tenant;
    }
}
