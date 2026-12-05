package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.ControlMapping.ReviewState;

public final class ControlEvidenceService {
    private ControlEvidenceService() {}

    public enum Signal { SYNTHETIC_AGGREGATE_POSTURE }
    public enum Availability { UNAVAILABLE }
    public enum ValidationRequirement { REVIEW_REQUIRED, DIRECT_CONTROL_TEST_REQUIRED }

    public record Assessment(Signal signal, Availability directEvidence, Availability exceptions,
                             ValidationRequirement validationRequirement) {}

    public static Assessment assess(ReviewState reviewState) {
        var requirement = switch (reviewState) {
            case CANDIDATE -> ValidationRequirement.REVIEW_REQUIRED;
            case REVIEWED -> ValidationRequirement.DIRECT_CONTROL_TEST_REQUIRED;
        };
        return new Assessment(Signal.SYNTHETIC_AGGREGATE_POSTURE, Availability.UNAVAILABLE,
            Availability.UNAVAILABLE, requirement);
    }
}
