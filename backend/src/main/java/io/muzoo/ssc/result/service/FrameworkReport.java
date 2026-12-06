package io.muzoo.ssc.result.service;

import io.muzoo.ssc.result.domain.ControlMapping;
import java.time.Instant;
import java.util.List;

public record FrameworkReport(DataStatus dataStatus, List<Control> controls) {
    public enum DataStatus { SYNTHETIC_ADVISORY }

    public record ControlKey(String frameworkId, String edition, String controlId) {}

    public record Control(ControlKey key, List<Mapping> mappings) {}

    public record Mapping(ControlMapping.ReviewState reviewState, Instant reviewedAtUtc,
                          ControlEvidenceService.Assessment evidence, ControlMapping.Source source) {}
}
