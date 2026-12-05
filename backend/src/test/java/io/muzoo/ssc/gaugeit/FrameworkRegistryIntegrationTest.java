package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.muzoo.ssc.gaugeit.domain.FrameworkVersion;
import io.muzoo.ssc.gaugeit.service.FrameworkRegistry;
import io.muzoo.ssc.gaugeit.web.FrameworkReportController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class FrameworkRegistryIntegrationTest {
    @Autowired FrameworkRegistry registry;
    @Autowired JdbcTemplate jdbc;
    @Autowired ApplicationContext context;

    @Test
    void frameworkReportIsAbsentByDefault() {
        assertTrue(context.getBeansOfType(FrameworkReportController.class).isEmpty());
    }

    @Test
    void readsThreePinnedReferencesAndPublisherPointersFromPostgres() {
        assertReference("ISO-27001", "2022", "A.8.8", "www.iso.org");
        assertReference("SOC-2", "2017-TSC-2022-POF", "CC7.1", "www.aicpa-cima.com");
        assertReference("PCI-DSS", "4.0.1", "6.3.3", "www.pcisecuritystandards.org");
    }

    @Test
    void unknownOrMalformedKeysNeverSelectAnotherEditionOrChangeCatalog() {
        int count = jdbc.queryForObject("SELECT count(*) FROM framework_control_references", Integer.class);
        assertTrue(registry.find(null).isEmpty());
        var keys = List.of(
            new FrameworkVersion.Key("ISO-27001", "2013", "A.8.8"),
            new FrameworkVersion.Key("ISO-27001", "2022", "A.8"),
            new FrameworkVersion.Key("ISO-27001", "2022", "CC7.1"),
            new FrameworkVersion.Key("PCI-DSS", "4.0", "6.3.3"),
            new FrameworkVersion.Key("PCI-DSS", "4.0.1", "6.3.3 "),
            new FrameworkVersion.Key("SOC-2", null, "CC7.1"),
            new FrameworkVersion.Key("iso-27001", "2022", "A.8.8"),
            new FrameworkVersion.Key("ISO-27001", "2022", "A.8.8" + (char) 0),
            new FrameworkVersion.Key("ISO-27001", "2022", "A".repeat(25)));
        for (var key : keys) {
            assertTrue(registry.find(key).isEmpty(), () -> "unexpected lookup for " + key);
        }
        assertEquals(count, jdbc.queryForObject("SELECT count(*) FROM framework_control_references", Integer.class));
    }

    private void assertReference(String framework, String edition, String controlId, String host) {
        var key = new FrameworkVersion.Key(framework, edition, controlId);
        var result = registry.find(key).orElseThrow();
        assertEquals(key, result.key());
        assertEquals("https", result.publisherUrl().getScheme());
        assertEquals(host, result.publisherUrl().getHost());
        assertEquals("REFERENCE_METADATA_ONLY", result.usage());
    }
}
