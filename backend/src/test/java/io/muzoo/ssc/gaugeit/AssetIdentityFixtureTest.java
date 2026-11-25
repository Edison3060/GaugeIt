package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.muzoo.ssc.gaugeit.ingest.AssetRiskFixtureParser;
import io.muzoo.ssc.gaugeit.service.AssetIdentityService;
import io.muzoo.ssc.gaugeit.service.AssetIdentityService.Match;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AssetIdentityFixtureTest {
    private static final UUID TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private final AssetIdentityService identity = new AssetIdentityService();

    @Test
    void reconcilesDifferentDeclaredAliasesByStableKey() throws Exception {
        var bytes = bytes(1);
        var previous = AssetRiskFixtureParser.read(bytes, TENANT);
        var current = AssetRiskFixtureParser.read(bytes(2), TENANT);

        assertEquals(4, previous.eligibleAssetCount());
        assertEquals(4, current.eligibleAssetCount());
        assertEquals(Instant.parse("2026-04-02T00:00:00Z"), previous.sourceCutoffUtc());
        assertEquals(Instant.parse("2026-07-02T00:00:00Z"), current.sourceCutoffUtc());
        assertEquals("rev-000000000001", previous.producerRevision());
        assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)),
            previous.fixtureSha256());
        assertEquals(Match.SAME_ASSET, identity.reconcile(TENANT, previous, "alias-000000000001",
            current, "alias-000000000005"));
        assertThrows(UnsupportedOperationException.class, () -> previous.assets().clear());
    }

    private byte[] bytes(int quarter) throws IOException {
        return Files.readAllBytes(Path.of("src/test/resources/fixtures/asset-risk-q" + quarter + ".json"));
    }
}
