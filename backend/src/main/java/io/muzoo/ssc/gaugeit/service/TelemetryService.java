package io.muzoo.ssc.gaugeit.service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TelemetryService {
    enum Outcome { OK, CANDIDATE_LIMIT, TIMEOUT, FAILED }

    private static final Logger LOGGER = LoggerFactory.getLogger(TelemetryService.class);
    private final MeterRegistry registry;
    private final Map<Outcome, Timer> trendReadTimers = new EnumMap<>(Outcome.class);

    public TelemetryService(MeterRegistry registry) {
        this.registry = registry;
        for (var outcome : Outcome.values()) {
            trendReadTimers.put(outcome, Timer.builder("gaugeit.trend.read")
                .tag("outcome", outcome.name().toLowerCase(Locale.ROOT)).register(registry));
        }
    }

    Timer.Sample startTrendRead() {
        return Timer.start(registry);
    }

    void finishTrendRead(Timer.Sample sample, Outcome outcome) {
        sample.stop(trendReadTimers.get(outcome));
        if (outcome == Outcome.TIMEOUT || outcome == Outcome.FAILED) {
            LOGGER.warn("Trend read unavailable ({})", outcome.name());
        }
    }
}
