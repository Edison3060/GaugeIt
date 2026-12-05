package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.web.LocalContractController;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class LocalContractControllerTest {
    private final LocalContractController controller = new LocalContractController();

    @Test void contractContainsNoTenantCountsClaimsOrProducerVerification() {
        var response = controller.contract(20, 0);
        assertEquals("gaugeit.local.contract.v0", response.schemaVersion());
        assertEquals("AUTH_REQUIRED", response.snapshotAccess());
        assertEquals("PROVISIONAL_SYNTHETIC_ONLY", response.sourceIntegration());
        assertEquals(20, response.pagination().limit());
        assertEquals(0, response.pagination().offset());
        assertEquals(100, controller.contract(100, 10000).pagination().limit());
    }

    @Test void forbiddenSnapshotsResponseIsExplicitAndFixed() {
        var result = controller.snapshotsUnavailable();
        assertEquals(HttpStatus.FORBIDDEN, result.getStatusCode());
        assertEquals("AUTH_REQUIRED", result.getBody().error().code());
        assertEquals("Snapshot access is not enabled", result.getBody().error().message());
    }

    @Test void excessivePageArgumentsAreRejectedBeforeRepositoryAccess() {
        assertThrows(IllegalArgumentException.class, () -> controller.contract(101, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.contract(20, 10001));
    }
}
