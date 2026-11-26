package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.muzoo.ssc.gaugeit.domain.FrameworkVersion;
import io.muzoo.ssc.gaugeit.service.FrameworkRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FrameworkRegistryIntegrationTest {
    @Autowired FrameworkRegistry registry;

    @Test
    void readsThreePinnedReferencesAndPublisherPointersFromPostgres() {
        assertReference("ISO-27001", "2022", "A.8.8", "www.iso.org");
        assertReference("SOC-2", "2017-TSC-2022-POF", "CC7.1", "www.aicpa-cima.com");
        assertReference("PCI-DSS", "4.0.1", "6.3.3", "www.pcisecuritystandards.org");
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
