package io.muzoo.ssc.gaugeit.domain;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public record SeveritySummary(long totalFindings, long scoredFindings, long excludedUnscoredFindings,
    Map<Label, Long> byCvssBaseSeverity) {

    public enum Label { NONE, LOW, MEDIUM, HIGH, CRITICAL }

    public SeveritySummary {
        var counts = new EnumMap<Label, Long>(Label.class);
        counts.putAll(byCvssBaseSeverity);
        byCvssBaseSeverity = Collections.unmodifiableMap(counts);
    }
}
