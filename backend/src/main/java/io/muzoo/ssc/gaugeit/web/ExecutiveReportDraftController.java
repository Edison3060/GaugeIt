package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.report.ExecutiveReportTemplate;
import io.muzoo.ssc.gaugeit.report.ReportQuarter;
import io.muzoo.ssc.gaugeit.security.TenantGuard;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ExecutiveReportDraftController {
    private final TenantGuard guard;
    private final ExecutiveReportTemplate template;
    private final boolean enabled;

    public ExecutiveReportDraftController(TenantGuard guard, ExecutiveReportTemplate template,
            @Value("${gaugeit.synthetic.preview.enabled:false}") boolean enabled) {
        this.guard = guard;
        this.template = template;
        this.enabled = enabled;
    }

    @GetMapping(path = "/api/v1/tenants/{tenantId}/executive-report-draft", produces = MediaType.APPLICATION_JSON_VALUE)
    public ExecutiveReportTemplate.Draft read(@PathVariable UUID tenantId,
            @RequestParam MultiValueMap<String, String> selectors, Authentication authentication) {
        var principal = guard.requireTenant(authentication, tenantId, "CISO", "REVIEWER");
        if (!enabled) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        var period = ReportQuarter.parse(selectors);
        return template.draft(principal.tenantId(), period.year(), period.quarter());
    }
}
