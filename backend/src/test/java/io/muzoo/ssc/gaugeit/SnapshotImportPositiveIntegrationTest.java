package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.repository.ImportJournalRepository;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SnapshotImportPositiveIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotImportService service;
    @Autowired ImportJournalRepository journal;
    @Autowired SnapshotRepository snapshots;

    private UUID provision() {
        UUID tenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        return tenant;
    }

    @Test @Transactional
    void sameOriginalBytesTwiceKeepOneImmutableSnapshotAndTwoJournalRows() throws Exception {
        UUID tenant = provision();
        byte[] bytes = PatchItMetricsParserPositiveTest.fixture();
        var first = service.importSynthetic(bytes, tenant, "tenant-a");
        var second = service.importSynthetic(bytes, tenant, "tenant-a");
        assertEquals(SnapshotImportService.Outcome.IMPORTED, first.outcome());
        assertEquals(SnapshotImportService.Outcome.DUPLICATE, second.outcome());
        assertEquals("synthetic-q1", first.snapshotId());
        assertEquals(first.sourceDigest(), second.sourceDigest());
        assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)),
            first.sourceDigest());
        assertEquals(1L, jdbc.queryForObject(
            "SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?", Long.class, tenant));
        var snapshot = snapshots.findById(tenant, "synthetic-q1").orElseThrow();
        assertEquals("PatchIt-mock", snapshot.sourceNamespace());
        assertEquals(10L, snapshot.metrics().eligibleAssets());
        assertEquals(3L, snapshot.metrics().affectedAssets());
        assertEquals(2L, snapshot.metrics().excludedAssets());
        assertEquals(0, snapshot.metrics().affectedPercent().orElseThrow()
            .compareTo(new java.math.BigDecimal("30")));
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), snapshot.reportingStartUtc());
        assertEquals(Instant.parse("2026-04-01T00:00:00Z"), snapshot.reportingEndUtc());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), snapshot.sourceCutoffUtc());
        assertNotNull(snapshot.ingestedAt());
        var attempts = journal.findAttempts(tenant, "synthetic-q1");
        assertEquals(2, attempts.size());
        assertEquals(1L, attempts.stream().filter(a -> a.outcome().equals("IMPORTED")).count());
        assertEquals(1L, attempts.stream().filter(a -> a.outcome().equals("DUPLICATE")).count());
        assertTrue(attempts.stream().allMatch(a -> a.digest().equals(first.sourceDigest())));
        assertTrue(attempts.stream().allMatch(a -> a.tenantId().equals(tenant)));
        assertTrue(attempts.stream().allMatch(a -> a.attemptedAt() != null));
    }

    @Test @Transactional
    void sameOpaqueSourceIdentityCanBeImportedIndependentlyInDifferentLocalTenants() throws Exception {
        UUID firstTenant = provision();
        UUID secondTenant = provision();
        byte[] bytes = PatchItMetricsParserPositiveTest.fixture();
        assertEquals(SnapshotImportService.Outcome.IMPORTED,
            service.importSynthetic(bytes, firstTenant, "tenant-a").outcome());
        assertEquals(SnapshotImportService.Outcome.IMPORTED,
            service.importSynthetic(bytes, secondTenant, "tenant-a").outcome());
        assertEquals(1, journal.findAttempts(firstTenant, "synthetic-q1").size());
        assertEquals(1, journal.findAttempts(secondTenant, "synthetic-q1").size());
        assertEquals(firstTenant, snapshots.findById(firstTenant, "synthetic-q1").orElseThrow().tenantId());
        assertEquals(secondTenant, snapshots.findById(secondTenant, "synthetic-q1").orElseThrow().tenantId());
    }
}
