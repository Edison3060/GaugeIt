package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "gaugeit.synthetic.preview.enabled=true")
class TenantPreviewIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired SnapshotRepository repository;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private UUID tenant() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", id);
        return id;
    }

    private String user(UUID tenant, String role) {
        String name = "tenant_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username,password_hash,enabled) VALUES (?,?,true)",
            name, passwords.encode("isolated-test-password"));
        jdbc.update("INSERT INTO tenant_memberships(username,tenant_id,role) VALUES (?,?,?)",
            name, tenant, role);
        return name;
    }

    private MockHttpSession login(String username) throws Exception {
        var response = mvc.perform(post("/login").with(csrf())
            .param("username", username).param("password", "isolated-test-password"))
            .andExpect(status().is3xxRedirection()).andReturn();
        MockHttpSession session = (MockHttpSession) response.getRequest().getSession(false);
        assertNotNull(session);
        return session;
    }

    private void snapshot(UUID tenant, String id, long eligible, long affected, long excluded) {
        repository.insert(new PostureSnapshot(tenant, id, "PatchIt-mock",
            PostureSnapshot.PROVISIONAL_VERSION, "synthetic-revision", "a".repeat(64),
            Instant.parse("2026-01-01T00:00:00Z"),
            Instant.parse("2026-04-01T00:00:00Z"),
            Instant.parse("2026-04-02T00:00:00Z"),
            "UTC", new MetricValue(MetricValue.PROVISIONAL_METHOD,
                eligible, affected, excluded), null));
    }

    private UUID reviewed(UUID tenant, String snapshotId) {
        UUID mapping = UUID.randomUUID();
        jdbc.update("""
            INSERT INTO control_mappings(mapping_id,tenant_id,snapshot_id,
              framework_id,framework_version,control_id,
              review_state,reviewer_ref,reviewed_at,limitations)
            VALUES (?,?,?,?,?,?, 'REVIEWED','synthetic-reviewer',now(),'test only, NOT certified')
            """, mapping, tenant, snapshotId, "EXAMPLE", "draft-0", "TEST-1");
        return mapping;
    }

    @Test @Transactional
    void reviewerSeesOnlyOwnSyntheticSnapshotAndMappingState() throws Exception {
        UUID a = tenant(), b = tenant();
        snapshot(a, "shared-q1", 10, 3, 2);
        snapshot(b, "shared-q1", 12, 6, 1);
        UUID ownMapping = reviewed(a, "shared-q1");
        reviewed(b, "shared-q1");
        MockHttpSession session = login(user(a, "REVIEWER"));
        mvc.perform(get("/api/v1/tenants/" + a + "/snapshots").session(session)
                .header("X-Tenant-ID", b.toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].snapshotId").value("shared-q1"))
            .andExpect(jsonPath("$[0].eligibleAssets").value(10))
            .andExpect(jsonPath("$[0].affectedAssets").value(3))
            .andExpect(jsonPath("$[0].excludedAssets").value(2))
            .andExpect(jsonPath("$[0].affectedPercent").value(30))
            .andExpect(jsonPath("$[0].reportingStartUtc").value("2026-01-01T00:00:00Z"))
            .andExpect(jsonPath("$[0].reportingEndUtc").value("2026-04-01T00:00:00Z"))
            .andExpect(jsonPath("$[0].sourceCutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$[0].reportingTimezone").value("UTC"))
            .andExpect(jsonPath("$[0].sourceSchemaVersion")
                .value("gaugeit.patchit.provisional.0"))
            .andExpect(jsonPath("$[0].dataStatus").value("SYNTHETIC_NOT_APPROVED"));
        mvc.perform(get("/api/v1/tenants/" + a + "/mappings").session(session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].mappingId").value(ownMapping.toString()))
            .andExpect(jsonPath("$[0].reviewState").value("REVIEWED"))
            .andExpect(jsonPath("$[0].assurance").value("NOT_CERTIFIED"));
    }

    @Test @Transactional
    void zeroDenominatorIsNullAndBoardViewerCannotViewMappings() throws Exception {
        UUID a = tenant();
        snapshot(a, "zero-denominator", 0, 0, 0);
        MockHttpSession session = login(user(a, "BOARD_VIEWER"));
        mvc.perform(get("/api/v1/tenants/" + a + "/snapshots").session(session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].eligibleAssets").value(0))
            .andExpect(jsonPath("$[0].affectedPercent").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$[0].dataStatus").value("SYNTHETIC_NOT_APPROVED"));
        mvc.perform(get("/api/v1/tenants/" + a + "/mappings").session(session))
            .andExpect(status().isForbidden());
    }
}
