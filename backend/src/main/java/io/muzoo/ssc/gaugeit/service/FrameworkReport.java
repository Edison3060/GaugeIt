package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.ControlMapping;
import io.muzoo.ssc.gaugeit.domain.FrameworkVersion;
import java.time.Instant;
import java.util.List;

public record FrameworkReport(DataStatus dataStatus, List<Control> controls) {
    public enum DataStatus { SYNTHETIC_ADVISORY }

    public record Control(FrameworkVersion.Key key, List<Mapping> mappings) {}

    public record Mapping(ControlMapping.ReviewState reviewState, Instant reviewedAtUtc,
                          ControlEvidenceService.Assessment evidence, ControlMapping.Source source) {}
}
