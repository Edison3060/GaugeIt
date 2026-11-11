package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.repository.ImportJournalRepository;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SnapshotImportAbuseIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotImportService service;
    @Autowired SnapshotRepository snapshots;
    @Autowired ImportJournalRepository journal;

    private UUID provision() {
        UUID tenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        return tenant;
    }

    private String fixture() throws Exception {
        return new String(PatchItMetricsParserPositiveTest.fixture(), StandardCharsets.UTF_8);
    }

    @Test @Transactional
    void sameIdentityChangedContentReportsConflictWithoutOverwritingOriginal() throws Exception {
        UUID tenant = provision();
        byte[] original = PatchItMetricsParserPositiveTest.fixture();
        assertEquals(SnapshotImportService.Outcome.IMPORTED,
            service.importSynthetic(original, tenant, "tenant-a").outcome());
        String altered = fixture().replace("\"affectedAssets\": 3", "\"affectedAssets\": 4");
        var conflict = service.importSynthetic(altered.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a");
        assertEquals(SnapshotImportService.Outcome.CONFLICT, conflict.outcome());
        assertEquals(1L, jdbc.queryForObject(
            "SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?", Long.class, tenant));
        var snapshot = snapshots.findById(tenant, "synthetic-q1").orElseThrow();
        assertEquals(3L, snapshot.metrics().affectedAssets());
        assertEquals(10L, snapshot.metrics().eligibleAssets());
        assertEquals(2L, snapshot.metrics().excludedAssets());
        assertNotEquals(snapshot.payloadSha256(), conflict.sourceDigest());
        assertEquals(2, journal.findAttempts(tenant, "synthetic-q1").size());
        assertEquals(1L, journal.findAttempts(tenant, "synthetic-q1").stream()
            .filter(a -> a.outcome().equals("IMPORTED")).count());
        assertEquals(1L, journal.findAttempts(tenant, "synthetic-q1").stream()
            .filter(a -> a.outcome().equals("CONFLICT")).count());
        assertEquals(0, journal.findAttempts(UUID.randomUUID(), "synthetic-q1").size());
    }

    @Test @Transactional
    void invalidVersionMissingDenominatorAndForgedSourceTenantCannotWriteJournal() throws Exception {
        UUID tenant = provision();
        String source = fixture();
        String badVersion = source.replace("gaugeit.patchit.provisional.0", "PatchIt-real-v999");
        String missingDenominator = source.replace("\"eligibleAssets\": 10,", "");
        String forgedTenant = source.replace("\"tenantId\": \"tenant-a\"", "\"tenantId\": \"tenant-b\"");
        assertEquals("UNKNOWN_VERSION", assertThrows(IllegalArgumentException.class,
            () -> service.importSynthetic(badVersion.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a"))
            .getMessage());
        assertEquals("INVALID_FIELDS", assertThrows(IllegalArgumentException.class,
            () -> service.importSynthetic(missingDenominator.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a"))
            .getMessage());
        assertEquals("TENANT_MISMATCH", assertThrows(IllegalArgumentException.class,
            () -> service.importSynthetic(forgedTenant.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a"))
            .getMessage());
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?",
            Long.class, tenant));
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?",
            Long.class, tenant));
    }

    @Test @Transactional
    void unknownLocalTenantCannotProvisionItselfOrImport() throws Exception {
        UUID unknown = UUID.randomUUID();
        assertEquals("TENANT_UNPROVISIONED", assertThrows(IllegalArgumentException.class,
            () -> service.importSynthetic(PatchItMetricsParserPositiveTest.fixture(), unknown, "tenant-a"))
            .getMessage());
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM tenant_scopes WHERE tenant_id = ?",
            Long.class, unknown));
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?",
            Long.class, unknown));
    }

    @Test @Transactional
    void overlappingDifferentSnapshotIdFailsClosedBeforeSecondMutation() throws Exception {
        UUID tenant = provision();
        byte[] original = PatchItMetricsParserPositiveTest.fixture();
        service.importSynthetic(original, tenant, "tenant-a");
        String overlap = fixture().replace("\"snapshotId\": \"synthetic-q1\"",
            "\"snapshotId\": \"synthetic-q1-v2\"");
        assertEquals("OVERLAPPING_WINDOW", assertThrows(IllegalArgumentException.class,
            () -> service.importSynthetic(overlap.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a"))
            .getMessage());
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?",
            Long.class, tenant));
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?",
            Long.class, tenant));
    }

    @Test @Transactional
    void journalUpdateIsRejectedAtPostgresqlBoundary() throws Exception {
        UUID tenant = provision();
        service.importSynthetic(PatchItMetricsParserPositiveTest.fixture(), tenant, "tenant-a");
        assertThrows(DataAccessException.class, () -> jdbc.update("""
            UPDATE snapshot_import_attempts SET outcome = 'DUPLICATE' WHERE tenant_id = ?
            """, tenant));
    }

    @Test @Transactional
    void journalDeleteIsRejectedAtPostgresqlBoundary() throws Exception {
        UUID tenant = provision();
        service.importSynthetic(PatchItMetricsParserPositiveTest.fixture(), tenant, "tenant-a");
        assertThrows(DataAccessException.class, () -> jdbc.update(
            "DELETE FROM snapshot_import_attempts WHERE tenant_id = ?", tenant));
    }
}
