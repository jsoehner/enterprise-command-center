package com.camel.aggregator.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Stateless anti-CSRF defence for the HTTP Basic protected Camel REST API.
 *
 * <p>Browsers cache HTTP Basic credentials and attach them automatically to cross-site
 * requests, so classic token-less form POSTs could trigger state-changing operations
 * (e.g. billing or shipping an order). This filter requires a custom request header on
 * every unsafe method under {@code /camel/}. Cross-site HTML forms cannot set custom
 * headers, and cross-origin {@code fetch}/XHR calls that add one trigger a CORS
 * pre-flight that this application does not grant (OWASP "Custom Request Headers").</p>
 *
 * <p>Intentionally not a Spring bean, so Spring Boot does not auto-register it a second
 * time outside the security filter chain.</p>
 */
public class CsrfHeaderFilter extends OncePerRequestFilter {

    public static final String HEADER_NAME = "X-Requested-With";
    public static final String HEADER_VALUE = "XMLHttpRequest";

    private static final String PROTECTED_PREFIX = "/camel/";
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (requiresHeader(request) && !HEADER_VALUE.equalsIgnoreCase(request.getHeader(HEADER_NAME))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":403,\"error\":\"Missing required anti-CSRF request header\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean requiresHeader(HttpServletRequest request) {
        if (SAFE_METHODS.contains(request.getMethod().toUpperCase())) {
            return false;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.startsWith(PROTECTED_PREFIX);
    }
}
