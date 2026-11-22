package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import org.springframework.stereotype.Component;

@Component
final class PeriodValidator {
    private final SnapshotRepository snapshots;

    PeriodValidator(SnapshotRepository snapshots) {
        this.snapshots = snapshots;
    }

    void requireCompleteDisjointPeriod(PostureSnapshot candidate) {
        if (candidate.sourceCutoffUtc().isBefore(candidate.reportingEndUtc())) {
            throw new IllegalArgumentException("INCOMPLETE_CUTOFF");
        }
        if (snapshots.overlapsPeriod(candidate)) {
            throw new IllegalArgumentException("OVERLAPPING_WINDOW");
        }
        if (snapshots.hasCutoffInversion(candidate)) {
            throw new IllegalArgumentException("CUTOFF_REGRESSION");
        }
    }
}
