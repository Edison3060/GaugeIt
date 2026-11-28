package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "gaugeit.synthetic.preview.enabled=true")
@Transactional
class ExecutiveReportDraftIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotRepository snapshots;
    @Autowired SnapshotImportService importer;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void projectsExactQuarterCoverageAndSourceWithoutRecordingApproval() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant, "REVIEWER");
        var imported = importer.importSynthetic(TrendApiIntegrationTest.fixture(1), tenant, "tenant-a");
        var persisted = snapshots.findById(tenant, "trend-q1").orElseThrow();

        mvc.perform(report(tenant, 1).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.templateRevision").value(1))
            .andExpect(jsonPath("$.reviewer").value(nullValue()))
            .andExpect(jsonPath("$.tenantId").value(tenant.toString()))
            .andExpect(jsonPath("$.interval.startUtc").value("2026-01-01T00:00:00Z"))
            .andExpect(jsonPath("$.interval.endUtc").value("2026-04-01T00:00:00Z"))
            .andExpect(jsonPath("$.interval.timezone").value("UTC"))
            .andExpect(jsonPath("$.windowStatus").value("OBSERVED"))
            .andExpect(jsonPath("$.source.snapshotId").value("trend-q1"))
            .andExpect(jsonPath("$.source.namespace").value("PatchIt-mock"))
            .andExpect(jsonPath("$.source.schemaVersion").value("gaugeit.patchit.provisional.1"))
            .andExpect(jsonPath("$.source.producerRevision").value(persisted.producerRevision()))
            .andExpect(jsonPath("$.source.digest").value(imported.sourceDigest()))
            .andExpect(jsonPath("$.source.cutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.source.importedAtUtc").value(persisted.ingestedAt().toString()))
            .andExpect(jsonPath("$.coverage.methodId").value("distinct-eligible-assets-v0"))
            .andExpect(jsonPath("$.coverage.affectedAssets").value(3))
            .andExpect(jsonPath("$.coverage.eligibleAssets").value(10))
            .andExpect(jsonPath("$.coverage.excludedAssets").value(2))
            .andExpect(jsonPath("$.coverage.affectedPercent").value(30))
            .andExpect(jsonPath("$.tickets.slaBreached").value(2))
            .andExpect(jsonPath("$.tickets.slaEvaluated").value(8))
            .andExpect(jsonPath("$.tickets.slaBreachPercent").value(25))
            .andExpect(jsonPath("$.tickets.verifiedResolved").value(3))
            .andExpect(jsonPath("$.exceptionsStatus").value("UNVERIFIED"))
            .andExpect(jsonPath("$.limitations", hasItems("SYNTHETIC_EVIDENCE", "HUMAN_REVIEW_REQUIRED")));
        assertEquals(persisted, snapshots.findById(tenant, "trend-q1").orElseThrow());
        assertEquals(1, importAttempts(tenant));
    }

    private static MockHttpServletRequestBuilder report(UUID tenant, int quarter) {
        return get("/api/v1/tenants/" + tenant + "/executive-report-draft")
            .param("year", "2026").param("quarter", Integer.toString(quarter));
    }

    private UUID tenant() {
        var tenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        return tenant;
    }

    private Authentication member(UUID tenant, String role) {
        String name = "draft_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username, password_hash, enabled) VALUES (?, ?, true)",
            name, "$2a$12$" + "a".repeat(53));
        jdbc.update("INSERT INTO tenant_memberships(username, tenant_id, role) VALUES (?, ?, ?)", name, tenant, role);
        var principal = new TenantPrincipal(name, "", tenant, role, true);
        return UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities());
    }

    private int importAttempts(UUID tenant) {
        return jdbc.queryForObject("SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?",
            Integer.class, tenant);
    }
}
