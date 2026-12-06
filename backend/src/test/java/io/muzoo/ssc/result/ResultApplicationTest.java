package io.muzoo.ssc.result;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultApplicationTest {
    @Test
    void entryPointHasBootConfiguration() {
        assertTrue(ResultApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
