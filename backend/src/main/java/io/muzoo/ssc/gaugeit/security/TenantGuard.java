package io.muzoo.ssc.gaugeit.security;

import java.util.Arrays;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Compare the authenticated server tenant and recheck active membership. */
@Component
public class TenantGuard {
    private static final String ACTIVE_MEMBERSHIP = """
        SELECT 1 FROM app_users u
        JOIN tenant_memberships m ON m.username = u.username
        WHERE u.username = ? AND u.enabled IS TRUE
          AND m.tenant_id = ? AND m.role = ?
        """;

    private final JdbcTemplate jdbc;

    public TenantGuard(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public TenantPrincipal requireTenant(Authentication authentication, UUID requestedTenant,
                                         String... allowedRoles) {
        var principal = requirePrincipal(authentication, requestedTenant, allowedRoles);
        requireActiveMembership(principal, ACTIVE_MEMBERSHIP);
        return principal;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public TenantPrincipal requireTenantForMutation(Authentication authentication, UUID requestedTenant,
                                                    String... allowedRoles) {
        var principal = requirePrincipal(authentication, requestedTenant, allowedRoles);
        requireActiveMembership(principal, ACTIVE_MEMBERSHIP + "FOR SHARE OF u, m");
        return principal;
    }

    private static TenantPrincipal requirePrincipal(Authentication authentication, UUID requestedTenant,
                                                    String... allowedRoles) {
        if (authentication == null || !authentication.isAuthenticated()
            || !(authentication.getPrincipal() instanceof TenantPrincipal principal)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (requestedTenant == null || !principal.tenantId().equals(requestedTenant)
            || Arrays.stream(allowedRoles).noneMatch(principal.role()::equals)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return principal;
    }

    private void requireActiveMembership(TenantPrincipal principal, String query) {
        var active = jdbc.queryForList(query, Integer.class, principal.username(), principal.tenantId(),
            principal.role());
        if (active.size() != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
