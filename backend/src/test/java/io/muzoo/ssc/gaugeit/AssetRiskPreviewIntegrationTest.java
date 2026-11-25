package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@SpringBootTest(properties = "gaugeit.synthetic.asset-risk.enabled=true")
@Transactional
class AssetRiskPreviewIntegrationTest {
    private static final UUID TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final String PATH = "/api/v1/tenants/" + TENANT + "/asset-risk";
    private static final String TEST_PASSWORD = "local-preview-test";
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void activeCisoReadsKnownAggregateWithPeriodAndUnits() throws Exception {
        var session = signIn(TENANT, "CISO").session();
        mvc.perform(get(PATH).session(session))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.status").value("OBSERVED"))
            .andExpect(jsonPath("$.methodId").value("fixture-open-critical-assignment-count-v1"))
            .andExpect(jsonPath("$.populationMethod").value("fixture-complete-distinct-assets-v1"))
            .andExpect(jsonPath("$.period.startUtc").value("2026-01-01T00:00:00Z"))
            .andExpect(jsonPath("$.period.endUtc").value("2026-04-01T00:00:00Z"))
            .andExpect(jsonPath("$.period.cutoffUtc").value("2026-04-02T00:00:00Z"))
            .andExpect(jsonPath("$.groups.length()").value(2))
            .andExpect(jsonPath("$.groups[0].group").value("EDGE"))
            .andExpect(jsonPath("$.groups[0].eligibleAssets").value(3))
            .andExpect(jsonPath("$.groups[0].assignments.critical").value(3))
            .andExpect(jsonPath("$.groups[0].assignments.low").value(0))
            .andExpect(jsonPath("$.groups[0].assignments.unknown").value(1))
            .andExpect(jsonPath("$.groups[1].group").value("INTERNAL"))
            .andExpect(jsonPath("$.groups[1].eligibleAssets").value(3))
            .andExpect(jsonPath("$.groups[1].assignments.critical").value(1))
            .andExpect(jsonPath("$.groups[1].assignments.high").value(2));
    }

    @Test
    void deniesUnauthorizedOrRevokedReadersWithoutChangingSnapshotState() throws Exception {
        Integer snapshotsBefore = jdbc.queryForObject("SELECT count(*) FROM imported_snapshots", Integer.class);
        var reviewer = signIn(TENANT, "REVIEWER");
        var otherTenant = UUID.randomUUID();
        var outsider = signIn(otherTenant, "CISO");
        var ciso = signIn(TENANT, "CISO");

        mvc.perform(get(PATH)).andExpect(status().isUnauthorized());
        mvc.perform(get(PATH).session(reviewer.session())).andExpect(status().isForbidden());
        mvc.perform(get(PATH).session(outsider.session())).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/tenants/" + otherTenant + "/asset-risk").session(outsider.session()))
            .andExpect(status().isForbidden());
        mvc.perform(get(PATH).session(ciso.session()).param("detail", "unused"))
            .andExpect(status().isBadRequest());
        mvc.perform(get(PATH + "/detail").session(ciso.session())).andExpect(status().isNotFound());

        var body = mvc.perform(get(PATH).session(ciso.session())).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        for (String field : new String[] { "tenantId", "stableKey", "selectedAlias", "assetName",
                "ticketId", "criticalRank", "businessExposure", "epss" }) {
            assertFalse(body.contains("\"" + field + "\""), field);
        }
        jdbc.update("DELETE FROM tenant_memberships WHERE username = ?", ciso.username());
        mvc.perform(get(PATH).session(ciso.session())).andExpect(status().isForbidden());
        assertEquals(snapshotsBefore, jdbc.queryForObject("SELECT count(*) FROM imported_snapshots", Integer.class));
    }

    private record Member(String username, MockHttpSession session) {}

    private Member signIn(UUID tenant, String role) throws Exception {
        jdbc.update("INSERT INTO tenant_scopes(tenant_id) VALUES (?) ON CONFLICT DO NOTHING", tenant);
        String username = "preview_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO app_users(username,password_hash,enabled) VALUES (?,?,true)",
            username, passwords.encode(TEST_PASSWORD));
        jdbc.update("INSERT INTO tenant_memberships(username,tenant_id,role) VALUES (?,?,?)", username, tenant, role);
        var result = mvc.perform(post("/login").with(csrf()).param("username", username)
                .param("password", TEST_PASSWORD))
            .andExpect(status().is3xxRedirection()).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        return new Member(username, session);
    }
}
