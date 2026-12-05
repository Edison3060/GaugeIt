package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.report.ExecutiveReportHtml;
import io.muzoo.ssc.gaugeit.report.ExecutiveReportTemplate;
import io.muzoo.ssc.gaugeit.service.TrendService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class ExecutiveReportHtmlTest {
    @Test
    void rendersDeterministicPrintArtifactWithExactScope() {
        var draft = draft("revision-1", 10, 3);
        byte[] artifact = ExecutiveReportHtml.render(draft);
        String html = new String(artifact, StandardCharsets.UTF_8);
        assertArrayEquals(artifact, ExecutiveReportHtml.render(draft));
        assertTrue(ExecutiveReportHtml.digest(artifact).matches("[a-f0-9]{64}"));
        assertTrue(html.contains("<h1>Executive posture report</h1>"));
        assertTrue(html.contains("<h2>Selected source</h2>"));
        assertTrue(html.contains("<dd>3 / 10</dd>"));
        assertTrue(html.contains("<dd>30.00%</dd>"));
        assertTrue(html.contains("<dd>2026-04-02T00:00:00Z</dd>"));
        assertTrue(html.contains("<dd>" + "1".repeat(64) + "</dd>"));
    }

    @Test
    void escapesSourceValuesAndLeavesZeroDenominatorUnavailable() {
        String html = new String(ExecutiveReportHtml.render(draft("rev<&\"", 0, 0)), StandardCharsets.UTF_8);
        assertTrue(html.contains("rev&lt;&amp;&quot;"));
        assertTrue(html.contains("<dd>0 / 0</dd>"));
        assertTrue(html.contains("<dd>Unavailable</dd>"));
        assertFalse(html.contains("<dd>0%</dd>"));
    }

    @Test
    void capsEncodedArtifactBytes() {
        var error = assertThrows(ResponseStatusException.class,
            () -> ExecutiveReportHtml.render(draft("🧾".repeat(9000), 10, 3)));
        assertEquals(422, error.getStatusCode().value());
    }

    private static ExecutiveReportTemplate.Draft draft(String revision, long eligible, long affected) {
        var interval = new ExecutiveReportTemplate.Interval(Instant.parse("2026-01-01T00:00:00Z"),
            Instant.parse("2026-04-01T00:00:00Z"), "UTC");
        var source = new ExecutiveReportTemplate.Source("trend-q1", "PatchIt-mock", "provisional", revision,
            "1".repeat(64), interval, Instant.parse("2026-04-02T00:00:00Z"),
            Instant.parse("2026-04-03T00:00:00Z"));
        var coverage = new ExecutiveReportTemplate.Coverage("distinct-assets", affected, eligible, 1,
            eligible > 0 ? new BigDecimal("30.00") : null);
        return new ExecutiveReportTemplate.Draft(1, "DRAFT", null, UUID.randomUUID(), 2026, 1,
            interval, TrendService.Status.OBSERVED, source, null, coverage, null, "UNVERIFIED",
            List.of(ExecutiveReportTemplate.Limitation.SYNTHETIC_EVIDENCE), List.of(), List.of(), null);
    }
}
