package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "gaugeit.synthetic.preview.enabled=true")
@Transactional
class TrendFreshnessIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired TestClock clock;
    @Autowired SnapshotImportService importer;
    @Autowired SnapshotRepository snapshots;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void clockCrossesExactThresholdWhileImportIsRecentAndCalendarKeepsGaps() throws Exception {
        UUID tenant = tenant();
        insert(tenant, "freshness-q2", "2001-04-01T00:00:00Z", "2001-07-01T00:00:00Z",
            "2001-07-02T00:00:00Z", "2001-09-29T23:00:00Z");
        insert(tenant, "freshness-q1", "2001-01-01T00:00:00Z", "2001-04-01T00:00:00Z",
            "2001-04-02T00:00:00Z", "2001-09-29T23:59:30Z");
        clock.now = Instant.parse("2001-09-29T23:59:59Z");
        read(tenant, 2001)
            .andExpect(jsonPath("$.freshness.status").value("WITHIN_THRESHOLD"))
            .andExpect(jsonPath("$.freshness.sourceAgeSeconds").value(7775999))
            .andExpect(jsonPath("$.freshness.importAgeSeconds").value(3599))
            .andExpect(jsonPath("$.buckets[2].status").value("MISSING_WINDOW"));

        clock.now = clock.now.plusSeconds(1);
        read(tenant, 2001)
            .andExpect(jsonPath("$.freshness.status").value("STALE"))
            .andExpect(jsonPath("$.freshness.asOfUtc").value("2001-09-30T00:00:00Z"))
            .andExpect(jsonPath("$.freshness.sourceCutoffUtc").value("2001-07-02T00:00:00Z"))
            .andExpect(jsonPath("$.freshness.importedAtUtc").value("2001-09-29T23:00:00Z"))
            .andExpect(jsonPath("$.freshness.sourceAgeSeconds").value(7776000))
            .andExpect(jsonPath("$.freshness.staleAfterSeconds").value(7776000))
            .andExpect(jsonPath("$.freshness.importAgeSeconds").value(3600))
            .andExpect(jsonPath("$.buckets[1].observation.affectedPercent").value(30));
    }

    @Test
    void freshUploadAndDuplicateLeaveDecadesOldSourceStaleAndImmutable() throws Exception {
        UUID tenant = tenant();
        byte[] old = new String(TrendApiIntegrationTest.fixture(1), StandardCharsets.UTF_8)
            .replace("2026-", "2001-").getBytes(StandardCharsets.UTF_8);
        assertEquals(SnapshotImportService.Outcome.IMPORTED, importer.importSynthetic(old, tenant, "tenant-a").outcome());
        var persisted = snapshots.findById(tenant, "trend-q1").orElseThrow();
        clock.now = persisted.ingestedAt().plusSeconds(15);
        long age = Duration.between(Instant.parse("2001-04-02T00:00:00Z"), clock.now).toSeconds();

        assertEquals(SnapshotImportService.Outcome.DUPLICATE, importer.importSynthetic(old, tenant, "tenant-a").outcome());
        read(tenant, 2001)
            .andExpect(jsonPath("$.freshness.status").value("STALE"))
            .andExpect(jsonPath("$.freshness.sourceAgeSeconds").value(age))
            .andExpect(jsonPath("$.freshness.importAgeSeconds").value(15))
            .andExpect(jsonPath("$.freshness.sourceCutoffUtc").value("2001-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.buckets[0].observation.sourceDigest").value(persisted.payloadSha256()));
        assertEquals(persisted, snapshots.findById(tenant, "trend-q1").orElseThrow());
        assertEquals(1, snapshots.findPage(tenant, 10, 0).size());
        assertEquals(2, jdbc.queryForObject(
            "SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?", Integer.class, tenant));
    }

    @Test
    void reportsMissingAndChronologicallyInvalidEvidenceWithoutPublishingAges() throws Exception {
        UUID tenant = tenant();
        clock.now = Instant.parse("2001-09-30T00:00:00Z");
        read(tenant, 2001)
            .andExpect(jsonPath("$.freshness.status").value("NO_OBSERVATION"))
            .andExpect(jsonPath("$.freshness.sourceCutoffUtc").value(nullValue()))
            .andExpect(jsonPath("$.freshness.importedAtUtc").value(nullValue()))
            .andExpect(jsonPath("$.freshness.sourceAgeSeconds").value(nullValue()))
            .andExpect(jsonPath("$.freshness.importAgeSeconds").value(nullValue()));

        insert(tenant, "future-import", "2001-04-01T00:00:00Z", "2001-07-01T00:00:00Z",
            "2001-07-02T00:00:00Z", "2001-10-01T00:00:00Z");
        read(tenant, 2001)
            .andExpect(jsonPath("$.freshness.status").value("INVALID_TIME_ORDER"))
            .andExpect(jsonPath("$.freshness.sourceAgeSeconds").value(nullValue()))
            .andExpect(jsonPath("$.freshness.importAgeSeconds").value(nullValue()));

        insert(tenant, "reversed-times", "2002-04-01T00:00:00Z", "2002-07-01T00:00:00Z",
            "2002-07-02T00:00:00Z", "2002-07-01T00:00:00Z");
        clock.now = Instant.parse("2002-10-01T00:00:00Z");
        read(tenant, 2002)
            .andExpect(jsonPath("$.freshness.status").value("INVALID_TIME_ORDER"))
            .andExpect(jsonPath("$.freshness.sourceAgeSeconds").value(nullValue()))
            .andExpect(jsonPath("$.freshness.importAgeSeconds").value(nullValue()));
        assertEquals(2, snapshots.findPage(tenant, 10, 0).size());
        assertEquals(0, jdbc.queryForObject(
            "SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?", Integer.class, tenant));
    }

    private UUID tenant() {
        var tenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        var name = username(tenant);
        jdbc.update("INSERT INTO app_users(username,password_hash,enabled) VALUES (?,?,true)",
            name, "$2a$12$" + "a".repeat(53));
        jdbc.update("INSERT INTO tenant_memberships(username,tenant_id,role) VALUES (?,?,'REVIEWER')", name, tenant);
        return tenant;
    }

    private ResultActions read(UUID tenant, int year) throws Exception {
        var principal = new TenantPrincipal(username(tenant), "", tenant, "REVIEWER", true);
        var auth = UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities());
        return mvc.perform(get(TrendApiIntegrationTest.path(tenant))
                .param("year", String.valueOf(year)).param("cadence", "QUARTERLY")
                .with(authentication(auth)))
            .andExpect(status().isOk());
    }

    private static String username(UUID tenant) {
        return "freshness_" + tenant.toString().replace("-", "");
    }

    private void insert(UUID tenant, String id, String start, String end, String cutoff, String imported) {
        jdbc.update("""
            INSERT INTO imported_snapshots (
                tenant_id, snapshot_id, source_namespace, source_schema_version, producer_revision,
                payload_sha256, reporting_start_utc, reporting_end_utc, source_cutoff_utc, ingested_at,
                population_method_id, eligible_assets, affected_assets, excluded_assets
            ) VALUES (?,?,'PatchIt-mock','gaugeit.patchit.provisional.0','freshness-fixture',?,?,?,?,?,
                      'distinct-eligible-assets-v0',10,3,0)
            """, tenant, id, "c".repeat(64), timestamp(start), timestamp(end), timestamp(cutoff), timestamp(imported));
    }

    private static Timestamp timestamp(String text) {
        return Timestamp.from(Instant.parse(text));
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class FixtureTime {
        @Bean
        @Primary
        TestClock fixtureUtcClock() {
            return new TestClock();
        }
    }

    static final class TestClock extends Clock {
        Instant now = Instant.EPOCH;

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(now, zone);
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
