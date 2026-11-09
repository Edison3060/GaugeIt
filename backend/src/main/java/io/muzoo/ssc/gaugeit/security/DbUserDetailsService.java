package io.muzoo.ssc.gaugeit.security;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** No fallback users. An enabled account without server-owned membership cannot log in. */
@Service
public class DbUserDetailsService implements UserDetailsService {
    private final JdbcTemplate jdbc;

    public DbUserDetailsService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.isBlank() || username.length() > 100) {
            throw new UsernameNotFoundException("Invalid account");
        }
        List<TenantPrincipal> identities = jdbc.query("""
            SELECT u.username, u.password_hash, u.enabled, m.tenant_id, m.role
            FROM app_users u JOIN tenant_memberships m ON m.username = u.username
            WHERE u.username = ? AND u.enabled IS TRUE
            """, (rs, i) -> new TenantPrincipal(
                rs.getString("username"), rs.getString("password_hash"),
                rs.getObject("tenant_id", UUID.class), rs.getString("role"),
                rs.getBoolean("enabled")), username);
        if (identities.size() != 1) {
            throw new UsernameNotFoundException("Invalid account");
        }
        return identities.get(0);
    }
}
