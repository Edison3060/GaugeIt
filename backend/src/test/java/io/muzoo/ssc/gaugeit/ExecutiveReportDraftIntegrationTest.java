package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.ingest.PatchItMetricsParser;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.nio.charset.StandardCharsets;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    @Autowired PatchItMetricsParser parser;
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

    @Test
    void keepsMissingSourceAndZeroDenominatorsInTheDraftWithExplicitLimits() throws Exception {
        UUID tenant = tenant();
        var ciso = member(tenant, "CISO");
        importer.importSynthetic(TrendApiIntegrationTest.fixture(3), tenant, "tenant-a");

        mvc.perform(report(tenant, 1).with(authentication(ciso)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.windowStatus").value("MISSING_WINDOW"))
            .andExpect(jsonPath("$.source").value(nullValue()))
            .andExpect(jsonPath("$.coverage").value(nullValue()))
            .andExpect(jsonPath("$.executiveSummary").isEmpty())
            .andExpect(jsonPath("$.limitations", hasItems("SOURCE_UNAVAILABLE", "HUMAN_REVIEW_REQUIRED")));
        mvc.perform(report(tenant, 3).with(authentication(ciso)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.coverage.eligibleAssets").value(0))
            .andExpect(jsonPath("$.coverage.affectedPercent").value(nullValue()))
            .andExpect(jsonPath("$.tickets.slaEvaluated").value(0))
            .andExpect(jsonPath("$.tickets.slaBreachPercent").value(nullValue()))
            .andExpect(jsonPath("$.executiveSummary.length()").value(1))
            .andExpect(jsonPath("$.executiveSummary[0].metric").value("VERIFIED_RESOLUTIONS"))
            .andExpect(jsonPath("$.limitations", hasItems("EMPTY_ASSET_POPULATION", "EMPTY_SLA_POPULATION")));
        assertEquals(1, snapshots.findPage(tenant, 10, 0).size());
        assertEquals(1, importAttempts(tenant));
    }

    @Test
    void requiresActiveTenantMembershipAndExactPeriodSelectors() throws Exception {
        UUID tenant = tenant();
        UUID foreign = tenant();
        var reviewer = member(tenant, "REVIEWER");
        var board = member(tenant, "BOARD_VIEWER");

        mvc.perform(report(tenant, 1)).andExpect(status().isUnauthorized());
        mvc.perform(report(tenant, 1).with(authentication(board))).andExpect(status().isForbidden());
        mvc.perform(report(foreign, 1).with(authentication(reviewer))).andExpect(status().isForbidden());
        mvc.perform(report(tenant, 1).param("quarter", "2").with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        mvc.perform(report(tenant, 5).with(authentication(reviewer))).andExpect(status().isBadRequest());

        jdbc.update("UPDATE app_users SET enabled = false WHERE username = ?", reviewer.getName());
        mvc.perform(report(tenant, 1).with(authentication(reviewer))).andExpect(status().isForbidden());
        assertEquals(0, importAttempts(tenant));
        assertEquals(0, importAttempts(foreign));
    }


    @Test
    void tiesEachClaimAndMeasuredChangeToExactStoredSourceWindows() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant, "REVIEWER");
        var baseline = importer.importSynthetic(mttr(1), tenant, "tenant-a");
        var selected = importer.importSynthetic(mttr(2), tenant, "tenant-a");

        mvc.perform(report(tenant, 1).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.executiveSummary[0].snapshotId").value("mttr-q1"))
            .andExpect(jsonPath("$.executiveSummary[0].text")
                .value("3 of 10 eligible distinct assets were affected at the source cutoff."))
            .andExpect(jsonPath("$.executiveSummary[1].text")
                .value("2 of 8 evaluated tickets breached SLA at the source cutoff."))
            .andExpect(jsonPath("$.riskChange").value(nullValue()));

        mvc.perform(report(tenant, 2).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.executiveSummary[2].snapshotId").value("mttr-q2"))
            .andExpect(jsonPath("$.executiveSummary[2].text")
                .value("6 ticket resolutions were independently verified during the selected window."))
            .andExpect(jsonPath("$.source.cutoffUtc").value("2026-07-02T00:00:00Z"))
            .andExpect(jsonPath("$.source.digest").value(selected.sourceDigest()))
            .andExpect(jsonPath("$.riskChange.baselineSource.cutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.riskChange.baselineSource.digest").value(baseline.sourceDigest()))
            .andExpect(jsonPath("$.riskChange.observation.baseline.totalSeconds").value(5400))
            .andExpect(jsonPath("$.riskChange.observation.baseline.resolvedTickets").value(3))
            .andExpect(jsonPath("$.riskChange.observation.baseline.meanSeconds").value(1800))
            .andExpect(jsonPath("$.riskChange.observation.selected.totalSeconds").value(8100))
            .andExpect(jsonPath("$.riskChange.observation.selected.resolvedTickets").value(6))
            .andExpect(jsonPath("$.riskChange.observation.selected.meanSeconds").value(1350))
            .andExpect(jsonPath("$.riskChange.observation.changeSeconds").value(-450))
            .andExpect(jsonPath("$.riskChange.observation.percentChange").value(-25))
            .andExpect(jsonPath("$.riskChange.observation.text")
                .value("Mean verified remediation time decreased between the two measured quarters."));
        assertEquals(2, importAttempts(tenant));
    }


    @Test
    void withholdsIncompatibleComparisonsAndRejectsCallerSuppliedClaims() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant, "REVIEWER");
        importer.importSynthetic(mttr(1), tenant, "tenant-a");
        var differentPolicy = new String(mttr(2), StandardCharsets.UTF_8)
            .replace("synthetic-policy-v1", "synthetic-policy-v2");
        var accepted = importer.importSynthetic(differentPolicy.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a");
        for (String claim : new String[]{"improvement", "compliance", "roi", "reviewer", "status"}) {
            mvc.perform(report(tenant, 2).param(claim, "unverified").with(authentication(reviewer)))
                .andExpect(status().isBadRequest());
        }

        mvc.perform(report(tenant, 2).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.riskChange").value(nullValue()))
            .andExpect(jsonPath("$.source.digest").value(accepted.sourceDigest()))
            .andExpect(jsonPath("$.limitations", hasItems("COMPARABLE_REMEDIATION_EVIDENCE_UNAVAILABLE")));
        assertEquals(2, snapshots.findPage(tenant, 10, 0).size());
        assertEquals(2, importAttempts(tenant));
    }

    @Test
    void withholdsPercentageWhenTheComparableBaselineIsZero() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant, "REVIEWER");
        var zeroBaseline = new String(mttr(1), StandardCharsets.UTF_8).replace("5400", "0");
        importer.importSynthetic(zeroBaseline.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a");
        importer.importSynthetic(mttr(2), tenant, "tenant-a");

        mvc.perform(report(tenant, 2).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.riskChange.observation.baseline.meanSeconds").value(0))
            .andExpect(jsonPath("$.riskChange.observation.changeSeconds").value(1350))
            .andExpect(jsonPath("$.riskChange.observation.percentChange").value(nullValue()));
    }

    @Test
    void rejectsTheUnsignedPatchItDraftWithoutAReportObservation() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant, "REVIEWER");
        try (var source = getClass().getResourceAsStream("/fixtures/patchit-unsigned-v0.json")) {
            assertEquals("INVALID_FIELDS", assertThrows(IllegalArgumentException.class,
                () -> parser.parse(source.readAllBytes(), tenant, "tenant-a")).getMessage());
        }
        mvc.perform(report(tenant, 4).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.source").value(nullValue()))
            .andExpect(jsonPath("$.executiveSummary").isEmpty());
        assertEquals(0, importAttempts(tenant));
    }

    private static byte[] mttr(int quarter) throws Exception {
        try (var source = ExecutiveReportDraftIntegrationTest.class.getResourceAsStream(
                "/fixtures/mttr-provisional-q" + quarter + ".json")) {
            return source.readAllBytes();
        }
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
