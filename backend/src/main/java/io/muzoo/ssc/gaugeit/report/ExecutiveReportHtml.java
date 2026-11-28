package io.muzoo.ssc.gaugeit.report;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.HtmlUtils;

public final class ExecutiveReportHtml {
    public static final int MAX_BYTES = 32 * 1024;
    private static final String STYLES = """
        body { font-family: system-ui, sans-serif; max-width: 52rem; margin: 1rem auto; padding: 0 1rem; }
        dd, li { overflow-wrap: anywhere; }
        @media print {
            body { margin: 0; padding: 0; }
            h2, dt { break-after: avoid; }
        }
        """;
    public static final String CONTENT_POLICY = "default-src 'none'; base-uri 'none'; form-action 'none'; style-src 'sha256-"
        + Base64.getEncoder().encodeToString(sha256(STYLES.getBytes(StandardCharsets.UTF_8))) + "'";

    private ExecutiveReportHtml() {}

    public static byte[] render(ExecutiveReportTemplate.Draft draft) {
        var html = new StringBuilder("""
            <!doctype html>
            <html lang="en">
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <meta http-equiv="Content-Security-Policy" content="%s">
            <title>GaugeIt executive posture report</title>
            <style>%s</style>
            </head>
            <body><main>
            <h1>Executive posture report</h1>
            <p>Synthetic evidence for review. Certification and production distribution are outside this report's scope.</p>
            <h2>Reporting period</h2><dl>
            """.formatted(CONTENT_POLICY, STYLES));
        item(html, "Quarter", draft.year() + " Q" + draft.quarter());
        interval(html, draft.interval());
        item(html, "Template revision", draft.templateRevision());
        html.append("</dl><h2>Scope and counts</h2><dl>");
        var coverage = draft.coverage();
        item(html, "Asset population method", coverage.methodId());
        item(html, "Affected / eligible distinct assets", coverage.affectedAssets() + " / " + coverage.eligibleAssets());
        item(html, "Affected asset percentage", percent(coverage.affectedPercent()));
        item(html, "Excluded assets", coverage.excludedAssets());
        var tickets = draft.tickets();
        if (tickets != null) {
            item(html, "Ticket evaluation method", tickets.methodId());
            item(html, "SLA breached / evaluated tickets", tickets.slaBreached() + " / " + tickets.slaEvaluated());
            item(html, "SLA breach percentage", percent(tickets.slaBreachPercent()));
            item(html, "Verified resolutions in window", tickets.verifiedResolved());
        }
        html.append("</dl>");
        if (!draft.executiveSummary().isEmpty()) {
            html.append("<h2>Executive summary</h2><ul>");
            draft.executiveSummary().forEach(claim -> listItem(html, claim.text()));
            html.append("</ul>");
        }
        source(html, "Selected source", draft.source());
        var change = draft.riskChange();
        if (change != null) {
            source(html, "Comparison source", change.baselineSource());
            var observation = change.observation();
            html.append("<h2>Verified remediation time</h2><p>").append(escape(observation.text()))
                .append("</p><dl>");
            item(html, "Comparison method", observation.methodId());
            item(html, "Cohort", observation.cohortId());
            item(html, "Policy revision", observation.policyRevision());
            item(html, "Baseline mean", mean(observation.baseline()));
            item(html, "Selected mean", mean(observation.selected()));
            item(html, "Change (seconds)", observation.changeSeconds().toPlainString());
            item(html, "Percentage change", percent(observation.percentChange()));
            html.append("</dl>");
        }
        html.append("<h2>Limitations</h2><ul>");
        for (var limitation : draft.limitations()) {
            listItem(html, switch (limitation) {
                case SYNTHETIC_EVIDENCE -> "The source contains synthetic evidence.";
                case HUMAN_REVIEW_REQUIRED -> "Real business interpretation requires separate human review.";
                case SOURCE_UNAVAILABLE -> "Source evidence is unavailable for this period.";
                case EMPTY_ASSET_POPULATION -> "The eligible asset denominator is zero.";
                case TICKET_METRICS_UNAVAILABLE -> "Ticket metrics are unavailable.";
                case EMPTY_SLA_POPULATION -> "The evaluated ticket denominator is zero.";
                case STALE_SOURCE -> "The source cutoff is historical and exceeds the freshness threshold.";
                case SOURCE_TIMING_UNVERIFIED -> "Source timing is unverified.";
                case COMPARABLE_REMEDIATION_EVIDENCE_UNAVAILABLE -> "Comparable remediation evidence is unavailable.";
            });
        }
        listItem(html, "Risk acceptance and control exceptions are unverified.");
        html.append("</ul></main></body></html>");
        byte[] bytes = html.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT);
        return bytes;
    }

    public static String digest(byte[] bytes) {
        return HexFormat.of().formatHex(sha256(bytes));
    }

    private static byte[] sha256(byte[] bytes) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(bytes);
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static String mean(io.muzoo.ssc.gaugeit.service.ReportNarrativeService.Mean mean) {
        return mean.meanSeconds().toPlainString() + " seconds (" + mean.totalSeconds()
            + " total seconds / " + mean.resolvedTickets() + " resolved tickets)";
    }

    private static String percent(BigDecimal value) {
        return value == null ? "Unavailable" : value.toPlainString() + "%";
    }

    private static void source(StringBuilder html, String heading, ExecutiveReportTemplate.Source source) {
        html.append("<h2>").append(heading).append("</h2><dl>");
        item(html, "Snapshot", source.snapshotId());
        item(html, "Source namespace", source.namespace());
        item(html, "Source schema", source.schemaVersion());
        item(html, "Producer revision", source.producerRevision());
        item(html, "Source SHA-256", source.digest());
        interval(html, source.interval());
        item(html, "Source cutoff (UTC)", source.cutoffUtc());
        item(html, "Imported at (UTC)", source.importedAtUtc());
        html.append("</dl>");
    }

    private static void interval(StringBuilder html, ExecutiveReportTemplate.Interval period) {
        item(html, "Period start (inclusive, UTC)", period.startUtc());
        item(html, "Period end (exclusive, UTC)", period.endUtc());
    }

    private static void item(StringBuilder html, String label, Object value) {
        html.append("<dt>").append(label).append("</dt><dd>").append(escape(value.toString())).append("</dd>");
    }

    private static void listItem(StringBuilder html, String text) {
        html.append("<li>").append(escape(text)).append("</li>");
    }

    private static String escape(String value) {
        return HtmlUtils.htmlEscape(value);
    }
}
