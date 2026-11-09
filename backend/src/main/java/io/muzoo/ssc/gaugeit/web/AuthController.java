package io.muzoo.ssc.gaugeit.web;

import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Read-only identity snapshot from authenticated server session. No account provisioning HTTP. */
@RestController
public class AuthController {
    public record SessionView(String username, UUID tenantId, String role, String source) {}

    @GetMapping(path = "/api/v1/auth/session", produces = MediaType.APPLICATION_JSON_VALUE)
    public SessionView session(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof TenantPrincipal principal)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return new SessionView(principal.username(), principal.tenantId(),
            principal.role(), "SERVER_SESSION");
    }
}
