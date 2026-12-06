package io.muzoo.ssc.result;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.muzoo.ssc.result.domain.ControlMapping.ReviewState;
import io.muzoo.ssc.result.service.ControlEvidenceService;
import io.muzoo.ssc.result.service.ControlEvidenceService.Availability;
import io.muzoo.ssc.result.service.ControlEvidenceService.Signal;
import io.muzoo.ssc.result.service.ControlEvidenceService.ValidationRequirement;
import org.junit.jupiter.api.Test;

class ControlEvidenceServiceTest {
    @Test
    void aggregateSignalHasAnEvidenceGapBeforeAndAfterReview() {
        var candidate = ControlEvidenceService.assess(ReviewState.CANDIDATE);
        var reviewed = ControlEvidenceService.assess(ReviewState.REVIEWED);

        assertEquals(Signal.SYNTHETIC_AGGREGATE_POSTURE, candidate.signal());
        assertEquals(candidate.signal(), reviewed.signal());
        assertEquals(Availability.UNAVAILABLE, candidate.directEvidence());
        assertEquals(Availability.UNAVAILABLE, reviewed.directEvidence());
        assertEquals(Availability.UNAVAILABLE, candidate.exceptions());
        assertEquals(Availability.UNAVAILABLE, reviewed.exceptions());
        assertEquals(ValidationRequirement.REVIEW_REQUIRED, candidate.validationRequirement());
        assertEquals(ValidationRequirement.DIRECT_CONTROL_TEST_REQUIRED, reviewed.validationRequirement());
    }
}
