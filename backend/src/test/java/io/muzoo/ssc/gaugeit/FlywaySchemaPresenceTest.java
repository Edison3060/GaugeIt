package io.muzoo.ssc.gaugeit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class FlywaySchemaPresenceTest {
    @Autowired
    JdbcTemplate jdbc;

    @Test
    void newDatabaseReceivesV1WithNoRealProducerData() {
        assertNotNull(jdbc.queryForObject("SELECT to_regclass('public.tenant_scopes')", String.class));
        assertNotNull(jdbc.queryForObject("SELECT to_regclass('public.imported_snapshots')", String.class));
        assertNotNull(jdbc.queryForObject("SELECT to_regclass('public.control_mappings')", String.class));
        assertEquals(1, jdbc.queryForObject(
            "SELECT count(*) FROM flyway_schema_history WHERE version = '1' AND success = true",
            Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM imported_snapshots", Integer.class));
    }
}
