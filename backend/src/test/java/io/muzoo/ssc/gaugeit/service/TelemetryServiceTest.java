package io.muzoo.ssc.gaugeit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class TelemetryServiceTest {
    @Test
    void registersOnlyFixedOutcomeTagsAndRecordsEachDuration() {
        var registry = new SimpleMeterRegistry();
        try {
            var telemetry = new TelemetryService(registry);
            for (var outcome : TelemetryService.Outcome.values()) {
                telemetry.finishTrendRead(telemetry.startTrendRead(), outcome);
            }

            var timers = registry.find("gaugeit.trend.read").timers();
            assertEquals(4, timers.size());
            Set<String> outcomes = timers.stream().map(Meter::getId).map(id -> {
                assertEquals(Set.of("outcome"), id.getTags().stream().map(Tag::getKey).collect(Collectors.toSet()));
                return id.getTag("outcome");
            }).collect(Collectors.toSet());
            assertEquals(Set.of("ok", "candidate_limit", "timeout", "failed"), outcomes);
            timers.forEach(timer -> assertEquals(1L, timer.count()));
        } finally {
            registry.close();
        }
    }
}
