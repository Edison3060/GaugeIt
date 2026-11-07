package io.muzoo.ssc.gaugeit;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GaugeItApplicationTest {
    @Test
    void entryPointHasBootConfiguration() {
        assertTrue(GaugeItApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
