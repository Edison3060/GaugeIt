package io.muzoo.ssc.gaugeit.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class DataQualityService {
    public enum Reason {
        MISSING_WINDOW, MISSING_COVERAGE, PARTIAL_COVERAGE, MISSING_DENOMINATOR, INSUFFICIENT_DENOMINATOR,
        MISSING_MEASURE, INCOMPATIBLE_METHODOLOGY, INCOMPATIBLE_SOURCE, CUTOFF_ORDER, FUTURE_CUTOFF, STALE
    }

    public record Window(Instant startUtc, Instant endUtc) {
        public Window {
            if (startUtc.getNano() != 0 || endUtc.getNano() != 0 || !startUtc.isBefore(endUtc)) {
                throw new IllegalArgumentException("INVALID_REPORTING_WINDOW");
            }
        }
    }

    public record Plan(String seriesId, String sourceId, String methodId, String populationId, List<Window> windows,
        Set<String> requiredPartitions, Instant reviewUtc, long maxLatestAgeSeconds, long minEligibleAssets) {
        public Plan {
            if (seriesId.isBlank() || sourceId.isBlank() || methodId.isBlank() || populationId.isBlank()
                    || windows.isEmpty() || requiredPartitions.isEmpty() || reviewUtc.getNano() != 0
                    || maxLatestAgeSeconds < 0 || minEligibleAssets < 1) {
                throw new IllegalArgumentException("INVALID_REVIEW_PLAN");
            }
            windows = List.copyOf(windows);
            requiredPartitions = Set.copyOf(requiredPartitions);
            for (int i = 1; i < windows.size(); i++) {
                if (!windows.get(i - 1).endUtc().equals(windows.get(i).startUtc())) {
                    throw new IllegalArgumentException("INVALID_REVIEW_PLAN");
                }
            }
        }
    }

    public record Observation(Window window, Instant cutoffUtc, String sourceId, String methodId, String populationId,
        Set<String> coveredPartitions, Long eligibleAssets, Long affectedAssets) {
        public Observation {
            Objects.requireNonNull(window);
            if (cutoffUtc.getNano() != 0 || cutoffUtc.isBefore(window.endUtc())) {
                throw new IllegalArgumentException("INVALID_CUTOFF");
            }
            if ((eligibleAssets != null && eligibleAssets < 0) || (affectedAssets != null && affectedAssets < 0)
                    || (eligibleAssets != null && affectedAssets != null && affectedAssets > eligibleAssets)) {
                throw new IllegalArgumentException("INVALID_COUNTS");
            }
            coveredPartitions = coveredPartitions == null ? null : Set.copyOf(coveredPartitions);
        }
    }

    public record Point(Window window, Instant cutoffUtc, Long sourceAgeSeconds, int requiredPartitions,
        Integer coveredPartitions, Long eligibleAssets, Long affectedAssets, List<Reason> reasons) {}

    public record Assessment(List<Point> points, boolean comparisonAvailable) {}

    private DataQualityService() {}

    public static Assessment assess(Plan plan, List<Observation> observations) {
        var planned = new HashSet<>(plan.windows());
        var indexed = new HashMap<Window, Observation>();
        for (Observation observation : observations) {
            if (!planned.contains(observation.window())) throw new IllegalArgumentException("UNEXPECTED_WINDOW");
            if (indexed.putIfAbsent(observation.window(), observation) != null) {
                throw new IllegalArgumentException("DUPLICATE_WINDOW");
            }
            if (observation.coveredPartitions() != null
                    && !plan.requiredPartitions().containsAll(observation.coveredPartitions())) {
                throw new IllegalArgumentException("UNKNOWN_COVERAGE_PARTITION");
            }
        }
        List<Observation> ordered = plan.windows().stream().map(indexed::get).filter(Objects::nonNull).toList();
        Set<Window> inverted = invertedCutoffs(ordered);
        Window latest = plan.windows().getLast();
        var points = new ArrayList<Point>();
        for (Window window : plan.windows()) {
            Observation observation = indexed.get(window);
            points.add(observation == null
                ? new Point(window, null, null, plan.requiredPartitions().size(), null, null, null,
                    List.of(Reason.MISSING_WINDOW))
                : assessPoint(plan, observation, window.equals(latest), inverted.contains(window)));
        }
        boolean comparable = points.size() >= 2 && points.stream().allMatch(point -> point.reasons().isEmpty());
        return new Assessment(List.copyOf(points), comparable);
    }

    private static Set<Window> invertedCutoffs(List<Observation> ordered) {
        var inverted = new HashSet<Window>();
        Instant maximum = Instant.MIN;
        for (Observation observation : ordered) {
            if (observation.cutoffUtc().isBefore(maximum)) inverted.add(observation.window());
            else maximum = observation.cutoffUtc();
        }
        Instant minimum = Instant.MAX;
        for (int i = ordered.size() - 1; i >= 0; i--) {
            Observation observation = ordered.get(i);
            if (observation.cutoffUtc().isAfter(minimum)) inverted.add(observation.window());
            else minimum = observation.cutoffUtc();
        }
        return inverted;
    }

    private static Point assessPoint(Plan plan, Observation input, boolean latest, boolean inverted) {
        var reasons = EnumSet.noneOf(Reason.class);
        Integer covered = input.coveredPartitions() == null ? null : input.coveredPartitions().size();
        int required = plan.requiredPartitions().size();
        if (covered == null || covered == 0) reasons.add(Reason.MISSING_COVERAGE);
        else if (covered < required) reasons.add(Reason.PARTIAL_COVERAGE);

        if (input.eligibleAssets() == null) reasons.add(Reason.MISSING_DENOMINATOR);
        else if (input.eligibleAssets() < plan.minEligibleAssets()) reasons.add(Reason.INSUFFICIENT_DENOMINATOR);
        if (input.affectedAssets() == null) reasons.add(Reason.MISSING_MEASURE);
        if (!plan.methodId().equals(input.methodId()) || !plan.populationId().equals(input.populationId())) {
            reasons.add(Reason.INCOMPATIBLE_METHODOLOGY);
        }
        if (!plan.sourceId().equals(input.sourceId())) reasons.add(Reason.INCOMPATIBLE_SOURCE);
        if (inverted) reasons.add(Reason.CUTOFF_ORDER);

        long age = Duration.between(input.cutoffUtc(), plan.reviewUtc()).getSeconds();
        if (age < 0) reasons.add(Reason.FUTURE_CUTOFF);
        else if (latest && age > plan.maxLatestAgeSeconds()) reasons.add(Reason.STALE);
        return new Point(input.window(), input.cutoffUtc(), age < 0 ? null : age, required, covered,
            reasons.isEmpty() ? input.eligibleAssets() : null, reasons.isEmpty() ? input.affectedAssets() : null,
            List.copyOf(reasons));
    }
}
