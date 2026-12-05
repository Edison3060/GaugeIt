package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.report.ExecutiveReportHtml;
import io.muzoo.ssc.gaugeit.report.ReportQuarter;
import io.muzoo.ssc.gaugeit.service.ReportApprovalService;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/tenants/{tenant}/executive-report-revisions")
public class ReportArchiveController {
    private static final Logger LOG = LoggerFactory.getLogger(ReportArchiveController.class);
    private static final MediaType UTF8_HTML = new MediaType("text", "html", StandardCharsets.UTF_8);
    private final ReportApprovalService reports;

    public ReportArchiveController(ReportApprovalService reports) {
        this.reports = reports;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ReportApprovalService.Revision> list(@PathVariable UUID tenant,
            @RequestParam MultiValueMap<String, String> query, Authentication authentication) {
        return reports.list(tenant, ReportQuarter.parse(query), authentication);
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ReportApprovalService.Revision stage(@PathVariable UUID tenant,
            @RequestParam MultiValueMap<String, String> query, HttpServletRequest request,
            Authentication authentication) {
        rejectBody(request);
        return reports.stage(tenant, ReportQuarter.parse(query), authentication);
    }

    @PostMapping("/{revision}/review")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void review(@PathVariable UUID tenant, @PathVariable UUID revision,
            @RequestParam MultiValueMap<String, String> query, HttpServletRequest request,
            Authentication authentication) {
        rejectBody(request);
        if (!query.keySet().equals(Set.of("sha256")) || query.get("sha256").size() != 1
                || !query.getFirst("sha256").matches("[a-f0-9]{64}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        reports.review(tenant, revision, query.getFirst("sha256"), authentication);
    }

    @GetMapping("/{revision}/preview")
    public ResponseEntity<byte[]> preview(@PathVariable UUID tenant, @PathVariable UUID revision,
            @RequestParam MultiValueMap<String, String> query, Authentication authentication) {
        return attachment(tenant, revision, query, false, authentication);
    }

    @GetMapping("/{revision}/download")
    public ResponseEntity<byte[]> download(@PathVariable UUID tenant, @PathVariable UUID revision,
            @RequestParam MultiValueMap<String, String> query, Authentication authentication) {
        return attachment(tenant, revision, query, true, authentication);
    }

    private ResponseEntity<byte[]> attachment(UUID tenant, UUID revision, MultiValueMap<String, String> query,
            boolean reviewedOnly, Authentication authentication) {
        if (!query.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var report = reports.read(tenant, revision, reviewedOnly, authentication);
        var actorDigest = ExecutiveReportHtml.digest((tenant + ":" + report.actor()).getBytes(StandardCharsets.UTF_8));
        LOG.info("synthetic_report_attachment tenant={} revision={} actor_sha256={} role={} reviewed_download={}",
            tenant, revision, actorDigest, report.role(), reviewedOnly);
        String file = "gaugeit-%d-Q%d-%s.html".formatted(report.year(), report.quarter(), revision);
        return ResponseEntity.ok()
            .contentType(UTF8_HTML)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(file).build().toString())
            .header("Content-Security-Policy", ExecutiveReportHtml.CONTENT_POLICY)
            .header("X-Report-SHA256", report.sha256())
            .body(report.bytes());
    }

    private static void rejectBody(HttpServletRequest request) {
        if (request.getContentLengthLong() > 0 || request.getHeader(HttpHeaders.TRANSFER_ENCODING) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
