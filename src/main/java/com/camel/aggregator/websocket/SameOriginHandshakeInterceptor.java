package com.camel.aggregator.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.net.URI;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Enforces strict Origin validation during the WebSocket HTTP Upgrade handshake
 * to prevent Cross-Site WebSocket Hijacking (CSWSH) when browsers automatically
 * attach cached HTTP Basic credentials.
 */
public class SameOriginHandshakeInterceptor implements HandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(SameOriginHandshakeInterceptor.class);

    private final Set<String> allowedOrigins;

    public SameOriginHandshakeInterceptor(String allowedOriginsCsv) {
        if (allowedOriginsCsv == null || allowedOriginsCsv.isBlank()) {
            this.allowedOrigins = Set.of();
        } else {
            this.allowedOrigins = Arrays.stream(allowedOriginsCsv.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(s -> s.toLowerCase(Locale.ROOT))
                    .collect(Collectors.toUnmodifiableSet());
        }
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        String origin = request.getHeaders().getOrigin();
        if (origin == null || origin.isBlank()) {
            // Non-browser authenticated clients (e.g., CLI/Java HttpClient) may omit Origin.
            // Browsers always include Origin on WebSocket upgrades (including "null" for sandboxed contexts).
            return true;
        }

        if (isAllowedOrigin(origin, request.getURI())) {
            return true;
        }

        log.warn("Rejected WebSocket handshake due to disallowed Origin header");
        response.setStatusCode(HttpStatus.FORBIDDEN);
        return false;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
        // No-op
    }

    boolean isAllowedOrigin(String originHeader, URI requestUri) {
        String normalizedOrigin = originHeader.trim().toLowerCase(Locale.ROOT);
        if (allowedOrigins.contains(normalizedOrigin)) {
            return true;
        }

        URI originUri;
        try {
            originUri = URI.create(originHeader.trim());
        } catch (IllegalArgumentException ex) {
            return false;
        }

        String originScheme = originUri.getScheme();
        String originHost = originUri.getHost();
        if (originScheme == null || originHost == null) {
            return false;
        }
        String schemeLower = originScheme.toLowerCase(Locale.ROOT);
        if (!"http".equals(schemeLower) && !"https".equals(schemeLower)) {
            return false;
        }

        if (requestUri == null || requestUri.getHost() == null) {
            return false;
        }

        boolean sameHost = originHost.equalsIgnoreCase(requestUri.getHost());
        int originPort = effectivePort(schemeLower, originUri.getPort());
        int requestPort = effectivePort(
                requestUri.getScheme() != null ? requestUri.getScheme().toLowerCase(Locale.ROOT) : "http",
                requestUri.getPort());

        return sameHost && originPort == requestPort;
    }

    private static int effectivePort(String scheme, int port) {
        if (port > 0) {
            return port;
        }
        return ("https".equals(scheme) || "wss".equals(scheme)) ? 443 : 80;
    }
}
