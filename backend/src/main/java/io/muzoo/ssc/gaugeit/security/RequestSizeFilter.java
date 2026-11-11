package io.muzoo.ssc.gaugeit.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.filter.OncePerRequestFilter;

/** Reject declared oversized requests before CSRF/auth/form or multipart parsing. */
public final class RequestSizeFilter extends OncePerRequestFilter {
    private final long maxBytes;
    public RequestSizeFilter(long maxBytes) {
        if (maxBytes < 1) throw new IllegalArgumentException("invalid byte limit");
        this.maxBytes = maxBytes;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if (request.getContentLengthLong() > maxBytes) {
            response.setStatus(413);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Cache-Control", "no-store");
            response.getWriter().write("{\"error\":{\"code\":\"REQUEST_TOO_LARGE\",\"message\":\"Request exceeds permitted size\"}}");
            return;
        }
        chain.doFilter(request, response);
    }
}
