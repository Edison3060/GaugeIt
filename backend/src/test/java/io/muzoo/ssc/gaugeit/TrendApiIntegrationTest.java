package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "gaugeit.synthetic.preview.enabled=true")
@Transactional
class TrendApiIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotRepository snapshots;
    @Autowired SnapshotImportService importer;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void persistsThreeVersionedObservationsAndReturnsExactRatesAndCutoffs() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant);
        importer.importSynthetic(fixture(3), tenant, "tenant-a");
        var first = importer.importSynthetic(fixture(1), tenant, "tenant-a");
        importer.importSynthetic(fixture(2), tenant, "tenant-a");

        var persisted = snapshots.findById(tenant, "trend-q1").orElseThrow();
        assertEquals(first.sourceDigest(), persisted.payloadSha256());
        assertEquals(8, persisted.tickets().slaEvaluatedAtCutoff());
        assertEquals(2, persisted.tickets().slaBreachedAtCutoff());
        assertEquals(5, jdbc.queryForObject(
            "SELECT CAST(version AS INTEGER) FROM flyway_schema_history WHERE version = '5' AND success",
            Integer.class));

        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "QUARTERLY")
                .with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.dataStatus").value("SYNTHETIC_NOT_APPROVED"))
            .andExpect(jsonPath("$.buckets.length()").value(4))
            .andExpect(jsonPath("$.buckets[0].startUtc").value("2026-01-01T00:00:00Z"))
            .andExpect(jsonPath("$.buckets[0].endUtc").value("2026-04-01T00:00:00Z"))
            .andExpect(jsonPath("$.buckets[0].observation.sourceCutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.buckets[0].observation.sourceDigest").value(first.sourceDigest()))
            .andExpect(jsonPath("$.buckets[0].observation.tickets.populationAtCutoff").value(12))
            .andExpect(jsonPath("$.buckets[0].observation.tickets.openAtCutoff").value(5))
            .andExpect(jsonPath("$.buckets[0].observation.tickets.verifiedResolvedInWindow").value(3))
            .andExpect(jsonPath("$.buckets[0].observation.tickets.slaBreachPercent").value(25))
            .andExpect(jsonPath("$.buckets[1].observation.snapshotId").value("trend-q2"))
            .andExpect(jsonPath("$.buckets[1].observation.tickets.verifiedResolvedInWindow").value(6))
            .andExpect(jsonPath("$.buckets[1].observation.tickets.slaBreachPercent").value(0))
            .andExpect(jsonPath("$.buckets[2].observation.snapshotId").value("trend-q3"))
            .andExpect(jsonPath("$.buckets[2].observation.tickets.openAtCutoff").value(2))
            .andExpect(jsonPath("$.buckets[2].observation.tickets.slaBreachPercent").value(nullValue()))
            .andExpect(jsonPath("$.buckets[2].observation.affectedPercent").value(nullValue()))
            .andExpect(jsonPath("$.buckets[3].status").value("MISSING_WINDOW"))
            .andExpect(jsonPath("$.buckets[3].observation").value(nullValue()));
    }

    static byte[] fixture(int quarter) throws IOException {
        try (var source = TrendApiIntegrationTest.class.getResourceAsStream(
                "/fixtures/trend-provisional-q" + quarter + ".json")) {
            return source.readAllBytes();
        }
    }

    UUID tenant() {
        var tenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        return tenant;
    }

    Authentication member(UUID tenant) {
        String name = "trends_" + tenant.toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username, password_hash, enabled) VALUES (?, ?, true)",
            name, "$2a$12$" + "a".repeat(53));
        jdbc.update("INSERT INTO tenant_memberships(username, tenant_id, role) VALUES (?, ?, 'REVIEWER')",
            name, tenant);
        var principal = new TenantPrincipal(name, "", tenant, "REVIEWER", true);
        return UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities());
    }

    static String path(UUID tenant) {
        return "/api/v1/tenants/" + tenant + "/trends";
    }
}
