package io.muzoo.ssc.gaugeit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.muzoo.ssc.gaugeit.service.AssetHeatmapPreview;
import io.muzoo.ssc.gaugeit.service.AssetHeatmapPreview.Status;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class AssetHeatmapPreviewTest {
    private static final UUID TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void withholdsEntirePeriodWhenOneGroupIsTooSmall() throws Exception {
        var fixture = (ObjectNode) mapper.readTree(fixture("/fixtures/asset-heatmap-preview.json"));
        fixture.withArray("assets").remove(4);
        fixture.put("eligibleAssetCount", 5);
        byte[] bytes = mapper.writeValueAsBytes(fixture);
        byte[] initial = bytes.clone();

        var withheld = AssetHeatmapPreview.fromFixture(TENANT, bytes);
        assertEquals(Status.WITHHELD, withheld.status());
        assertNull(withheld.period());
        assertEquals(List.of(), withheld.groups());
        assertArrayEquals(initial, bytes);
        var json = mapper.writeValueAsString(withheld);
        assertFalse(json.contains("EDGE"));
        assertFalse(json.contains("INTERNAL"));
        assertFalse(json.contains("eligibleAssets"));
        assertFalse(json.contains("Rank"));
    }

    @Test
    void incompleteAndForeignEvidenceHaveNoPeriodOrCounts() throws Exception {
        byte[] valid = fixture("/fixtures/asset-heatmap-preview.json");
        var fixture = (ObjectNode) mapper.readTree(valid);
        fixture.remove("eligibleAssetCount");
        var incomplete = AssetHeatmapPreview.fromFixture(TENANT, mapper.writeValueAsBytes(fixture));
        var foreign = AssetHeatmapPreview.fromFixture(UUID.randomUUID(), valid);
        assertEquals(AssetHeatmapPreview.noEvidence(), incomplete);
        assertEquals(AssetHeatmapPreview.noEvidence(), foreign);
    }

    private static byte[] fixture(String path) throws Exception {
        try (InputStream stream = AssetHeatmapPreviewTest.class.getResourceAsStream(path)) {
            return stream.readAllBytes();
        }
    }
}
