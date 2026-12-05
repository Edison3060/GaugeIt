package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.io.IOException;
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

    @Test
    void returnsOneQuarterWithSourceCutoffAndServerSelectedMetric() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant);
        importer.importSynthetic(fixture(2), tenant, "tenant-a");
        var first = importer.importSynthetic(fixture(1), tenant, "tenant-a");
        var persisted = snapshots.findById(tenant, "trend-q1").orElseThrow();
        assertEquals(first.sourceDigest(), persisted.payloadSha256());

        mvc.perform(quarter(tenant, "2026", "1", "SLA_BREACHES").with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.tenantId").value(tenant.toString()))
            .andExpect(jsonPath("$.year").value(2026))
            .andExpect(jsonPath("$.quarter").value(1))
            .andExpect(jsonPath("$.source").value("PatchIt-mock"))
            .andExpect(jsonPath("$.metric").value("SLA_BREACHES"))
            .andExpect(jsonPath("$.period.startUtc").value("2026-01-01T00:00:00Z"))
            .andExpect(jsonPath("$.period.endUtc").value("2026-04-01T00:00:00Z"))
            .andExpect(jsonPath("$.period.observation.sourceCutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.freshness.sourceCutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.period.observation.sourceDigest").value(first.sourceDigest()))
            .andExpect(jsonPath("$.period.observation.affectedAssets").value(3))
            .andExpect(jsonPath("$.period.observation.eligibleAssets").value(10))
            .andExpect(jsonPath("$.period.observation.tickets.slaEvaluatedAtCutoff").value(8))
            .andExpect(jsonPath("$.period.observation.tickets.slaBreachPercent").value(25))
            .andExpect(jsonPath("$.selectedCount").value(2));

        mvc.perform(quarter(tenant, "2026", "2", "VERIFIED_RESOLUTIONS").with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.period.observation.snapshotId").value("trend-q2"))
            .andExpect(jsonPath("$.freshness.sourceCutoffUtc").value("2026-07-02T00:00:00Z"))
            .andExpect(jsonPath("$.selectedCount").value(6));
    }

    @Test
    void dashboardRejectsInvalidSelectorsAndCannotMixTenantOrWindowData() throws Exception {
        UUID tenant = tenant();
        UUID foreign = tenant();
        var reviewer = member(tenant);
        importer.importSynthetic(fixture(1), tenant, "tenant-a");
        importer.importSynthetic(fixture(2), foreign, "tenant-a");

        mvc.perform(quarter(tenant, "2026", "1", "AFFECTED_ASSETS")).andExpect(status().isUnauthorized());
        mvc.perform(quarter(foreign, "2026", "2", "SLA_BREACHES").with(authentication(reviewer)))
            .andExpect(status().isForbidden());
        mvc.perform(quarter(tenant, "2026", "5", "SLA_BREACHES").with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        mvc.perform(quarter(tenant, "9999", "1", "SLA_BREACHES").with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        mvc.perform(quarter(tenant, "2026", "1", "OPEN_RISK_SCORE").with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        mvc.perform(quarter(tenant, "2026", "1", "SLA_BREACHES").param("quarter", "2")
                .with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        mvc.perform(quarter(tenant, "2026", "1", "SLA_BREACHES").param("offset", "1")
                .with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/tenants/" + tenant + "/dashboard")
                .param("year", "2026").param("quarter", "1").param("source", "PatchIt")
                .param("metric", "SLA_BREACHES").with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        mvc.perform(quarter(tenant, "2026", "2", "SLA_BREACHES").with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.period.status").value("MISSING_WINDOW"))
            .andExpect(jsonPath("$.period.observation").value(nullValue()))
            .andExpect(jsonPath("$.freshness.status").value("NO_OBSERVATION"))
            .andExpect(jsonPath("$.selectedCount").value(nullValue()));
        mvc.perform(quarter(tenant, "2026", "1", "SLA_BREACHES").with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.period.observation.snapshotId").value("trend-q1"))
            .andExpect(jsonPath("$.selectedCount").value(2));

        assertEquals(1, snapshots.findPage(tenant, 10, 0).size());
        assertEquals(1, snapshots.findPage(foreign, 10, 0).size());
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?",
            Integer.class, tenant));
        jdbc.update("UPDATE app_users SET enabled = false WHERE username = ?", reviewer.getName());
        mvc.perform(quarter(tenant, "2026", "1", "SLA_BREACHES").with(authentication(reviewer)))
            .andExpect(status().isForbidden());
    }

    private static MockHttpServletRequestBuilder quarter(UUID tenant, String year, String quarter, String metric) {
        return get("/api/v1/tenants/" + tenant + "/dashboard")
            .param("year", year).param("quarter", quarter).param("source", "PatchIt-mock").param("metric", metric);
    }

    @Test
    void sparseAndLegacyPeriodsRemainUnavailableWithoutChangingStoredData() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant);
        importer.importSynthetic(PatchItMetricsParserPositiveTest.fixture(), tenant, "tenant-a");
        importer.importSynthetic(fixture(3), tenant, "tenant-a");
        var request = get(path(tenant)).param("year", "2026").param("cadence", "QUARTERLY");
        mvc.perform(request.with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.buckets[0].observation.affectedPercent").value(30))
            .andExpect(jsonPath("$.buckets[0].observation.tickets").value(nullValue()))
            .andExpect(jsonPath("$.buckets[1].status").value("MISSING_WINDOW"))
            .andExpect(jsonPath("$.buckets[1].observation").value(nullValue()))
            .andExpect(jsonPath("$.buckets[2].observation.tickets.slaBreachedAtCutoff").value(0))
            .andExpect(jsonPath("$.buckets[2].observation.tickets.slaBreachPercent").value(nullValue()));
        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "MONTHLY")
                .with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.buckets.length()").value(12))
            .andExpect(jsonPath("$.buckets[0].status").value("UNALIGNED_WINDOW"))
            .andExpect(jsonPath("$.buckets[3].status").value("MISSING_WINDOW"))
            .andExpect(jsonPath("$.buckets[6].observation").value(nullValue()));
        assertEquals(2, jdbc.queryForObject(
            "SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?", Integer.class, tenant));
        assertEquals(2, jdbc.queryForObject(
            "SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?", Integer.class, tenant));
    }

    @Test
    void trendReadsRequireActiveMembershipWithBoundedCalendarInput() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant);
        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "QUARTERLY"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get(path(tenant())).param("year", "2026").param("cadence", "QUARTERLY")
                .with(authentication(reviewer)).header("X-Tenant-ID", tenant.toString()))
            .andExpect(status().isForbidden());
        mvc.perform(get(path(tenant)).param("year", "9999").param("cadence", "QUARTERLY")
                .with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "WEEKLY")
                .with(authentication(reviewer)))
            .andExpect(status().isBadRequest());
        jdbc.update("UPDATE app_users SET enabled = false WHERE username = ?", reviewer.getName());
        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "QUARTERLY")
                .with(authentication(reviewer)))
            .andExpect(status().isForbidden());
    }

    @Test
    void rejectsUnverifiedAndMalformedTicketAggregatesWithoutWriting() throws Exception {
        UUID tenant = tenant();
        String fixture = new String(fixture(1), StandardCharsets.UTF_8);
        assertRejected(tenant, fixture.replace("\"slaBreachedAtCutoff\": 2", "\"slaBreachedAtCutoff\": 9"),
            "INVALID_COUNTS");
        assertRejected(tenant, fixture.replace("synthetic-distinct-ticket-window-v1", "unknown"),
            "UNKNOWN_METHOD");
        assertRejected(tenant, fixture.replace("gaugeit.patchit.provisional.1", "gaugeit.patchit.provisional.0"),
            "INVALID_FIELDS");
        assertRejected(tenant, fixture.replace("2026-04-02", "2026-03-30"), "INCOMPLETE_CUTOFF");
        assertRejected(tenant, fixture.replace("tenant-a", "foreign-tenant"), "TENANT_MISMATCH");
        assertEquals(0, jdbc.queryForObject(
            "SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?", Integer.class, tenant));
        assertEquals(0, jdbc.queryForObject(
            "SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?", Integer.class, tenant));
    }

    @Test
    void comparesPersistedCompatibleMttrWindowsUsingExactCohortRatios() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant);
        importer.importSynthetic(mttrFixture(2), tenant, "tenant-a");
        var imported = importer.importSynthetic(mttrFixture(1), tenant, "tenant-a");
        var persisted = snapshots.findById(tenant, "mttr-q1").orElseThrow();
        assertEquals(imported.sourceDigest(), persisted.payloadSha256());
        assertEquals(5400, persisted.tickets().mttr().totalResolutionSeconds());
        assertEquals(3, persisted.tickets().mttr().resolvedTickets());

        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "QUARTERLY")
                .with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.buckets[0].observation.sourceCutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.buckets[0].observation.mttr.meanSeconds").value(1800))
            .andExpect(jsonPath("$.buckets[0].mttrComparison.status").value("NO_PREVIOUS_WINDOW"))
            .andExpect(jsonPath("$.buckets[1].observation.sourceCutoffUtc").value("2026-07-02T00:00:00Z"))
            .andExpect(jsonPath("$.buckets[1].observation.mttr.resolvedTickets").value(6))
            .andExpect(jsonPath("$.buckets[1].observation.mttr.meanSeconds").value(1350))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.status").value("AVAILABLE"))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.absoluteChangeSeconds").value(-450))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.percentChange").value(-25))
            .andExpect(jsonPath("$.buckets[2].mttrComparison").value(nullValue()));
    }

    @Test
    void guardsChangesWhenMethodsCohortsOrPoliciesDiffer() throws Exception {
        assertIncompatible("synthetic-import-to-verified-v1", "synthetic-triage-to-verified-v1", "METHOD_CHANGED");
        assertIncompatible("synthetic-all-verified-v1", "synthetic-standard-verified-v1", "COHORT_CHANGED");
        assertIncompatible("synthetic-policy-v1", "synthetic-policy-v2", "POLICY_CHANGED");
    }

    @Test
    void preservesAbsoluteChangeWithZeroBaselineAndNeverBridgesGaps() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant);
        String first = new String(mttrFixture(1), StandardCharsets.UTF_8);
        importer.importSynthetic(first.replace("5400", "0").getBytes(StandardCharsets.UTF_8), tenant, "tenant-a");
        String second = new String(mttrFixture(2), StandardCharsets.UTF_8);
        importer.importSynthetic(mttrFixture(2), tenant, "tenant-a");
        String fourth = second.replace("mttr-q2", "mttr-q4")
            .replace("2026-04-01", "2026-10-01")
            .replace("2026-07-01", "2027-01-01").replace("2026-07-02", "2027-01-02");
        importer.importSynthetic(fourth.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a");

        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "QUARTERLY")
                .with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.buckets[0].observation.mttr.meanSeconds").value(0))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.status").value("ZERO_BASELINE"))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.absoluteChangeSeconds").value(1350))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.percentChange").value(nullValue()))
            .andExpect(jsonPath("$.buckets[2].observation").value(nullValue()))
            .andExpect(jsonPath("$.buckets[3].mttrComparison.status").value("NO_PREVIOUS_WINDOW"))
            .andExpect(jsonPath("$.buckets[3].mttrComparison.absoluteChangeSeconds").value(nullValue()));
        assertEquals(3, snapshots.findPage(tenant, 10, 0).size());
        assertEquals(0, snapshots.findById(tenant, "mttr-q1").orElseThrow().tickets().mttr().totalResolutionSeconds());
    }

    @Test
    void suppressesChangeWithoutResolvedTicketsOrLegacyMttr() throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant);
        importer.importSynthetic(fixture(1), tenant, "tenant-a");
        String second = new String(mttrFixture(2), StandardCharsets.UTF_8)
            .replace("\"verifiedResolvedInWindow\": 6", "\"verifiedResolvedInWindow\": 0")
            .replace("\"resolvedTickets\": 6", "\"resolvedTickets\": 0")
            .replace("8100", "0");
        importer.importSynthetic(second.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a");
        String third = new String(mttrFixture(2), StandardCharsets.UTF_8).replace("mttr-q2", "mttr-q3")
            .replace("2026-07-01", "2026-10-01").replace("2026-07-02", "2026-10-02")
            .replace("2026-04-01", "2026-07-01");
        importer.importSynthetic(third.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a");

        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "QUARTERLY")
                .with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.buckets[0].observation.mttr").value(nullValue()))
            .andExpect(jsonPath("$.buckets[1].observation.mttr.meanSeconds").value(nullValue()))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.status").value("MISSING_BASELINE_MTTR"))
            .andExpect(jsonPath("$.buckets[2].mttrComparison.status").value("NO_RESOLVED_TICKETS"))
            .andExpect(jsonPath("$.buckets[2].mttrComparison.absoluteChangeSeconds").value(nullValue()));
    }

    @Test
    void rejectsInvalidV2CohortAndDurationEvidenceWithoutMutation() throws Exception {
        UUID tenant = tenant();
        String first = new String(mttrFixture(1), StandardCharsets.UTF_8);
        assertRejected(tenant, first.replace("synthetic-policy-v1", "unknown"), "UNKNOWN_METHOD");
        assertRejected(tenant, first.replace("\"resolvedTickets\": 3", "\"resolvedTickets\": 4"), "INVALID_COUNTS");
        assertRejected(tenant, first.replace("5400", "9007199254740992"), "INVALID_COUNTS");
        assertRejected(tenant, first.replace("5400", "-1"), "INVALID_COUNTS");
        assertRejected(tenant, first.replace("\"resolvedTickets\": 3", "\"resolvedTickets\": 0"), "INVALID_COUNTS");
        assertRejected(tenant, first.replace("gaugeit.patchit.provisional.2", "gaugeit.patchit.provisional.1"),
            "INVALID_FIELDS");
        assertEquals(0, snapshots.findPage(tenant, 10, 0).size());
        assertEquals(0, jdbc.queryForObject(
            "SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?", Integer.class, tenant));
    }

    private void assertIncompatible(String original, String changed, String expected) throws Exception {
        UUID tenant = tenant();
        var reviewer = member(tenant);
        importer.importSynthetic(mttrFixture(1), tenant, "tenant-a");
        String second = new String(mttrFixture(2), StandardCharsets.UTF_8).replace(original, changed);
        importer.importSynthetic(second.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a");

        mvc.perform(get(path(tenant)).param("year", "2026").param("cadence", "QUARTERLY")
                .with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.buckets[1].mttrComparison.status").value(expected))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.absoluteChangeSeconds").value(nullValue()))
            .andExpect(jsonPath("$.buckets[1].mttrComparison.percentChange").value(nullValue()));
        assertEquals(2, snapshots.findPage(tenant, 10, 0).size());
    }

    private static byte[] mttrFixture(int quarter) throws IOException {
        try (var source = TrendApiIntegrationTest.class.getResourceAsStream(
                "/fixtures/mttr-provisional-q" + quarter + ".json")) {
            return source.readAllBytes();
        }
    }

    private void assertRejected(UUID tenant, String json, String code) {
        assertEquals(code, assertThrows(IllegalArgumentException.class,
            () -> importer.importSynthetic(json.getBytes(StandardCharsets.UTF_8), tenant, "tenant-a")).getMessage());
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
