package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.repository.SnapshotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Local-only public contract metadata. Actual data access remains forbidden until
 * verified identity, tenant and privacy authorization are implemented in Phase 03.
 */
@RestController
@RequestMapping("/api/v1")
public class LocalContractController {
    public record Pagination(int limit, int offset) {}
    public record ContractView(String schemaVersion, String snapshotAccess,
                               String sourceIntegration, Pagination pagination) {}
    public record ErrorDetail(String code, String message) {}
    public record ErrorEnvelope(ErrorDetail error) {
        public static ErrorEnvelope of(String code, String message) {
            return new ErrorEnvelope(new ErrorDetail(code, message));
        }
    }

    @GetMapping(path = "/contract", produces = MediaType.APPLICATION_JSON_VALUE)
    public ContractView contract(@RequestParam(name = "limit", defaultValue = "20") int limit,
                                 @RequestParam(name = "offset", defaultValue = "0") int offset) {
        SnapshotRepository.validatePage(limit, offset);
        return new ContractView("gaugeit.local.contract.v0", "AUTH_REQUIRED",
            "PROVISIONAL_SYNTHETIC_ONLY", new Pagination(limit, offset));
    }

    @GetMapping(path = "/snapshots", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ErrorEnvelope> snapshotsUnavailable() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ErrorEnvelope.of("AUTH_REQUIRED", "Snapshot access is not enabled"));
    }
}
