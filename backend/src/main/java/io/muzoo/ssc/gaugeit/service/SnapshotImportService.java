package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.ingest.PatchItMetricsParser;
import io.muzoo.ssc.gaugeit.repository.ImportJournalRepository;
import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Internal, offline, synthetic-only; no HTTP route or real producer authority. */
@Service
public class SnapshotImportService {
    public enum Outcome { IMPORTED, DUPLICATE, CONFLICT }
    public record Result(Outcome outcome, String snapshotId, String sourceDigest) { }

    private final PatchItMetricsParser parser;
    private final SnapshotRepository snapshots;
    private final ImportJournalRepository journal;
    private final PeriodValidator periods;

    public SnapshotImportService(PatchItMetricsParser parser, SnapshotRepository snapshots,
                                 ImportJournalRepository journal, PeriodValidator periods) {
        this.parser = Objects.requireNonNull(parser);
        this.snapshots = Objects.requireNonNull(snapshots);
        this.journal = Objects.requireNonNull(journal);
        this.periods = Objects.requireNonNull(periods);
    }

    @Transactional
    public Result importSynthetic(byte[] originalBytes, UUID localTenantId,
                                  String provisionedSourceTenant) {
        var parsed = parser.parse(originalBytes, localTenantId, provisionedSourceTenant);
        var candidate = parsed.snapshot();
        journal.lockTenant(localTenantId);
        var previous = snapshots.findById(localTenantId, candidate.snapshotId());
        final Outcome outcome;
        if (previous.isPresent()) {
            var existing = previous.orElseThrow();
            outcome = existing.sourceNamespace().equals(candidate.sourceNamespace())
                && existing.payloadSha256().equals(candidate.payloadSha256())
                ? Outcome.DUPLICATE : Outcome.CONFLICT;
        } else {
            periods.requireCompleteDisjointPeriod(candidate);
            snapshots.insert(candidate);
            outcome = Outcome.IMPORTED;
        }
        journal.record(localTenantId, candidate.sourceNamespace(), candidate.snapshotId(),
            candidate.payloadSha256(), outcome.name());
        return new Result(outcome, candidate.snapshotId(), candidate.payloadSha256());
    }

    @Transactional
    public Result importPatchItExport(byte[] originalBytes, UUID localTenantId) {
        var parsed = parser.parsePatchItExport(originalBytes, localTenantId);
        var candidate = parsed.snapshot();
        journal.lockTenant(localTenantId);
        var previous = snapshots.findById(localTenantId, candidate.snapshotId());
        final Outcome outcome;
        if (previous.isPresent()) {
            var existing = previous.orElseThrow();
            outcome = existing.sourceNamespace().equals(candidate.sourceNamespace())
                && existing.payloadSha256().equals(candidate.payloadSha256())
                ? Outcome.DUPLICATE : Outcome.CONFLICT;
        } else {
            var sev = parsed.severity();
            snapshots.insertPatchItExport(candidate,
                sev.critical(), sev.high(), sev.medium(), sev.low(), sev.info(),
                parsed.riskAccepted(), parsed.reopenedInPeriod());
            outcome = Outcome.IMPORTED;
        }
        journal.record(localTenantId, candidate.sourceNamespace(), candidate.snapshotId(),
            candidate.payloadSha256(), outcome.name());
        return new Result(outcome, candidate.snapshotId(), candidate.payloadSha256());
    }
}
