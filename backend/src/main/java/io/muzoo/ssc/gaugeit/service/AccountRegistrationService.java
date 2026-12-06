package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.security.TenantPrincipal;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountRegistrationService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9][a-zA-Z0-9._+-]{0,63}@[a-zA-Z0-9][a-zA-Z0-9.-]{0,180}\\.[a-zA-Z]{2,24}$");

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    public AccountRegistrationService(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    public record RegisterRequest(String email, String password, String displayName, String organizationName) {}

    public record LoginRequest(String username, String password) {}

    @Transactional
    public TenantPrincipal register(RegisterRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Registration payload is required.");
        }
        String email = normalizeEmail(request.email());
        String password = request.password();
        if (password == null || password.length() < 12 || password.length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must be between 12 and 128 characters.");
        }
        String displayName = normalizeOptional(request.displayName(), 120, email.substring(0, email.indexOf('@')));
        String orgName = normalizeOptional(request.organizationName(), 120, displayName + " Organization");

        Boolean exists = jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM app_users WHERE lower(username) = ?)",
                Boolean.class, email);
        if (Boolean.TRUE.equals(exists)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An account with this email already exists.");
        }

        UUID tenantId = UUID.randomUUID();
        String hash = passwordEncoder.encode(password);
        try {
            jdbc.update("INSERT INTO tenant_scopes (tenant_id, organization_name) VALUES (?, ?)",
                    tenantId, orgName);
            jdbc.update("INSERT INTO app_users (username, password_hash, enabled, display_name) VALUES (?, ?, TRUE, ?)",
                    email, hash, displayName);
            jdbc.update("INSERT INTO tenant_memberships (username, tenant_id, role) VALUES (?, ?, 'CISO')",
                    email, tenantId);
        } catch (DuplicateKeyException conflict) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An account with this email already exists.");
        }
        return new TenantPrincipal(email, hash, tenantId, "CISO", true);
    }

    public TenantPrincipal authenticate(LoginRequest request) {
        if (request == null || request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials.");
        }
        String identifier = request.username().trim().toLowerCase(Locale.ROOT);
        var matches = jdbc.query("""
                SELECT u.username, u.password_hash, u.enabled, m.tenant_id, m.role
                FROM app_users u
                JOIN tenant_memberships m ON m.username = u.username
                WHERE lower(u.username) = ? AND u.enabled = TRUE
                """, (rs, row) -> new TenantPrincipal(
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getObject("tenant_id", UUID.class),
                rs.getString("role"),
                rs.getBoolean("enabled")), identifier);
        if (matches.size() != 1 || !passwordEncoder.matches(request.password(), matches.get(0).getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials.");
        }
        return matches.get(0);
    }

    static String normalizeEmail(String raw) {
        if (raw == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid email address is required.");
        }
        String email = raw.trim().toLowerCase(Locale.ROOT);
        if (email.length() > 254 || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid email address is required.");
        }
        return email;
    }

    private static String normalizeOptional(String raw, int maxLen, String fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback.length() > maxLen ? fallback.substring(0, maxLen) : fallback;
        }
        String trimmed = raw.trim();
        return trimmed.length() > maxLen ? trimmed.substring(0, maxLen) : trimmed;
    }
}
