package io.muzoo.ssc.gaugeit;

import com.jayway.jsonpath.JsonPath;
import io.muzoo.ssc.gaugeit.report.ExecutiveReportHtml;
import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "gaugeit.synthetic.preview.enabled=true",
    "gaugeit.synthetic.report-archive.enabled=true"
})
@Transactional
class ReportArchiveIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired SnapshotImportService importer;
    MockMvc mvc;
    UUID tenant;
    Authentication ciso;
    Authentication reviewer;
    Authentication board;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        tenant = newTenant();
        ciso = member(tenant, "CISO");
        reviewer = member(tenant, "REVIEWER");
        board = member(tenant, "BOARD_VIEWER");
    }

    @Test
    void boardDownloadsTheExactReviewedArtifactAfterAnotherImport() throws Exception {
        byte[] source = fixture(1);
        importer.importSynthetic(source, tenant, "tenant-a");
        Revision revision = stage(1);
        assertEquals(revision, stage(1));
        mvc.perform(get(root()).param("year", "2026").param("quarter", "1").with(authentication(board)))
            .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get(path(revision, "download")).with(authentication(board))).andExpect(status().isNotFound());

        var preview = mvc.perform(get(path(revision, "preview")).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Report-SHA256", revision.sha()))
            .andExpect(content().string(containsString("<dd>3 / 10</dd>")))
            .andExpect(content().string(containsString("<dd>2 / 8</dd>")))
            .andExpect(content().string(containsString("<dd>2026-04-02T00:00:00Z</dd>")))
            .andExpect(content().string(containsString(ExecutiveReportHtml.digest(source))))
            .andReturn().getResponse().getContentAsByteArray();
        assertEquals(revision.sha(), ExecutiveReportHtml.digest(preview));
        review(revision, revision.sha(), reviewer).andExpect(status().isNoContent());
        review(revision, revision.sha(), reviewer).andExpect(status().isNoContent());

        importer.importSynthetic(source, tenant, "tenant-a");
        importer.importSynthetic(fixture(2), tenant, "tenant-a");
        Revision next = stage(2);
        mvc.perform(get(path(next, "preview")).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("1800 seconds (5400 total seconds / 3 resolved tickets)")))
            .andExpect(content().string(containsString("1350 seconds (8100 total seconds / 6 resolved tickets)")))
            .andExpect(content().string(containsString("<dd>2026-07-02T00:00:00Z</dd>")));
        mvc.perform(get(path(next, "download")).with(authentication(board))).andExpect(status().isNotFound());

        mvc.perform(get(root()).param("year", "2026").param("quarter", "1").with(authentication(board)))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].revisionId").value(revision.id().toString()))
            .andExpect(jsonPath("$[0].reviewedAt").isString()).andExpect(jsonPath("$[0].reviewer").doesNotExist());
        mvc.perform(get(path(revision, "download")).with(authentication(board)))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("X-Report-SHA256", revision.sha()))
            .andExpect(header().string("Content-Security-Policy", ExecutiveReportHtml.CONTENT_POLICY))
            .andExpect(header().string("Content-Disposition",
                "attachment; filename=\"gaugeit-2026-Q1-" + revision.id() + ".html\""))
            .andExpect(content().bytes(preview));
        assertEquals(reviewer.getName(), jdbc.queryForObject(
            "SELECT reviewer FROM synthetic_report_reviews WHERE tenant_id = ? AND revision_id = ?",
            String.class, tenant, revision.id()));
        assertEquals("mttr-q1", jdbc.queryForObject(
            "SELECT baseline_snapshot_id FROM synthetic_report_revisions WHERE tenant_id = ? AND revision_id = ?",
            String.class, tenant, next.id()));
    }

    @Test
    void preventsCrossTenantReadsAndRejectsUnexpectedParametersAndContent() throws Exception {
        importer.importSynthetic(fixture(1), tenant, "tenant-a");
        Revision revision = stage(1);
        review(revision, revision.sha(), reviewer).andExpect(status().isNoContent());
        UUID foreign = newTenant();
        var otherBoard = member(foreign, "BOARD_VIEWER");
        mvc.perform(get(path(revision, "download"))).andExpect(status().isUnauthorized());
        mvc.perform(get(path(revision, "download")).with(authentication(otherBoard))).andExpect(status().isForbidden());
        mvc.perform(get(root(foreign) + "/" + revision.id() + "/download").with(authentication(otherBoard)))
            .andExpect(status().isNotFound());
        mvc.perform(get(path(revision, "preview")).with(authentication(board))).andExpect(status().isForbidden());
        mvc.perform(get(path(revision, "download")).param("title", "<b>custom</b>").with(authentication(board)))
            .andExpect(status().isBadRequest());
        mvc.perform(post(root()).with(csrf().asHeader()).with(authentication(ciso))
            .param("year", "2026").param("quarter", "1").param("title", "<b>custom</b>"))
            .andExpect(status().isBadRequest());
        mvc.perform(post(root()).with(csrf().asHeader()).with(authentication(ciso))
            .param("year", "2026").param("quarter", "1").contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post(root()).with(csrf().asHeader()).with(authentication(ciso))
            .param("year", "2026").param("quarter", "1").contentType("application/json").content("x".repeat(1_048_577)))
            .andExpect(status().isPayloadTooLarge());
        mvc.perform(post(root()).with(csrf().asHeader()).with(authentication(ciso))
            .param("year", "2026").param("quarter", "4")).andExpect(status().isUnprocessableContent());
        assertEquals(1, jdbc.queryForObject(
            "SELECT count(*) FROM synthetic_report_revisions WHERE tenant_id = ?", Integer.class, tenant));
    }

    @Test
    void preventsUnreviewedReplacementAndRejectsUnauthorizedReview() throws Exception {
        importer.importSynthetic(fixture(1), tenant, "tenant-a");
        Revision original = stage(1);
        review(original, original.sha(), reviewer).andExpect(status().isNoContent());
        importer.importSynthetic(fixture(2), tenant, "tenant-a");
        Revision candidate = stage(2);

        mvc.perform(post(path(candidate, "review")).param("sha256", candidate.sha())
            .with(authentication(reviewer))).andExpect(status().isForbidden());
        review(candidate, candidate.sha(), ciso).andExpect(status().isForbidden());
        review(candidate, original.sha(), reviewer).andExpect(status().isConflict());
        review(original, original.sha(), member(tenant, "REVIEWER")).andExpect(status().isConflict());
        jdbc.update("UPDATE tenant_memberships SET role = 'REVIEWER' WHERE username = ?", ciso.getName());
        review(candidate, candidate.sha(), principal(ciso.getName(), tenant, "REVIEWER"))
            .andExpect(status().isForbidden());
        mvc.perform(get(path(candidate, "download")).with(authentication(board))).andExpect(status().isNotFound());
        mvc.perform(get(path(original, "download")).with(authentication(board))).andExpect(status().isOk())
            .andExpect(header().string("X-Report-SHA256", original.sha()));
        assertEquals(1, jdbc.queryForObject(
            "SELECT count(*) FROM synthetic_report_reviews WHERE tenant_id = ?", Integer.class, tenant));

        jdbc.update("UPDATE app_users SET enabled = false WHERE username = ?", board.getName());
        mvc.perform(get(path(original, "download")).with(authentication(board))).andExpect(status().isForbidden());
    }

    @Test
    void postgresRefusesToRewriteSavedBytes() throws Exception {
        importer.importSynthetic(fixture(1), tenant, "tenant-a");
        Revision revision = stage(1);
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("""
            UPDATE synthetic_report_revisions SET html_bytes = ? WHERE tenant_id = ? AND revision_id = ?
            """, "changed".getBytes(StandardCharsets.UTF_8), tenant, revision.id()));
    }

    @Test
    void postgresRefusesToDeleteReviewAttribution() throws Exception {
        importer.importSynthetic(fixture(1), tenant, "tenant-a");
        Revision revision = stage(1);
        review(revision, revision.sha(), reviewer).andExpect(status().isNoContent());
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("""
            DELETE FROM synthetic_report_reviews WHERE tenant_id = ? AND revision_id = ?
            """, tenant, revision.id()));
    }

    private static byte[] fixture(int quarter) throws Exception {
        try (var source = ReportArchiveIntegrationTest.class.getResourceAsStream(
                "/fixtures/mttr-provisional-q" + quarter + ".json")) {
            return source.readAllBytes();
        }
    }

    private Revision stage(int quarter) throws Exception {
        String body = mvc.perform(post(root()).param("year", "2026").param("quarter", String.valueOf(quarter))
            .with(authentication(ciso)).with(csrf().asHeader())).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return new Revision(UUID.fromString(JsonPath.read(body, "$.revisionId")), JsonPath.read(body, "$.sha256"));
    }

    private ResultActions review(Revision revision, String sha, Authentication actor) throws Exception {
        return mvc.perform(post(path(revision, "review")).param("sha256", sha)
            .with(csrf().asHeader()).with(authentication(actor)));
    }

    private String root() {
        return root(tenant);
    }

    private static String root(UUID tenant) {
        return "/api/v1/tenants/" + tenant + "/executive-report-revisions";
    }

    private String path(Revision revision, String action) {
        return root() + "/" + revision.id() + "/" + action;
    }

    private UUID newTenant() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", id);
        return id;
    }

    private Authentication member(UUID id, String role) {
        String name = "report_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username, password_hash, enabled) VALUES (?, ?, true)",
            name, "$2a$12$" + "a".repeat(53));
        jdbc.update("INSERT INTO tenant_memberships(username, tenant_id, role) VALUES (?, ?, ?)", name, id, role);
        return principal(name, id, role);
    }

    private static Authentication principal(String name, UUID id, String role) {
        var principal = new TenantPrincipal(name, "", id, role, true);
        return UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities());
    }

    private record Revision(UUID id, String sha) {}
}
