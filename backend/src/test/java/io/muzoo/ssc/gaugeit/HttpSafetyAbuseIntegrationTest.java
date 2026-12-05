package io.muzoo.ssc.gaugeit;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "gaugeit.synthetic.preview.enabled=true")
@Import(HttpSafetyAbuseIntegrationTest.LargeBodyFixture.class)
class HttpSafetyAbuseIntegrationTest {
    @TestConfiguration
    static class LargeBodyFixture {
        @Bean LargeBodyController largeBodyController() { return new LargeBodyController(); }
    }

    @RestController
    static class LargeBodyController {
        @GetMapping(path = "/api/v1/tenants/test-body-overflow", produces = MediaType.TEXT_PLAIN_VALUE)
        String oversizedSyntheticOutput() { return "x".repeat(70_000); }
    }

    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private String provision(UUID tenant) {
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        String name = "abuse_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username,password_hash,enabled) VALUES (?,?,true)",
            name, passwords.encode("synthetic-only-password"));
        jdbc.update("INSERT INTO tenant_memberships(username,tenant_id,role) VALUES (?,?,'CISO')",
            name, tenant);
        return name;
    }

    private MockHttpSession login(String username) throws Exception {
        var r = mvc.perform(post("/login").with(csrf())
            .param("username", username).param("password", "synthetic-only-password"))
            .andExpect(status().is3xxRedirection()).andReturn();
        MockHttpSession s = (MockHttpSession) r.getRequest().getSession(false);
        assertNotNull(s);
        return s;
    }

    @Test @Transactional
    void csrfMissingOrIncorrectNeverLogsInOrRevokesExistingSession() throws Exception {
        String username = provision(UUID.randomUUID());
        mvc.perform(post("/login").param("username", username)
            .param("password", "synthetic-only-password"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/login").with(csrf().useInvalidToken())
            .param("username", username).param("password", "synthetic-only-password"))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/auth/session")).andExpect(status().isUnauthorized());
        MockHttpSession session = login(username);
        mvc.perform(post("/logout").session(session)).andExpect(status().isForbidden());
        assertFalse(session.isInvalid(), "Rejected logout cannot revoke user session");
        mvc.perform(get("/api/v1/auth/session").session(session)).andExpect(status().isOk());
    }

    @Test @Transactional
    void oversizedRequestAndDisabledImportNeverChangeSnapshotRows() throws Exception {
        UUID tenant = UUID.randomUUID();
        MockHttpSession session = login(provision(tenant));
        int before = jdbc.queryForObject("SELECT count(*) FROM imported_snapshots", Integer.class);
        mvc.perform(post("/api/v1/tenants/" + tenant + "/imports")
                .session(session).contentType(MediaType.APPLICATION_OCTET_STREAM)
                .content(new byte[1_048_577]))
            .andExpect(status().isPayloadTooLarge())
            .andExpect(jsonPath("$.error.code").value("REQUEST_TOO_LARGE"));
        mvc.perform(post("/api/v1/tenants/" + tenant + "/imports")
                .session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isNotFound());
        assertEquals(before, jdbc.queryForObject(
            "SELECT count(*) FROM imported_snapshots", Integer.class));
    }

    @Test @Transactional
    void sixtyAuthenticatedTenantReadsThen429WithRetryAfterAndNoMutation() throws Exception {
        UUID tenant = UUID.randomUUID();
        MockHttpSession session = login(provision(tenant));
        for (int i = 0; i < 60; i++) {
            mvc.perform(get("/api/v1/tenants/" + tenant + "/snapshots?limit=1")
                    .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        }
        var flood = mvc.perform(get("/api/v1/tenants/" + tenant + "/snapshots?limit=1")
                .session(session))
            .andExpect(status().isTooManyRequests())
            .andExpect(header().string("Retry-After", "60"))
            .andExpect(jsonPath("$.error.code").value("RATE_LIMITED"))
            .andReturn();
        assertTrue(flood.getResponse().getContentAsByteArray().length < 256);
        assertEquals(0, jdbc.queryForObject(
            "SELECT count(*) FROM imported_snapshots WHERE tenant_id=?", Integer.class, tenant));
    }

    @Test @Transactional
    void oversizedTestOnlyResponseIsReplacedBeforeAnyBodyCanEscape() throws Exception {
        MockHttpSession session = login(provision(UUID.randomUUID()));
        var response = mvc.perform(get("/api/v1/tenants/test-body-overflow").session(session))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.error.code").value("RESULT_TOO_LARGE"))
            .andReturn();
        String body = response.getResponse().getContentAsString();
        assertTrue(body.length() < 256);
        assertFalse(body.contains("xxxxx"), "Original oversized body must not be sent");
    }
}
