package io.muzoo.ssc.gaugeit.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

/** One-JVM development budget, not a substitute for approved gateway quotas. */
public final class AnalyticsBudgetFilter extends OncePerRequestFilter {
    private static final long WINDOW_NANOS = TimeUnit.MINUTES.toNanos(1);
    private static final int MAX_PRINCIPALS = 2048;
    private record Window(long started, int count) {}
    private final int perMinute;
    private final int maxOutputBytes;
    private final Map<String, Window> windows = new LinkedHashMap<>(256, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Window> oldest) {
            return size() > MAX_PRINCIPALS;
        }
    };

    public AnalyticsBudgetFilter(int perMinute, int maxOutputBytes) {
        if (perMinute < 1 || perMinute > 600 || maxOutputBytes < 256) {
            throw new IllegalArgumentException("invalid budget");
        }
        this.perMinute = perMinute;
        this.maxOutputBytes = maxOutputBytes;
    }

    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/v1/tenants/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof TenantPrincipal principal) {
            String key = principal.username() + ":" + principal.tenantId();
            if (!allow(key)) {
                error(response, 429, "RATE_LIMITED", "Request limit reached");
                response.setHeader("Retry-After", "60");
                return;
            }
        }
        if (!request.getMethod().equals("GET")) {
            chain.doFilter(request, response);
            return;
        }
        ContentCachingResponseWrapper buffered = new ContentCachingResponseWrapper(response);
        chain.doFilter(request, buffered);
        if (buffered.getContentSize() > maxOutputBytes) {
            buffered.resetBuffer();
            buffered.setStatus(503);
            buffered.setContentType("application/json");
            buffered.setCharacterEncoding("UTF-8");
            buffered.getWriter().write("{\"error\":{\"code\":\"RESULT_TOO_LARGE\",\"message\":\"Result exceeds permitted size\"}}");
        }
        buffered.copyBodyToResponse();
    }

    private boolean allow(String key) {
        synchronized (windows) {
            long now = System.nanoTime();
            Window window = windows.get(key);
            if (window == null || now - window.started() >= WINDOW_NANOS) {
                windows.put(key, new Window(now, 1));
                return true;
            }
            if (window.count() >= perMinute) return false;
            windows.put(key, new Window(window.started(), window.count() + 1));
            return true;
        }
    }

    private static void error(HttpServletResponse response, int status, String code, String message)
        throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":{\"code\":\"" + code + "\",\"message\":\"" + message + "\"}}");
    }
}
