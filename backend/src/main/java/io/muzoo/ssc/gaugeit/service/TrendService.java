package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.stereotype.Service;

@Service
public class TrendService {
    public static final String SOURCE = "PatchIt-mock";
    private static final int MAX_CANDIDATES = 99;

    public enum Cadence {
        MONTHLY(1), QUARTERLY(3);

        private final int months;

        Cadence(int months) {
            this.months = months;
        }
    }

    public enum Status {
        OBSERVED, MISSING_WINDOW, UNALIGNED_WINDOW, OVERLAPPING_WINDOWS,
        INCOMPLETE_CUTOFF, CUTOFF_REGRESSION, CANDIDATE_LIMIT
    }

    public record Bucket(Instant startUtc, Instant endUtc, Status status, PostureSnapshot snapshot) {}

    public static final class ReadUnavailableException extends RuntimeException {}

    private final SnapshotRepository snapshots;
    private final TelemetryService telemetry;

    public TrendService(SnapshotRepository snapshots, TelemetryService telemetry) {
        this.snapshots = snapshots;
        this.telemetry = telemetry;
    }

    public List<Bucket> read(UUID tenantId, int year, Cadence cadence) {
        if (year < 1 || year > 9998) {
            throw new IllegalArgumentException("INVALID_TREND_YEAR");
        }
        var sample = telemetry.startTrendRead();
        var outcome = TelemetryService.Outcome.FAILED;
        try {
            LocalDate first = LocalDate.of(year, 1, 1);
            LocalDate nextYear = first.plusYears(1);
            List<PostureSnapshot> rows = snapshots.findTrendCandidates(
                tenantId, SOURCE, utc(first), utc(nextYear), MAX_CANDIDATES + 1);
            boolean overLimit = rows.size() > MAX_CANDIDATES;
            var buckets = new ArrayList<Bucket>();
            for (LocalDate date = first; date.isBefore(nextYear); date = date.plusMonths(cadence.months)) {
                Instant start = utc(date);
                Instant end = utc(date.plusMonths(cadence.months));
                buckets.add(overLimit ? gap(start, end, Status.CANDIDATE_LIMIT) : bucket(start, end, rows));
            }
            outcome = overLimit ? TelemetryService.Outcome.CANDIDATE_LIMIT : TelemetryService.Outcome.OK;
            return List.copyOf(buckets);
        } catch (DataAccessException failure) {
            if (failure instanceof QueryTimeoutException
                    || failure.getMostSpecificCause() instanceof SQLException sql
                        && "57014".equals(sql.getSQLState())) {
                outcome = TelemetryService.Outcome.TIMEOUT;
            }
            throw new ReadUnavailableException();
        } finally {
            telemetry.finishTrendRead(sample, outcome);
        }
    }

    private static Bucket bucket(Instant start, Instant end, List<PostureSnapshot> rows) {
        var overlaps = rows.stream()
            .filter(row -> row.reportingStartUtc().isBefore(end) && row.reportingEndUtc().isAfter(start))
            .toList();
        if (overlaps.isEmpty()) return gap(start, end, Status.MISSING_WINDOW);
        if (overlaps.size() > 1) return gap(start, end, Status.OVERLAPPING_WINDOWS);

        PostureSnapshot row = overlaps.getFirst();
        if (!row.reportingStartUtc().equals(start) || !row.reportingEndUtc().equals(end)) {
            return gap(start, end, Status.UNALIGNED_WINDOW);
        }
        if (row.sourceCutoffUtc().isBefore(end)) return gap(start, end, Status.INCOMPLETE_CUTOFF);
        boolean cutoffRegression = rows.stream()
            .filter(earlier -> !earlier.reportingEndUtc().isAfter(start)
                && !earlier.sourceCutoffUtc().isBefore(earlier.reportingEndUtc()))
            .anyMatch(earlier -> earlier.sourceCutoffUtc().isAfter(row.sourceCutoffUtc()));
        if (cutoffRegression) return gap(start, end, Status.CUTOFF_REGRESSION);

        return new Bucket(start, end, Status.OBSERVED, row);
    }

    private static Bucket gap(Instant start, Instant end, Status status) {
        return new Bucket(start, end, status, null);
    }

    private static Instant utc(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
