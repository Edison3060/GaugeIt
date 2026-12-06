package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.ingest.PatchItMetricsParser;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PatchItExportParserTest {
    @Test
    void parsesRealPatchItPostureExportV0() {
        String payload = """
                {
                  "denominator": { "eligibleAssets": 5, "eligibleTickets": 3 },
                  "exclusions": { "outOfCohortTickets": 0, "retiredAssets": 1, "unboundTickets": 0, "unenrolledAssets": 0 },
                  "methodology": "patchit-posture-metrics/0",
                  "period": { "endExclusiveUtc": "2027-01-01T00:00:00Z", "startUtc": "2026-12-01T00:00:00Z" },
                  "provenance": { "assurance": "UNSIGNED_PREVIEW", "freshness": "CUTOFF_SNAPSHOT", "sourceApp": "PatchIt" },
                  "schemaVersion": "patchit-posture-export/0",
                  "snapshotId": "sha256-0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                  "sourceCutoffUtc": "2026-12-06T09:15:00Z",
                  "summary": {
                    "exposedAssetsAtCutoff": 2,
                    "meanVerifiedRemediationSeconds": 3600,
                    "observedSlaBreachesInPeriod": 1,
                    "openBySeverity": { "CRITICAL": 1, "HIGH": 1, "INFO": 0, "LOW": 0, "MEDIUM": 0 },
                    "openTicketsAtCutoff": 2,
                    "reopenedInPeriod": 0,
                    "riskAcceptedAtCutoff": 0,
                    "unknownDueAtCutoff": 0,
                    "unverifiedResolvedAtCutoff": 0,
                    "verifiedClosedInPeriod": 1
                  },
                  "tenantId": "11111111-1111-4111-8111-111111111111"
                }
                """;
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        PatchItMetricsParser parser = new PatchItMetricsParser();
        assertTrue(parser.isPatchItExport(bytes));
        var parsed = parser.parsePatchItExport(bytes, UUID.randomUUID());
        assertEquals(PostureSnapshot.PATCHIT_EXPORT_VERSION, parsed.snapshot().sourceSchemaVersion());
        assertEquals("PatchIt", parsed.snapshot().sourceNamespace());
        assertEquals(5L, parsed.snapshot().metrics().eligibleAssets());
        assertEquals(2L, parsed.snapshot().metrics().affectedAssets());
        assertEquals(1L, parsed.severity().critical());
        assertEquals(1L, parsed.severity().high());
        assertEquals(1L, parsed.snapshot().tickets().verifiedResolvedInWindow());
    }
}
