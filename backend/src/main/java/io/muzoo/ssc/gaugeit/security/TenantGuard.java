package io.muzoo.ssc.gaugeit.security;

import java.util.Arrays;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Compare the authenticated server tenant and recheck membership on EVERY data read. */
@Component
public class TenantGuard {
    private final JdbcTemplate jdbc;
    public TenantGuard(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public TenantPrincipal requireTenant(Authentication authentication, UUID requestedTenant,
                                         String... allowedRoles) {
        if (authentication == null || !authentication.isAuthenticated()
            || !(authentication.getPrincipal() instanceof TenantPrincipal principal)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (requestedTenant == null || !principal.tenantId().equals(requestedTenant)
            || Arrays.stream(allowedRoles).noneMatch(principal.role()::equals)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        Integer active = jdbc.queryForObject("""
            SELECT count(*) FROM app_users u
            JOIN tenant_memberships m ON m.username = u.username
            WHERE u.username = ? AND u.enabled IS TRUE
              AND m.tenant_id = ? AND m.role = ?
            """, Integer.class, principal.username(), principal.tenantId(), principal.role());
        if (active == null || active != 1) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return principal;
    }
}
