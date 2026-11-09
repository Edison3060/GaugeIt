package io.muzoo.ssc.gaugeit;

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

@SpringBootTest
class SessionAuthenticationIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private String member(UUID tenant, String role, boolean enabled) {
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?)", tenant);
        String username = "test_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username,password_hash,enabled) VALUES (?,?,?)",
            username, passwords.encode("local-synthetic-password"), enabled);
        jdbc.update("INSERT INTO tenant_memberships(username,tenant_id,role) VALUES (?,?,?)",
            username, tenant, role);
        return username;
    }

    @Test @Transactional
    void memberSignsInSeesOnlyServerDerivedIdentityAndLogsOut() throws Exception {
        UUID tenant = UUID.randomUUID();
        String username = member(tenant, "CISO", true);
        var result = mvc.perform(post("/login").with(csrf())
                .param("username", username).param("password", "local-synthetic-password"))
            .andExpect(status().is3xxRedirection()).andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session, "Authentication must create a server session");
        mvc.perform(get("/api/v1/auth/session").session(session)
                .header("X-Tenant-ID", UUID.randomUUID().toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value(username))
            .andExpect(jsonPath("$.tenantId").value(tenant.toString()))
            .andExpect(jsonPath("$.role").value("CISO"))
            .andExpect(jsonPath("$.source").value("SERVER_SESSION"))
            .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(post("/logout").session(session).with(csrf()))
            .andExpect(status().is3xxRedirection());
        assertTrue(session.isInvalid(), "logout must revoke existing session");
        mvc.perform(get("/api/v1/auth/session"))
            .andExpect(status().isUnauthorized());
    }

    @Test @Transactional
    void disabledMembershipNeverCreatesAuthenticatedSession() throws Exception {
        String username = member(UUID.randomUUID(), "BOARD_VIEWER", false);
        mvc.perform(post("/login").with(csrf())
                .param("username", username).param("password", "local-synthetic-password"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error"));
        mvc.perform(get("/api/v1/auth/session")).andExpect(status().isUnauthorized());
    }
}
