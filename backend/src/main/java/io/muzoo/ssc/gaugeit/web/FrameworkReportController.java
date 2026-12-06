package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.service.FrameworkReport;
import io.muzoo.ssc.gaugeit.service.MappingService;
import java.util.Map;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile({"synthetic-compliance", "prod", "dev"})
@ConditionalOnProperty(name = "gaugeit.synthetic.compliance.enabled", havingValue = "true")
public class FrameworkReportController {
    private final MappingService mappings;

    public FrameworkReportController(MappingService mappings) {
        this.mappings = mappings;
    }

    @GetMapping(path = "/api/v1/tenants/{tenantId}/framework-report", produces = MediaType.APPLICATION_JSON_VALUE)
    public FrameworkReport read(@PathVariable UUID tenantId, @RequestParam Map<String, String> parameters,
                                Authentication authentication) {
        if (!parameters.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return mappings.report(authentication, tenantId);
    }
}
