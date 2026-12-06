package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.muzoo.ssc.gaugeit.web.ExecutiveDashboardController;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ExecutiveDashboardControllerTest {
    @Test
    void escapesUntrustedSnapshotMetadataInExecutiveBriefHtml() {
        var summary = new ExecutiveDashboardController.SnapshotSummary(
                "snap-<script>alert(1)</script>",
                "PatchIt",
                "patchit-posture-export/0",
                false,
                "2026-12-01T00:00:00Z",
                "2027-01-01T00:00:00Z",
                "2026-12-06T09:00:00Z",
                "2026-12-06T09:05:00Z",
                10L, 2L, 1L, new BigDecimal("20.00"),
                5L, 2L, 3L, 5L, 0L,
                1L, 1L, 0L, 0L, 0L, 0L, 0L, 3600L);
        String html = ExecutiveDashboardController.buildExecutiveBriefHtml(summary, 1);
        assertFalse(html.contains("<script>"));
        assertTrue(html.contains("&lt;script&gt;"));
        assertTrue(html.contains("2 / 10 (20.00%)"));
    }
}
