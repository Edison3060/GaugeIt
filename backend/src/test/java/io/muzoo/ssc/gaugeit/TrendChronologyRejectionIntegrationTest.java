package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService.Outcome;
import io.muzoo.ssc.gaugeit.service.TrendService;
import io.muzoo.ssc.gaugeit.service.TrendService.Cadence;
import io.muzoo.ssc.gaugeit.service.TrendService.Status;
import java.nio.charset.StandardCharsets;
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
class TrendChronologyRejectionIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotImportService importer;
    @Autowired SnapshotRepository snapshots;
    @Autowired TrendService trends;

    @Test
    void duplicateAndOverlapCannotChangeAnAcceptedBucket() throws Exception {
        UUID tenant = provision();
        byte[] first = PatchItMetricsParserPositiveTest.fixture();
        assertEquals(Outcome.IMPORTED, importer.importSynthetic(first, tenant, "tenant-a").outcome());
        assertEquals(Outcome.DUPLICATE, importer.importSynthetic(first, tenant, "tenant-a").outcome());
        byte[] overlap = new String(PeriodChronologyIntegrationTest.q2(), StandardCharsets.UTF_8)
            .replace("2026-04-01", "2026-03-31").getBytes(StandardCharsets.UTF_8);
        assertEquals("OVERLAPPING_WINDOW", assertThrows(IllegalArgumentException.class,
            () -> importer.importSynthetic(overlap, tenant, "tenant-a")).getMessage());

        var q1 = trends.read(tenant, 2026, Cadence.QUARTERLY).getFirst();
        assertEquals(Status.OBSERVED, q1.status());
        assertEquals(3, q1.snapshot().metrics().affectedAssets());
        assertEquals(1, count(tenant));
        assertEquals(2, jdbc.queryForObject(
            "SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?", Integer.class, tenant));
    }

    @Test
    void readFailsClosedOnAlreadyStoredOverlapsPartialCoverageAndRegressedCutoff() {
        UUID tenant = provision();
        store(tenant, "q1", "01-01", "04-01", "07-03");
        store(tenant, "q1-overlap", "03-01", "03-15", "03-16");
        store(tenant, "q2", "04-01", "07-01", "07-02");
        store(tenant, "q3", "07-01", "10-01", "09-30");

        var rows = trends.read(tenant, 2026, Cadence.QUARTERLY);
        assertEquals(Status.OVERLAPPING_WINDOWS, rows.get(0).status());
        assertEquals(Status.CUTOFF_REGRESSION, rows.get(1).status());
        assertEquals(Status.INCOMPLETE_CUTOFF, rows.get(2).status());
        assertTrue(rows.stream().allMatch(row -> row.snapshot() == null));
        assertEquals(4, count(tenant));
    }

    @Test
    void boundedReadSuppressesEntireSeriesWhenCandidateLimitIsExceeded() {
        UUID tenant = provision();
        for (int i = 0; i < 100; i++) store(tenant, "row-" + i, "01-01", "04-01", "04-01");

        assertTrue(trends.read(tenant, 2026, Cadence.QUARTERLY).stream()
            .allMatch(row -> row.status() == Status.CANDIDATE_LIMIT && row.snapshot() == null));
        assertEquals(100, count(tenant));
    }

    private UUID provision() {
        var id = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", id);
        return id;
    }

    private int count(UUID tenant) {
        return jdbc.queryForObject("SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?",
            Integer.class, tenant);
    }

    private void store(UUID tenant, String id, String start, String end, String cutoff) {
        snapshots.insert(new PostureSnapshot(tenant, id, "PatchIt-mock", PostureSnapshot.PROVISIONAL_VERSION,
            "synthetic", "a".repeat(64), instant(start), instant(end), instant(cutoff), "UTC",
            new MetricValue(MetricValue.PROVISIONAL_METHOD, 1, 0, 0), null));
    }

    private static Instant instant(String monthDay) {
        return Instant.parse("2026-" + monthDay + "T00:00:00Z");
    }
}
