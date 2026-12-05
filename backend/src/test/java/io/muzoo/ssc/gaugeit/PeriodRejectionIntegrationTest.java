package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PeriodRejectionIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotImportService importer;
    @Autowired SnapshotRepository snapshots;

    @Test @Transactional
    void partialCoverageAndOverlappingWindowsLeaveAcceptedPeriodUnchanged() throws Exception {
        UUID tenant = provision();
        byte[] first = PatchItMetricsParserPositiveTest.fixture();
        byte[] second = PeriodChronologyIntegrationTest.q2();
        importer.importSynthetic(first, tenant, "tenant-a");
        assertRejected(tenant, change(second, "2026-07-02", "2026-06-30"), "INCOMPLETE_CUTOFF");
        assertRejected(tenant, change(second, "2026-04-01", "2026-03-31"), "OVERLAPPING_WINDOW");
        assertSinglePeriod(tenant, "synthetic-q1", 3);
    }

    @Test @Transactional
    void cutoffInversionsAreRejectedInBothArrivalOrders() throws Exception {
        UUID earlyFirst = provision();
        UUID lateFirst = provision();
        byte[] first = change(PatchItMetricsParserPositiveTest.fixture(), "2026-04-02", "2026-07-03");
        byte[] second = PeriodChronologyIntegrationTest.q2();
        importer.importSynthetic(first, earlyFirst, "tenant-a");
        assertRejected(earlyFirst, second, "CUTOFF_REGRESSION");
        importer.importSynthetic(second, lateFirst, "tenant-a");
        assertRejected(lateFirst, first, "CUTOFF_REGRESSION");
        assertSinglePeriod(earlyFirst, "synthetic-q1", 3);
        assertSinglePeriod(lateFirst, "synthetic-q2", 6);
    }

    private void assertRejected(UUID tenant, byte[] bytes, String code) {
        assertEquals(code, assertThrows(IllegalArgumentException.class,
            () -> importer.importSynthetic(bytes, tenant, "tenant-a")).getMessage());
    }

    private void assertSinglePeriod(UUID tenant, String id, long affected) {
        var accepted = snapshots.findCompletePeriods(tenant, "PatchIt-mock", 10, 0);
        assertEquals(1, accepted.size());
        assertEquals(id, accepted.getFirst().snapshotId());
        assertEquals(affected, accepted.getFirst().metrics().affectedAssets());
        assertEquals(1L, jdbc.queryForObject(
            "SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?", Long.class, tenant));
        assertEquals(1L, jdbc.queryForObject(
            "SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?", Long.class, tenant));
    }

    private UUID provision() {
        UUID tenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        return tenant;
    }

    private static byte[] change(byte[] bytes, String original, String replacement) {
        return new String(bytes, StandardCharsets.UTF_8).replace(original, replacement)
            .getBytes(StandardCharsets.UTF_8);
    }
}
