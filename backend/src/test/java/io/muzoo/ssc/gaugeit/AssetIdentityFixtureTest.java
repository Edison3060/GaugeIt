package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.muzoo.ssc.gaugeit.domain.AssetRiskAggregate.Snapshot;
import io.muzoo.ssc.gaugeit.ingest.AssetRiskFixtureParser;
import io.muzoo.ssc.gaugeit.service.AssetIdentityService;
import io.muzoo.ssc.gaugeit.service.AssetIdentityService.Match;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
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

    @Test
    void reusedAliasAndUnknownIdentityNeverJoin() throws IOException {
        var previous = AssetRiskFixtureParser.read(bytes(1), TENANT);
        var current = AssetRiskFixtureParser.read(bytes(2), TENANT);

        assertEquals(Match.DIFFERENT_ASSETS, identity.reconcile(TENANT, previous, "alias-000000000001",
            current, "alias-000000000001"));
        assertEquals(Match.UNKNOWN_ALIAS, identity.reconcile(TENANT, previous, "alias-000000000001",
            current, "alias-000000000002"));
        assertEquals(Match.UNKNOWN_ALIAS, identity.reconcile(TENANT, previous, "192.0.2.1",
            current, "192.0.2.1"));
        assertEquals(4, previous.assets().size());
        assertEquals(4, current.assets().size());
    }

    @Test
    void rejectsIncompatiblePeriodsAndForeignTenantEvidence() throws IOException {
        String q2 = text(2);
        UUID other = UUID.fromString("00000000-0000-4000-8000-000000000002");
        var previous = AssetRiskFixtureParser.read(bytes(1), TENANT);
        var foreign = AssetRiskFixtureParser.read(q2.replace(TENANT.toString(), other.toString())
            .getBytes(StandardCharsets.UTF_8), other);
        var gap = read(q2.replace("2026-04-01", "2026-04-02"));

        assertEquals("TENANT_MISMATCH", assertThrows(IllegalArgumentException.class,
            () -> AssetRiskFixtureParser.read(bytes(2), other)).getMessage());
        assertEquals("TENANT_MISMATCH", assertThrows(IllegalArgumentException.class,
            () -> identity.reconcile(TENANT, previous, "", foreign, "")).getMessage());
        assertEquals("INCOMPATIBLE_PERIODS", assertThrows(IllegalArgumentException.class,
            () -> identity.reconcile(TENANT, previous, "", gap, "")).getMessage());
    }

    @Test
    void rejectsAmbiguousIdentityPopulationAndMalformedFixture() throws IOException {
        String q1 = text(1);
        reject("DUPLICATE_ASSET_KEY", q1.replace("asset-000000000002", "asset-000000000001"));
        reject("AMBIGUOUS_ASSET_ALIAS", q1.replace("alias-000000000002", "alias-000000000001"));
        reject("INVALID_ASSET_ALIAS", q1.replace("alias-000000000001", "192.0.2.1"));
        reject("ASSET_POPULATION_MISMATCH", q1.replace("\"eligibleAssetCount\": 4", "\"eligibleAssetCount\": 5"));
        reject("INVALID_FIELDS", q1.replace("\"group\": \"EDGE\"", "\"group\": \"EDGE\", \"hostname\": \"example.invalid\""));
        reject("INVALID_JSON", q1.replace("\"synthetic\": true", "\"synthetic\": true, \"synthetic\": true"));
        reject("INVALID_CUTOFF", q1.replace("2026-04-02", "2026-03-31"));
        reject("UNSUPPORTED_FIXTURE", q1.replace("gaugeit.asset-risk.fixture.1", "patchit-posture/0"));
        assertEquals("INVALID_SIZE", assertThrows(IllegalArgumentException.class,
            () -> AssetRiskFixtureParser.read(new byte[65_537], TENANT)).getMessage());
    }

    private String text(int quarter) throws IOException {
        return new String(bytes(quarter), StandardCharsets.UTF_8);
    }

    private Snapshot read(String fixture) {
        return AssetRiskFixtureParser.read(fixture.getBytes(StandardCharsets.UTF_8), TENANT);
    }

    private void reject(String expected, String fixture) {
        assertEquals(expected, assertThrows(IllegalArgumentException.class, () -> read(fixture)).getMessage());
    }

    private byte[] bytes(int quarter) throws IOException {
        return Files.readAllBytes(Path.of("src/test/resources/fixtures/asset-risk-q" + quarter + ".json"));
    }
}
