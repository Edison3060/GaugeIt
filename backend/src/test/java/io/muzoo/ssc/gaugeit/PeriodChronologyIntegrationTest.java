package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PeriodChronologyIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotImportService service;
    @Autowired SnapshotRepository snapshots;

    static byte[] q2() throws IOException {
        try (InputStream stream = PeriodChronologyIntegrationTest.class
                .getResourceAsStream("/fixtures/patchit-provisional-q2.json")) {
            return stream.readAllBytes();
        }
    }

    @Test @Transactional
    void adjacentWindowsAreOrderedByReportingPeriodEvenWhenQ2ArrivesFirst() throws Exception {
        UUID tenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        service.importSynthetic(q2(), tenant, "tenant-a");
        service.importSynthetic(PatchItMetricsParserPositiveTest.fixture(), tenant, "tenant-a");

        var periods = snapshots.findCompletePeriods(tenant, "PatchIt-mock", 10, 0);
        assertEquals(List.of("synthetic-q1", "synthetic-q2"),
            periods.stream().map(PostureSnapshot::snapshotId).toList());
        var q1 = periods.get(0);
        var q2 = periods.get(1);
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), q1.reportingStartUtc());
        assertEquals(Instant.parse("2026-04-01T00:00:00Z"), q1.reportingEndUtc());
        assertEquals(q1.reportingEndUtc(), q2.reportingStartUtc());
        assertEquals(Instant.parse("2026-07-01T00:00:00Z"), q2.reportingEndUtc());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), q1.sourceCutoffUtc());
        assertEquals(Instant.parse("2026-07-02T00:00:00Z"), q2.sourceCutoffUtc());
        assertEquals(List.of(3L, 6L), periods.stream().map(s -> s.metrics().affectedAssets()).toList());
        assertEquals(List.of(10L, 20L), periods.stream().map(s -> s.metrics().eligibleAssets()).toList());
        assertEquals(List.of(2L, 4L), periods.stream().map(s -> s.metrics().excludedAssets()).toList());
        assertTrue(periods.stream().allMatch(s -> s.ingestedAt() != null
            && s.metrics().affectedPercent().orElseThrow().compareTo(new BigDecimal("30")) == 0));
        assertEquals(List.of(q2), snapshots.findCompletePeriods(tenant, "PatchIt-mock", 1, 1));
        assertTrue(snapshots.findCompletePeriods(tenant, "other-source", 10, 0).isEmpty());
        assertTrue(snapshots.findCompletePeriods(UUID.randomUUID(), "PatchIt-mock", 10, 0).isEmpty());
    }
}
