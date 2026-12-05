package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.security.TenantGuard;
import io.muzoo.ssc.gaugeit.service.AssetHeatmapPreview;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AssetRiskController {
    private static final UUID FIXTURE_TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final int MAX_FIXTURE_BYTES = 65_536;

    private final TenantGuard guard;
    private final boolean enabled;
    private final AssetHeatmapPreview.View view;

    public AssetRiskController(TenantGuard guard,
                               @Value("${gaugeit.synthetic.asset-risk.enabled:false}") boolean enabled) {
        this.guard = guard;
        this.enabled = enabled;
        view = enabled ? loadFixture() : AssetHeatmapPreview.noEvidence();
    }

    @GetMapping(path = "/api/v1/tenants/{tenantId}/asset-risk", produces = MediaType.APPLICATION_JSON_VALUE)
    public AssetHeatmapPreview.View read(@PathVariable UUID tenantId, @RequestParam Map<String, String> parameters,
                                        Authentication authentication) {
        guard.requireTenant(authentication, tenantId, "CISO");
        if (!enabled || !FIXTURE_TENANT.equals(tenantId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (!parameters.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return view;
    }

    private static AssetHeatmapPreview.View loadFixture() {
        var resource = new ClassPathResource("fixtures/asset-heatmap-preview.json");
        try (var stream = resource.getInputStream()) {
            return AssetHeatmapPreview.fromFixture(FIXTURE_TENANT, stream.readNBytes(MAX_FIXTURE_BYTES + 1));
        } catch (IOException resourceError) {
            return AssetHeatmapPreview.noEvidence();
        }
    }
}
