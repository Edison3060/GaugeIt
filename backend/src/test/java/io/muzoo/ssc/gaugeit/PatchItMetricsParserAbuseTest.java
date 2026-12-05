package io.muzoo.ssc.gaugeit;

import io.muzoo.ssc.gaugeit.ingest.PatchItMetricsParser;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PatchItMetricsParserAbuseTest {
    private final PatchItMetricsParser parser = new PatchItMetricsParser();
    private final UUID localTenant = UUID.randomUUID();
    private String original() throws Exception {
        return new String(PatchItMetricsParserPositiveTest.fixture(), StandardCharsets.UTF_8);
    }
    private void rejected(String json, String code) {
        IllegalArgumentException err = assertThrows(IllegalArgumentException.class,
            () -> parser.parse(json.getBytes(StandardCharsets.UTF_8), localTenant, "tenant-a"));
        assertEquals(code, err.getMessage());
    }

    @Test void unknownVersionRejected() throws Exception {
        rejected(original().replace("gaugeit.patchit.provisional.0", "unapproved.real.5"), "UNKNOWN_VERSION");
    }
    @Test void missingOrInvalidVersionReturnsSafeValidationCode() throws Exception {
        rejected("{\"contractVersion\":\"patchit-posture/0\"}", "INVALID_FIELDS");
        rejected("[]", "INVALID_FIELDS");
        rejected("null", "INVALID_FIELDS");
        rejected(original().replace("\"gaugeit.patchit.provisional.0\"", "12"), "UNKNOWN_VERSION");
    }
    @Test void malformedUtcRejected() throws Exception {
        rejected(original().replace("2026-04-02T00:00:00Z", "2026-02-30T00:00:00Z"), "INVALID_UTC");
    }
    @Test void missingDenominatorRejected() throws Exception {
        rejected(original().replace("\"eligibleAssets\": 10,", ""), "INVALID_FIELDS");
    }
    @Test void forgedSourceTenantRejected() throws Exception {
        rejected(original().replace("\"tenantId\": \"tenant-a\"", "\"tenantId\": \"tenant-b\""), "TENANT_MISMATCH");
    }
    @Test void duplicateKeysRejectedRatherThanOverwritten() throws Exception {
        rejected(original().replace("\"snapshotId\": \"synthetic-q1\",",
            "\"snapshotId\": \"synthetic-q1\", \"snapshotId\": \"injected\","), "INVALID_JSON");
    }
    @Test void inputOverTheContainerDepthLimitReturnsStableValidationCode() {
        rejected("[[[[[]]]]]", "INVALID_JSON");
        rejected("[[[[]]]]", "INVALID_FIELDS");
    }
    @Test void overflowingSafeJsonIntegerRejected() throws Exception {
        rejected(original().replace("\"eligibleAssets\": 10", "\"eligibleAssets\": 9007199254740992"), "INVALID_COUNTS");
    }
    @Test void falseSyntheticFlagRejected() throws Exception {
        rejected(original().replace("\"synthetic\": true", "\"synthetic\": false"), "NON_SYNTHETIC_SOURCE");
    }
    @Test void oversizedPayloadRejectedWithoutParsing() {
        byte[] bytes = new byte[PatchItMetricsParser.MAX_BYTES + 1];
        assertEquals("INVALID_SIZE", assertThrows(IllegalArgumentException.class,
            () -> parser.parse(bytes, localTenant, "tenant-a")).getMessage());
    }
}
