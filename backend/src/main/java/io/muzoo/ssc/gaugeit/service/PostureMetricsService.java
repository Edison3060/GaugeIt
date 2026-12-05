package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.SeveritySummary;
import io.muzoo.ssc.gaugeit.domain.SeveritySummary.Label;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public final class PostureMetricsService {
    public enum TicketState { OPEN, RESOLVED }

    public record Finding(String id, Label severity) {}
    public record Ticket(String id, TicketState state, boolean reopened, boolean breached, boolean accepted,
        List<Finding> findings) {}
    public record Counts(long distinctTickets, long open, long resolved, long reopened, long breached, long accepted) {}
    public record Result(Counts tickets, SeveritySummary findings) {}

    private PostureMetricsService() {}

    public static Result summarize(List<Ticket> tickets) {
        var seenTickets = new HashSet<String>();
        var seenFindings = new HashSet<String>();
        var severityCounts = new EnumMap<Label, Long>(Label.class);
        for (Label label : Label.values()) severityCounts.put(label, 0L);
        long open = 0;
        long reopened = 0;
        long breached = 0;
        long accepted = 0;
        long unscored = 0;
        for (Ticket ticket : tickets) {
            if (!seenTickets.add(Objects.requireNonNull(ticket.id()))) {
                throw new IllegalArgumentException("DUPLICATE_TICKET");
            }
            if (Objects.requireNonNull(ticket.state()) == TicketState.OPEN) open++;
            if (ticket.reopened()) reopened++;
            if (ticket.breached()) breached++;
            if (ticket.accepted()) accepted++;
            for (Finding finding : ticket.findings()) {
                if (!seenFindings.add(Objects.requireNonNull(finding.id()))) {
                    throw new IllegalArgumentException("DUPLICATE_FINDING");
                }
                if (finding.severity() == null) {
                    unscored++;
                } else {
                    severityCounts.merge(finding.severity(), 1L, Long::sum);
                }
            }
        }
        return new Result(new Counts(seenTickets.size(), open, seenTickets.size() - open, reopened, breached, accepted),
            new SeveritySummary(seenFindings.size(), seenFindings.size() - unscored, unscored, severityCounts));
    }
}
