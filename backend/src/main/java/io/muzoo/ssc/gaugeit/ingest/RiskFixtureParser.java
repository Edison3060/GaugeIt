package io.muzoo.ssc.gaugeit.ingest;

import io.muzoo.ssc.gaugeit.domain.SeveritySummary.Label;
import io.muzoo.ssc.gaugeit.service.PostureMetricsService;
import io.muzoo.ssc.gaugeit.service.PostureMetricsService.Finding;
import io.muzoo.ssc.gaugeit.service.PostureMetricsService.Ticket;
import io.muzoo.ssc.gaugeit.service.PostureMetricsService.TicketState;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;
import tools.jackson.databind.JsonNode;

public final class RiskFixtureParser {
    private static final String VERSION = "gaugeit.risk.fixture.1";
    private static final String METHOD = "CVSS:4.0/CVSS-B";
    private static final Set<String> FIELDS = Set.of("schemaVersion", "synthetic", "tenantId",
        "periodStartUtc", "periodEndUtc", "sourceCutoffUtc", "severityMethod", "tickets");
    private static final Set<String> TICKET_FIELDS = Set.of("id", "state", "reopened", "breached", "accepted",
        "findings");
    private static final Set<String> FINDING_FIELDS = Set.of("id", "severity");

    public record Review(UUID tenantId, Instant periodStartUtc, Instant periodEndUtc,
        Instant sourceCutoffUtc, String severityMethod, String fixtureSha256, PostureMetricsService.Result metrics) {}

    private RiskFixtureParser() {}

    public static Review review(byte[] fixture, UUID localTenant) {
        var input = SyntheticMetricFixture.read(fixture, VERSION, localTenant, FIELDS);
        Instant start = SyntheticMetricFixture.utc(input.get("periodStartUtc"));
        Instant end = SyntheticMetricFixture.utc(input.get("periodEndUtc"));
        if (!start.isBefore(end)) throw new IllegalArgumentException("INVALID_REPORTING_WINDOW");
        Instant cutoff = SyntheticMetricFixture.cutoff(input.get("sourceCutoffUtc"), end);
        if (!METHOD.equals(SyntheticMetricFixture.text(input.get("severityMethod")))) {
            throw new IllegalArgumentException("UNKNOWN_SEVERITY_METHOD");
        }
        var rows = input.get("tickets");
        if (!rows.isArray()) throw new IllegalArgumentException("INVALID_TICKETS");
        var tickets = new ArrayList<Ticket>();
        for (JsonNode row : rows) tickets.add(ticket(row));
        return new Review(localTenant, start, end, cutoff, METHOD, SyntheticMetricFixture.sha256(fixture),
            PostureMetricsService.summarize(tickets));
    }

    private static Ticket ticket(JsonNode row) {
        SyntheticMetricFixture.requireFields(row, TICKET_FIELDS);
        var rows = row.get("findings");
        if (!rows.isArray()) throw new IllegalArgumentException("INVALID_FINDINGS");
        var findings = new ArrayList<Finding>();
        for (JsonNode finding : rows) {
            SyntheticMetricFixture.requireFields(finding, FINDING_FIELDS);
            var severity = finding.get("severity");
            findings.add(new Finding(SyntheticMetricFixture.id(finding.get("id")),
                severity.isNull() ? null : enumValue(Label.class, severity, "UNKNOWN_SEVERITY")));
        }
        return new Ticket(SyntheticMetricFixture.id(row.get("id")),
            enumValue(TicketState.class, row.get("state"), "INVALID_TICKET_STATE"),
            SyntheticMetricFixture.flag(row.get("reopened")), SyntheticMetricFixture.flag(row.get("breached")),
            SyntheticMetricFixture.flag(row.get("accepted")), findings);
    }

    private static <T extends Enum<T>> T enumValue(Class<T> type, JsonNode node, String error) {
        if (node.isString()) {
            try {
                return Enum.valueOf(type, node.asString());
            } catch (IllegalArgumentException invalid) {
                throw new IllegalArgumentException(error);
            }
        }
        throw new IllegalArgumentException(error);
    }
}
