package io.muzoo.ssc.gaugeit;

import com.jayway.jsonpath.JsonPath;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("synthetic-import")
@SpringBootTest(properties = {
    "gaugeit.synthetic.import.enabled=true",
    "gaugeit.synthetic.import.tenant-id=2136d631-c40b-4a81-8c58-21c23c617f03",
    "gaugeit.synthetic.import.source-alias=tenant-a"
})
@Transactional
class SnapshotImportReviewIntegrationTest {
    private static final UUID TENANT = UUID.fromString("2136d631-c40b-4a81-8c58-21c23c617f03");
    private static final String PATH = "/api/v1/tenants/" + TENANT + "/imports";
    private static final String PASSWORD = "synthetic-review-test-password";
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired SnapshotRepository snapshots;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", TENANT);
    }

    @Test void activeCisoUploadsOriginalBytesAndReceivesPersistedFacts() throws Exception {
        Login login = login(TENANT, "CISO");
        byte[] fixture = PatchItMetricsParserPositiveTest.fixture();
        String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(fixture));
        upload(PATH, login, fixture).andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
            .andExpect(jsonPath("$.outcome").value("IMPORTED"))
            .andExpect(jsonPath("$.accepted").value(1))
            .andExpect(jsonPath("$.skipped").value(0))
            .andExpect(jsonPath("$.invalid").value(0))
            .andExpect(jsonPath("$.snapshot.sourceDigest").value(digest))
            .andExpect(jsonPath("$.snapshot.sourceSchemaVersion").value("gaugeit.patchit.provisional.0"))
            .andExpect(jsonPath("$.snapshot.producerRevision").value("synthetic-fixture-1"))
            .andExpect(jsonPath("$.snapshot.reportingStartUtc").value("2026-01-01T00:00:00Z"))
            .andExpect(jsonPath("$.snapshot.reportingEndUtc").value("2026-04-01T00:00:00Z"))
            .andExpect(jsonPath("$.snapshot.sourceCutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.snapshot.producerReportAtUtc").doesNotExist())
            .andExpect(jsonPath("$.snapshot.freshness").value("UNASSESSED"))
            .andExpect(jsonPath("$.snapshot.eligibleAssets").value(10))
            .andExpect(jsonPath("$.snapshot.affectedAssets").value(3))
            .andExpect(jsonPath("$.snapshot.excludedAssets").value(2))
            .andExpect(jsonPath("$.snapshot.affectedPercent").value(30))
            .andExpect(jsonPath("$.warnings", org.hamcrest.Matchers.hasItems(
                "SYNTHETIC_ONLY", "REPORT_TIME_UNAVAILABLE", "FRESHNESS_UNASSESSED")));

        var stored = snapshots.findById(TENANT, "synthetic-q1").orElseThrow();
        assertEquals(digest, stored.payloadSha256());
        assertEquals(3, stored.metrics().affectedAssets());
        assertNotNull(stored.ingestedAt());
    }

    @Test void duplicateBadPartialAndMissingFilesDoNotExposeMetrics() throws Exception {
        Login login = login(TENANT, "CISO");
        byte[] first = PatchItMetricsParserPositiveTest.fixture();
        upload(PATH, login, first).andExpect(status().isOk());
        rejected(upload(PATH, login, first), 200, "DUPLICATE", "DUPLICATE", 1);
        rejected(upload(PATH, login, change(first, "\"affectedAssets\": 3", "\"affectedAssets\": 4")),
            409, "CONFLICT", "CONFLICT", 0);
        rejected(upload(PATH, login, "{".getBytes(StandardCharsets.UTF_8)),
            400, "INVALID", "INVALID_JSON", 0);
        byte[] concatenated = (new String(first, StandardCharsets.UTF_8) + "{}")
            .getBytes(StandardCharsets.UTF_8);
        rejected(upload(PATH, login, concatenated), 400, "INVALID", "INVALID_JSON", 0);
        rejected(upload(PATH, login, change(first, "\"eligibleAssets\": 10,", "")),
            400, "INVALID", "INVALID_FIELDS", 0);
        rejected(upload(PATH, login, change(PeriodChronologyIntegrationTest.q2(), "2026-07-02", "2026-06-30")),
            400, "INVALID", "INCOMPLETE_CUTOFF", 0);
        rejected(upload(PATH, login, new byte[8193]), 413, "INVALID", "INVALID_SIZE", 0);
        assertEquals(1L, snapshotRows());
        assertEquals(3L, attemptRows());
        assertEquals(3, snapshots.findById(TENANT, "synthetic-q1").orElseThrow().metrics().affectedAssets());
    }

    @Test void zeroEligibleAssetsRemainUnavailable() throws Exception {
        Login login = login(TENANT, "CISO");
        byte[] fixture = PatchItMetricsParserPositiveTest.fixture();
        byte[] zero = change(change(fixture, "\"eligibleAssets\": 10", "\"eligibleAssets\": 0"),
            "\"affectedAssets\": 3", "\"affectedAssets\": 0");
        upload(PATH, login, zero).andExpect(status().isOk())
            .andExpect(jsonPath("$.snapshot.eligibleAssets").value(0))
            .andExpect(jsonPath("$.snapshot.affectedPercent").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$.warnings", org.hamcrest.Matchers.hasItem("ZERO_DENOMINATOR")));
    }

    @Test void membershipAndCsrfAreEnforcedBeforeImport() throws Exception {
        byte[] fixture = PatchItMetricsParserPositiveTest.fixture();
        Login reviewer = login(TENANT, "REVIEWER");
        upload(PATH, reviewer, fixture).andExpect(status().isForbidden());
        Login ciso = login(TENANT, "CISO");
        mvc.perform(post(PATH).session(ciso.session()).contentType(MediaType.APPLICATION_JSON)
            .content(fixture)).andExpect(status().isForbidden());
        UUID otherTenant = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", otherTenant);
        Login otherCiso = login(otherTenant, "CISO");
        upload(PATH, otherCiso, fixture).andExpect(status().isForbidden());
        upload("/api/v1/tenants/" + otherTenant + "/imports", otherCiso, fixture)
            .andExpect(status().isForbidden());
        assertEquals(0L, snapshotRows());
        assertEquals(0L, attemptRows());
    }

    private static void rejected(ResultActions response, int statusCode, String outcome, String warning,
                                 int skipped) throws Exception {
        response.andExpect(status().is(statusCode))
            .andExpect(jsonPath("$.outcome").value(outcome))
            .andExpect(jsonPath("$.accepted").value(0))
            .andExpect(jsonPath("$.skipped").value(skipped))
            .andExpect(jsonPath("$.invalid").value(1 - skipped))
            .andExpect(jsonPath("$.warnings[0]").value(warning))
            .andExpect(jsonPath("$.snapshot").value(org.hamcrest.Matchers.nullValue()));
    }

    private long snapshotRows() {
        return jdbc.queryForObject("SELECT count(*) FROM imported_snapshots WHERE tenant_id = ?",
            Long.class, TENANT);
    }

    private long attemptRows() {
        return jdbc.queryForObject("SELECT count(*) FROM snapshot_import_attempts WHERE tenant_id = ?",
            Long.class, TENANT);
    }

    private static byte[] change(byte[] bytes, String original, String replacement) {
        return new String(bytes, StandardCharsets.UTF_8).replace(original, replacement)
            .getBytes(StandardCharsets.UTF_8);
    }

    private ResultActions upload(String path, Login auth, byte[] content) throws Exception {
        return mvc.perform(post(path).session(auth.session()).header("X-CSRF-TOKEN", auth.csrf())
            .contentType(MediaType.APPLICATION_JSON).content(content));
    }

    private record Login(MockHttpSession session, String csrf) {}

    private Login login(UUID tenant, String role) throws Exception {
        String username = "review_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username,password_hash,enabled) VALUES (?,?,true)",
            username, passwords.encode(PASSWORD));
        jdbc.update("INSERT INTO tenant_memberships(username,tenant_id,role) VALUES (?,?,?)",
            username, tenant, role);
        var token = mvc.perform(get("/api/v1/auth/csrf")).andExpect(status().isOk()).andReturn();
        String csrf = JsonPath.read(token.getResponse().getContentAsString(), "$.token");
        var authenticated = mvc.perform(post("/login")
            .session((MockHttpSession) token.getRequest().getSession(false))
            .header("X-CSRF-TOKEN", csrf).param("username", username).param("password", PASSWORD))
            .andExpect(status().is3xxRedirection()).andReturn();
        var session = (MockHttpSession) authenticated.getRequest().getSession(false);
        var fresh = mvc.perform(get("/api/v1/auth/csrf").session(session))
            .andExpect(status().isOk()).andReturn();
        return new Login(session, JsonPath.read(fresh.getResponse().getContentAsString(), "$.token"));
    }
}
