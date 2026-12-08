package io.muzoo.ssc.result.web;

import io.muzoo.ssc.result.security.TenantPrincipal;
import io.muzoo.ssc.result.service.AccountRegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AuthController {
    private final AccountRegistrationService accounts;
    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(AccountRegistrationService accounts) {
        this.accounts = accounts;
    }

    public record SessionView(String username, UUID tenantId, String role, String source) {}

    @GetMapping(path = "/api/v1/auth/session", produces = MediaType.APPLICATION_JSON_VALUE)
    public SessionView session(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof TenantPrincipal principal)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return new SessionView(principal.username(), principal.tenantId(),
            principal.role(), "SERVER_SESSION");
    }

    @PostMapping(path = "/api/v1/auth/register", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SessionView> register(
            @RequestBody AccountRegistrationService.RegisterRequest body,
            HttpServletRequest request, HttpServletResponse response) {
        TenantPrincipal principal = accounts.register(body);
        establishSession(principal, request, response);
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(new SessionView(principal.username(), principal.tenantId(),
                        principal.role(), "SERVER_SESSION"));
    }

    @PostMapping(path = "/api/v1/auth/login", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SessionView> login(
            @RequestBody AccountRegistrationService.LoginRequest body,
            HttpServletRequest request, HttpServletResponse response) {
        TenantPrincipal principal = accounts.authenticate(body);
        establishSession(principal, request, response);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new SessionView(principal.username(), principal.tenantId(),
                        principal.role(), "SERVER_SESSION"));
    }

    @PostMapping(path = "/api/v1/auth/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        ResponseCookie expired = ResponseCookie.from("JSESSIONID", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .secure(request.isSecure())
                .build();
        return ResponseEntity.noContent()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, expired.toString())
                .build();
    }

    private void establishSession(TenantPrincipal principal, HttpServletRequest request,
            HttpServletResponse response) {
        request.getSession(true);
        request.changeSessionId();
        var auth = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> handleError(ResponseStatusException ex) {
        if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED && ex.getReason() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).cacheControl(CacheControl.noStore()).build();
        }
        return ResponseEntity.status(ex.getStatusCode())
                .cacheControl(CacheControl.noStore())
                .body(Map.of("error", ex.getReason() != null ? ex.getReason() : "Request failed."));
    }
}
