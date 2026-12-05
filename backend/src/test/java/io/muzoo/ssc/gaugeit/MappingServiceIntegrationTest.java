package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.muzoo.ssc.gaugeit.domain.ControlMapping.ReviewRationale;
import io.muzoo.ssc.gaugeit.domain.ControlMapping.ReviewState;
import io.muzoo.ssc.gaugeit.domain.FrameworkVersion;
import io.muzoo.ssc.gaugeit.service.ControlEvidenceService;
import io.muzoo.ssc.gaugeit.service.ControlEvidenceService.Availability;
import io.muzoo.ssc.gaugeit.service.MappingService;
import io.muzoo.ssc.gaugeit.service.MappingService.MappingException;
import io.muzoo.ssc.gaugeit.service.MappingService.Rejection;
import io.muzoo.ssc.gaugeit.service.SnapshotImportService;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = "gaugeit.synthetic.compliance.enabled=true")
@ActiveProfiles("synthetic-compliance")
@Transactional
class MappingServiceIntegrationTest {
    private static final UUID TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final String REPORT = "/api/v1/tenants/" + TENANT + "/framework-report";
    private static final String SNAPSHOT = "synthetic-q1";
    private static final FrameworkVersion.Key CONTROL = new FrameworkVersion.Key("ISO-27001", "2022", "A.8.8");
    private static final ReviewRationale RATIONALE = ReviewRationale.AGGREGATE_SIGNAL_RELEVANT;
    private static final String TEST_PASSWORD = "local-mapping-test";

    @Autowired JdbcTemplate jdbc;
    @Autowired MappingService mappings;
    @Autowired SnapshotImportService importer;
    @Autowired PasswordEncoder passwords;
    @Autowired WebApplicationContext context;
    @Autowired PlatformTransactionManager transactions;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void reviewerRecordsAdvisoryDecisionWithOriginalSourceAndServerAuditFacts() throws Exception {
        var proposer = member(TENANT, "CISO");
        var reviewer = member(TENANT, "REVIEWER");
        importSnapshot(TENANT);

        var candidate = mappings.propose(proposer, TENANT, SNAPSHOT, CONTROL);
        assertEquals(ReviewState.CANDIDATE, candidate.reviewState());
        assertNull(candidate.review());
        assertEquals(CONTROL, candidate.reference().key());

        var reviewed = mappings.review(reviewer, TENANT, candidate.id(), CONTROL, RATIONALE);
        assertEquals(ReviewState.REVIEWED, reviewed.reviewState());
        assertEquals(candidate.source(), reviewed.source());
        assertEquals(candidate.createdAtUtc(), reviewed.createdAtUtc());
        assertEquals(reviewer.getName(), reviewed.review().actor());
        assertFalse(reviewed.review().reviewedAtUtc().isBefore(reviewed.createdAtUtc()));
        assertEquals(RATIONALE, reviewed.review().rationale());
        assertEquals("SYNTHETIC_AGGREGATE_POSTURE", reviewed.evidenceCategory());
        assertEquals("MAPPING_ONLY_NO_CONTROL_TEST", reviewed.limitations());
        var audit = jdbc.queryForMap("""
            SELECT reviewer_ref, reviewed_at, review_rationale, evidence_category
            FROM synthetic_control_mappings WHERE tenant_id = ? AND mapping_id = ?
            """, TENANT, candidate.id());
        assertEquals(reviewer.getName(), audit.get("reviewer_ref"));
        assertEquals(reviewed.review().reviewedAtUtc(), ((Timestamp) audit.get("reviewed_at")).toInstant());
        assertEquals(RATIONALE.name(), audit.get("review_rationale"));
        assertEquals(reviewed.evidenceCategory(), audit.get("evidence_category"));

        var source = reviewed.source();
        assertEquals(SNAPSHOT, source.snapshotId());
        assertEquals("PatchIt-mock", source.sourceNamespace());
        assertEquals("gaugeit.patchit.provisional.0", source.schemaVersion());
        assertEquals("synthetic-fixture-1", source.producerRevision());
        assertEquals("8532e7725c657ca9259e847f8f46e599c70cb61b32a5a8213eb801deed4998ae", source.digest());
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), source.startUtc());
        assertEquals(Instant.parse("2026-04-01T00:00:00Z"), source.endUtc());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), source.cutoffUtc());
        assertEquals("UTC", source.reportingTimezone());
        assertEquals("distinct-eligible-assets-v0", source.populationMethodId());
        var assessment = ControlEvidenceService.assess(reviewed.reviewState());
        assertEquals(Availability.UNAVAILABLE, assessment.directEvidence());
        assertEquals(Availability.UNAVAILABLE, assessment.exceptions());
        assertEquals(3, source.affectedAssets());
        assertEquals(10, source.eligibleAssets());
        assertEquals(2, source.excludedAssets());
        assertEquals(reviewed, mappings.read(proposer, TENANT, candidate.id()));
        assertEquals(reviewed, mappings.propose(proposer, TENANT, SNAPSHOT, CONTROL));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM synthetic_control_mappings", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM control_mappings", Integer.class));
    }

    @Test
    void authorizedReportShowsBothReviewStatesAndAnUnmappedControl() throws Exception {
        var proposer = member(TENANT, "CISO");
        var reviewer = member(TENANT, "REVIEWER");
        importSnapshot(TENANT);
        var candidate = mappings.propose(proposer, TENANT, SNAPSHOT, CONTROL);
        var reviewed = mappings.review(reviewer, TENANT, candidate.id(), CONTROL, RATIONALE);
        var pci = new FrameworkVersion.Key("PCI-DSS", "4.0.1", "6.3.3");
        mappings.propose(proposer, TENANT, SNAPSHOT, pci);

        mvc.perform(get(REPORT).with(authentication(reviewer)))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.dataStatus").value("SYNTHETIC_ADVISORY"))
            .andExpect(jsonPath("$.controls.length()").value(3))
            .andExpect(jsonPath("$.controls[0].key.frameworkId").value("ISO-27001"))
            .andExpect(jsonPath("$.controls[0].key.edition").value("2022"))
            .andExpect(jsonPath("$.controls[0].key.controlId").value("A.8.8"))
            .andExpect(jsonPath("$.controls[0].key.lookupKey").doesNotHaveJsonPath())
            .andExpect(jsonPath("$.controls[0].mappings[0].reviewState").value("REVIEWED"))
            .andExpect(jsonPath("$.controls[0].mappings[0].reviewedAtUtc").value(reviewed.review().reviewedAtUtc().toString()))
            .andExpect(jsonPath("$.controls[0].mappings[0].actor").doesNotHaveJsonPath())
            .andExpect(jsonPath("$.controls[0].mappings[0].evidence.directEvidence").value("UNAVAILABLE"))
            .andExpect(jsonPath("$.controls[0].mappings[0].evidence.exceptions").value("UNAVAILABLE"))
            .andExpect(jsonPath("$.controls[0].mappings[0].source.startUtc").value("2026-01-01T00:00:00Z"))
            .andExpect(jsonPath("$.controls[0].mappings[0].source.endUtc").value("2026-04-01T00:00:00Z"))
            .andExpect(jsonPath("$.controls[0].mappings[0].source.cutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.controls[0].mappings[0].source.affectedAssets").value(3))
            .andExpect(jsonPath("$.controls[0].mappings[0].source.eligibleAssets").value(10))
            .andExpect(jsonPath("$.controls[0].mappings[0].source.excludedAssets").value(2))
            .andExpect(jsonPath("$.controls[0].mappings[0].source.digest").value(reviewed.source().digest()))
            .andExpect(jsonPath("$.controls[1].key.frameworkId").value("PCI-DSS"))
            .andExpect(jsonPath("$.controls[1].mappings[0].reviewState").value("CANDIDATE"))
            .andExpect(jsonPath("$.controls[1].mappings[0].reviewedAtUtc").hasJsonPath())
            .andExpect(jsonPath("$.controls[1].mappings[0].reviewedAtUtc").isEmpty())
            .andExpect(jsonPath("$.controls[2].key.frameworkId").value("SOC-2"))
            .andExpect(jsonPath("$.controls[2].mappings").isEmpty());
    }

    @Test
    void frameworkReportRejectsUnauthorizedAccessAndRequestsThatCouldHideGaps() throws Exception {
        var proposer = member(TENANT, "CISO");
        var reviewer = member(TENANT, "REVIEWER");
        var viewer = member(TENANT, "BOARD_VIEWER");
        var foreignTenant = UUID.randomUUID();
        var outsider = member(foreignTenant, "REVIEWER");
        importSnapshot(TENANT);
        var candidate = mappings.propose(proposer, TENANT, SNAPSHOT, CONTROL);

        mvc.perform(get(REPORT)).andExpect(status().isUnauthorized());
        mvc.perform(get(REPORT).with(authentication(viewer))).andExpect(status().isForbidden());
        mvc.perform(get(REPORT).with(authentication(outsider))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/tenants/" + foreignTenant + "/framework-report").with(authentication(outsider)))
            .andExpect(status().isForbidden());
        mvc.perform(get(REPORT).with(authentication(reviewer)).param("hideMissing", "true"))
            .andExpect(status().isBadRequest());
        mvc.perform(get(REPORT).with(authentication(reviewer)).param("equivalentFramework", "PCI-DSS"))
            .andExpect(status().isBadRequest());
        mvc.perform(post(REPORT).with(authentication(reviewer)).with(csrf()))
            .andExpect(status().isMethodNotAllowed());

        jdbc.update("UPDATE app_users SET enabled = FALSE WHERE username = ?", proposer.getName());
        mvc.perform(get(REPORT).with(authentication(proposer))).andExpect(status().isForbidden());
        assertEquals(candidate, mappings.read(reviewer, TENANT, candidate.id()));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM synthetic_control_mappings WHERE tenant_id = ?",
            Integer.class, TENANT));
    }

    @Test
    void oversizedFrameworkReportReturnsUnavailableWithoutPartialCoverage() throws Exception {
        var reviewer = member(TENANT, "REVIEWER");
        jdbc.update("""
            INSERT INTO framework_control_references (framework_id, edition, control_id, publisher_url)
            SELECT 'FIXTURE', '1', 'CONTROL-' || n, 'https://example.invalid'
            FROM generate_series(1, 30) n
            """);
        mvc.perform(get(REPORT).with(authentication(reviewer)))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.controls").doesNotHaveJsonPath());
        assertEquals(33, jdbc.queryForObject("SELECT count(*) FROM framework_control_references", Integer.class));
    }

    @Test
    void deniedReviewsAndValidationLeaveStateAndAuditFactsUnchanged() throws Exception {
        var proposer = member(TENANT, "CISO");
        var reviewer = member(TENANT, "REVIEWER");
        var viewer = member(TENANT, "BOARD_VIEWER");
        var outsider = member(UUID.randomUUID(), "REVIEWER");
        importSnapshot(TENANT);
        var candidate = mappings.propose(proposer, TENANT, SNAPSHOT, CONTROL);

        assertStatus(401, () -> mappings.read(null, TENANT, candidate.id()));
        assertStatus(403, () -> mappings.read(viewer, TENANT, candidate.id()));
        assertStatus(403, () -> mappings.review(outsider, TENANT, candidate.id(), CONTROL, RATIONALE));
        assertStatus(403, () -> mappings.review(proposer, TENANT, candidate.id(), CONTROL, RATIONALE));
        assertRejected(Rejection.REVIEW_REQUIRED, () -> mappings.requestValidation(reviewer, TENANT, candidate.id()));
        assertRejected(Rejection.RATIONALE_REQUIRED,
            () -> mappings.review(reviewer, TENANT, candidate.id(), CONTROL, null));
        assertRejected(Rejection.UNKNOWN_REFERENCE, () -> mappings.review(reviewer, TENANT, candidate.id(),
            new FrameworkVersion.Key("ISO-27001", "2013", "A.8.8"), RATIONALE));
        assertRejected(Rejection.MAPPING_NOT_REVIEWABLE, () -> mappings.review(reviewer, TENANT, candidate.id(),
            new FrameworkVersion.Key("PCI-DSS", "4.0.1", "6.3.3"), RATIONALE));

        jdbc.update("UPDATE tenant_memberships SET role='REVIEWER' WHERE username=?", proposer.getName());
        var reauthenticatedProposer = signIn(proposer.getName());
        assertRejected(Rejection.MAPPING_NOT_REVIEWABLE,
            () -> mappings.review(reauthenticatedProposer, TENANT, candidate.id(), CONTROL, RATIONALE));
        assertEquals(candidate, mappings.read(reviewer, TENANT, candidate.id()));

        var reviewed = mappings.review(reviewer, TENANT, candidate.id(), CONTROL, RATIONALE);
        assertRejected(Rejection.DIRECT_CONTROL_TEST_REQUIRED,
            () -> mappings.requestValidation(reviewer, TENANT, candidate.id()));
        assertRejected(Rejection.MAPPING_NOT_REVIEWABLE,
            () -> mappings.review(reauthenticatedProposer, TENANT, candidate.id(), CONTROL, RATIONALE));
        var secondReviewer = member(TENANT, "REVIEWER");
        assertRejected(Rejection.MAPPING_NOT_REVIEWABLE,
            () -> mappings.review(secondReviewer, TENANT, candidate.id(), CONTROL, RATIONALE));
        assertEquals(reviewed, mappings.read(secondReviewer, TENANT, candidate.id()));

        jdbc.update("UPDATE app_users SET enabled = FALSE WHERE username = ?", reviewer.getName());
        assertStatus(403, () -> mappings.requestValidation(reviewer, TENANT, candidate.id()));
        assertStatus(403, () -> mappings.review(reviewer, TENANT, candidate.id(), CONTROL, RATIONALE));
        assertEquals(reviewed, mappings.read(secondReviewer, TENANT, candidate.id()));
    }

    @Test
    void foreignSnapshotAndUnknownControlDoNotCreateCandidates() throws Exception {
        var proposer = member(TENANT, "CISO");
        var otherTenant = UUID.randomUUID();
        member(otherTenant, "CISO");
        importSnapshot(otherTenant);

        assertRejected(Rejection.SNAPSHOT_UNAVAILABLE, () -> mappings.propose(proposer, TENANT, SNAPSHOT, CONTROL));
        assertRejected(Rejection.UNKNOWN_REFERENCE, () -> mappings.propose(proposer, TENANT, SNAPSHOT,
            new FrameworkVersion.Key("ISO-27001", "2022", "A.8.9")));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM synthetic_control_mappings", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM imported_snapshots", Integer.class));
    }

    @Test
    void databaseRejectsUnsupportedStatesWithoutMutatingCandidate() throws Exception {
        var proposer = member(TENANT, "CISO");
        importSnapshot(TENANT);
        var candidate = mappings.propose(proposer, TENANT, SNAPSHOT, CONTROL);
        var savepoint = new TransactionTemplate(transactions);
        savepoint.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);

        for (String forbidden : new String[] { "VALIDATED", "CERTIFIED", "REVIEWED" }) {
            assertThrows(DataIntegrityViolationException.class, () -> savepoint.executeWithoutResult(tx ->
                jdbc.update("UPDATE synthetic_control_mappings SET review_state=? WHERE mapping_id=?",
                    forbidden, candidate.id())));
        }
        assertThrows(DataIntegrityViolationException.class, () -> savepoint.executeWithoutResult(tx ->
            jdbc.update("UPDATE synthetic_control_mappings SET edition='2013' WHERE mapping_id=?", candidate.id())));
        assertEquals(candidate, mappings.read(proposer, TENANT, candidate.id()));
    }

    private static void assertRejected(Rejection reason, Executable operation) {
        assertEquals(reason, assertThrows(MappingException.class, operation).reason());
    }

    private static void assertStatus(int statusCode, Executable operation) {
        assertEquals(statusCode, assertThrows(ResponseStatusException.class, operation).getStatusCode().value());
    }

    private void importSnapshot(UUID tenant) throws IOException {
        try (var bytes = getClass().getResourceAsStream("/fixtures/patchit-provisional-valid.json")) {
            assertNotNull(bytes);
            assertEquals(SnapshotImportService.Outcome.IMPORTED,
                importer.importSynthetic(bytes.readAllBytes(), tenant, "tenant-a").outcome());
        }
    }

    private Authentication member(UUID tenant, String role) throws Exception {
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?) ON CONFLICT DO NOTHING", tenant);
        String username = "mapping_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username, password_hash, enabled) VALUES (?, ?, TRUE)",
            username, passwords.encode(TEST_PASSWORD));
        jdbc.update("INSERT INTO tenant_memberships(username, tenant_id, role) VALUES (?, ?, ?)",
            username, tenant, role);
        return signIn(username);
    }

    private Authentication signIn(String username) throws Exception {
        var result = mvc.perform(post("/login").with(csrf()).param("username", username)
                .param("password", TEST_PASSWORD))
            .andExpect(status().is3xxRedirection()).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        var security = (SecurityContext) session.getAttribute(
            HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertNotNull(security);
        return security.getAuthentication();
    }
}
