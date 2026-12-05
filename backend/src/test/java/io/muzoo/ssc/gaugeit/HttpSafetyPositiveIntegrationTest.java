package io.muzoo.ssc.gaugeit;

import com.jayway.jsonpath.JsonPath;
import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import io.muzoo.ssc.gaugeit.web.SnapshotImportController;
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
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "gaugeit.synthetic.preview.enabled=true")
class HttpSafetyPositiveIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired SnapshotRepository snapshots;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test void syntheticImportIsUnavailableUnderDefaultImportConfiguration() {
        assertTrue(context.getBeansOfType(SnapshotImportController.class).isEmpty());
    }

    private String provision(UUID tenant) {
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        String name = "http_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username,password_hash,enabled) VALUES (?,?,true)",
            name, passwords.encode("synthetic-http-only"));
        jdbc.update("INSERT INTO tenant_memberships(username,tenant_id,role) VALUES (?,?,'REVIEWER')",
            name, tenant);
        return name;
    }

    @Test @Transactional
    void realCsrfBootstrapAllowsAuthorizedSyntheticReadAndFreshLogout() throws Exception {
        UUID tenant = UUID.randomUUID();
        String username = provision(tenant);
        snapshots.insert(new PostureSnapshot(tenant, "csrf-q1", "PatchIt-mock",
            PostureSnapshot.PROVISIONAL_VERSION, "synthetic-revision", "a".repeat(64),
            Instant.parse("2026-01-01T00:00:00Z"),
            Instant.parse("2026-04-01T00:00:00Z"),
            Instant.parse("2026-04-02T00:00:00Z"),
            "UTC", new MetricValue(MetricValue.PROVISIONAL_METHOD, 10, 3, 2), null));

        var tokenResponse = mvc.perform(get("/api/v1/auth/csrf"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.headerName").value("X-CSRF-TOKEN"))
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
            .andReturn();
        String csrf = JsonPath.read(tokenResponse.getResponse().getContentAsString(), "$.token");
        assertTrue(csrf.length() >= 16);
        MockHttpSession session = (MockHttpSession) tokenResponse.getRequest().getSession(false);
        assertNotNull(session, "CSRF token is bound to server session");
        var login = mvc.perform(post("/login").session(session)
                .header("X-CSRF-TOKEN", csrf)
                .param("username", username).param("password", "synthetic-http-only"))
            .andExpect(status().is3xxRedirection()).andReturn();
        MockHttpSession authenticated = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(authenticated);
        mvc.perform(get("/api/v1/auth/session").session(authenticated))
            .andExpect(status().isOk()).andExpect(jsonPath("$.tenantId").value(tenant.toString()))
            .andExpect(jsonPath("$.role").value("REVIEWER"));
        mvc.perform(get("/api/v1/tenants/" + tenant + "/snapshots?limit=20&offset=0")
                .session(authenticated))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].eligibleAssets").value(10))
            .andExpect(jsonPath("$[0].affectedAssets").value(3))
            .andExpect(jsonPath("$[0].excludedAssets").value(2))
            .andExpect(jsonPath("$[0].affectedPercent").value(30))
            .andExpect(jsonPath("$[0].reportingStartUtc").value("2026-01-01T00:00:00Z"))
            .andExpect(jsonPath("$[0].sourceCutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$[0].dataStatus").value("SYNTHETIC_NOT_APPROVED"));

        mvc.perform(get("/api/v1/tenants/" + tenant + "/executive-report-revisions")
                .param("year", "2026").param("quarter", "1").session(authenticated))
            .andExpect(status().isForbidden());

        // Authentication rotates CSRF state; a current token is required to revoke it.
        var fresh = mvc.perform(get("/api/v1/auth/csrf").session(authenticated))
            .andExpect(status().isOk()).andReturn();
        String refreshed = JsonPath.read(fresh.getResponse().getContentAsString(), "$.token");
        mvc.perform(post("/logout").session(authenticated)
                .header("X-CSRF-TOKEN", refreshed))
            .andExpect(status().is3xxRedirection());
        assertTrue(authenticated.isInvalid());
        mvc.perform(get("/api/v1/auth/session"))
            .andExpect(status().isUnauthorized());
    }
}
