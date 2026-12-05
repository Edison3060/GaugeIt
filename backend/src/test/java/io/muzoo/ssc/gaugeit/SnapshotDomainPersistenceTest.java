package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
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
class SnapshotDomainPersistenceTest {
    @Autowired SnapshotRepository repository;
    @Autowired JdbcTemplate jdbc;

    private PostureSnapshot item(UUID tenant, String id, long eligible, long affected, long excluded) {
        return new PostureSnapshot(tenant, id, "PatchIt-mock",
            PostureSnapshot.PROVISIONAL_VERSION, "synthetic-revision", "a".repeat(64),
            Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-04-01T00:00:00Z"),
            Instant.parse("2026-04-02T00:00:00Z"), "UTC",
            new MetricValue(MetricValue.PROVISIONAL_METHOD, eligible, affected, excluded), null);
    }

    private UUID tenant() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", id);
        return id;
    }

    @Test @Transactional
    void syntheticQ1RepositoryRoundTripKeepsNumbersMethodAndExactUtc() {
        UUID id = tenant();
        var original = item(id, "synthetic-q1", 10, 3, 2);
        repository.insert(original);
        var actual = repository.findById(id, "synthetic-q1").orElseThrow();
        assertEquals(original.tenantId(), actual.tenantId());
        assertEquals(original.snapshotId(), actual.snapshotId());
        assertEquals(original.sourceNamespace(), actual.sourceNamespace());
        assertEquals(original.sourceSchemaVersion(), actual.sourceSchemaVersion());
        assertEquals(original.producerRevision(), actual.producerRevision());
        assertEquals(original.payloadSha256(), actual.payloadSha256());
        assertEquals(original.reportingStartUtc(), actual.reportingStartUtc());
        assertEquals(original.reportingEndUtc(), actual.reportingEndUtc());
        assertEquals(original.sourceCutoffUtc(), actual.sourceCutoffUtc());
        assertEquals("UTC", actual.reportingTimezone());
        assertEquals(MetricValue.PROVISIONAL_METHOD, actual.metrics().populationMethodId());
        assertEquals(10L, actual.metrics().eligibleAssets());
        assertEquals(3L, actual.metrics().affectedAssets());
        assertEquals(2L, actual.metrics().excludedAssets());
        assertEquals(0, actual.metrics().affectedPercent().orElseThrow()
            .compareTo(new java.math.BigDecimal("30")));
        assertNotNull(actual.ingestedAt());
    }

    @Test @Transactional
    void repositoryReadAndPageAreScopedToTenant() {
        UUID owner = tenant();
        UUID other = tenant();
        repository.insert(item(owner, "a", 10, 3, 2));
        repository.insert(item(owner, "b", 10, 3, 2));
        repository.insert(item(other, "a", 10, 3, 2));
        assertEquals(2, repository.findPage(owner, 10, 0).size());
        assertEquals(1, repository.findPage(other, 10, 0).size());
        assertTrue(repository.findById(other, "b").isEmpty());
        assertEquals(1, repository.findPage(owner, 1, 0).size());
        assertEquals(1, repository.findPage(owner, 1, 1).size());
        assertTrue(repository.findPage(owner, 1, 2).isEmpty());
    }

    @Test @Transactional
    void zeroDenominatorPersistsButRateIsExplicitlyAbsent() {
        UUID id = tenant();
        repository.insert(item(id, "zero", 0, 0, 0));
        var actual = repository.findById(id, "zero").orElseThrow();
        assertEquals(0, actual.metrics().eligibleAssets());
        assertTrue(actual.metrics().affectedPercent().isEmpty());
    }
}
