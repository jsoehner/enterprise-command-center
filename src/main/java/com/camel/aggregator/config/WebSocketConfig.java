package com.camel.aggregator.config;

import com.camel.aggregator.websocket.AggregatedUpdatesWebSocketHandler;
import com.camel.aggregator.websocket.SameOriginHandshakeInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import java.util.Arrays;

/**
 * Registers the Spring WebSocket endpoint on the primary servlet container (port 8080)
 * so all WebSocket upgrade handshakes pass through Spring Security authentication
 * and same-origin validation.
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    public static final String AGGREGATED_UPDATES_PATH = "/ws/aggregated-updates";

    private final AggregatedUpdatesWebSocketHandler aggregatedUpdatesHandler;
    private final String allowedOriginsCsv;

    public WebSocketConfig(
            AggregatedUpdatesWebSocketHandler aggregatedUpdatesHandler,
            @Value("${app.websocket.allowed-origins:}") String allowedOriginsCsv) {
        this.aggregatedUpdatesHandler = aggregatedUpdatesHandler;
        this.allowedOriginsCsv = allowedOriginsCsv;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        var registration = registry
                .addHandler(aggregatedUpdatesHandler, AGGREGATED_UPDATES_PATH)
                .addInterceptors(new SameOriginHandshakeInterceptor(allowedOriginsCsv));

        if (allowedOriginsCsv != null && !allowedOriginsCsv.isBlank()) {
            String[] origins = Arrays.stream(allowedOriginsCsv.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
            if (origins.length > 0) {
                registration.setAllowedOrigins(origins);
            }
        }
    }
}
