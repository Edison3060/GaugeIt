package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class FreshnessService {
    private static final long STALE_AFTER_SECONDS = Duration.ofDays(90).toSeconds();

    public enum Status { WITHIN_THRESHOLD, STALE, NO_OBSERVATION, MISSING_IMPORT_TIME, INVALID_TIME_ORDER }

    public record Assessment(Status status, Instant asOfUtc, Instant sourceCutoffUtc, Instant importedAtUtc,
                             Long sourceAgeSeconds, Long importAgeSeconds, long staleAfterSeconds) {}

    private final Clock clock;

    public FreshnessService(Clock clock) {
        this.clock = clock;
    }

    public Assessment assess(PostureSnapshot latest) {
        Instant now = clock.instant();
        if (latest == null) return unavailable(Status.NO_OBSERVATION, now, null, null);
        Instant cutoff = latest.sourceCutoffUtc();
        Instant imported = latest.ingestedAt();
        if (imported == null) return unavailable(Status.MISSING_IMPORT_TIME, now, cutoff, null);
        if (cutoff.isAfter(imported) || imported.isAfter(now)) {
            return unavailable(Status.INVALID_TIME_ORDER, now, cutoff, imported);
        }

        long sourceAge = Duration.between(cutoff, now).toSeconds();
        long importAge = Duration.between(imported, now).toSeconds();
        Status status = sourceAge >= STALE_AFTER_SECONDS ? Status.STALE : Status.WITHIN_THRESHOLD;
        return new Assessment(status, now, cutoff, imported, sourceAge, importAge, STALE_AFTER_SECONDS);
    }

    private static Assessment unavailable(Status status, Instant now, Instant cutoff, Instant imported) {
        return new Assessment(status, now, cutoff, imported, null, null, STALE_AFTER_SECONDS);
    }
}
