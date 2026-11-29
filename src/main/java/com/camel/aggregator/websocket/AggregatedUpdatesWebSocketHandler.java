package com.camel.aggregator.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Authenticated Spring WebSocket handler for broadcasting live aggregated updates
 * on the primary servlet port (8080), protected by Spring Security and same-origin
 * handshake validation.
 */
@Component
public class AggregatedUpdatesWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(AggregatedUpdatesWebSocketHandler.class);

    private static final int SEND_TIME_LIMIT_MS = 5_000;
    private static final int BUFFER_SIZE_LIMIT_BYTES = 64 * 1024;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final int maxSessions;

    public AggregatedUpdatesWebSocketHandler(
            @Value("${app.websocket.max-sessions:100}") int maxSessions) {
        this.maxSessions = Math.max(1, maxSessions);
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        if (sessions.size() >= maxSessions) {
            log.warn("Rejecting WebSocket connection: maximum active session limit ({}) reached", maxSessions);
            session.close(CloseStatus.POLICY_VIOLATION.withReason("Maximum session limit reached"));
            return;
        }
        WebSocketSession safeSession = new ConcurrentWebSocketSessionDecorator(
                session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT_BYTES);
        sessions.put(session.getId(), safeSession);
        log.info("Authenticated WebSocket client connected (active sessions: {})", sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        log.debug("WebSocket client disconnected (active sessions: {})", sessions.size());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        sessions.remove(session.getId());
        log.warn("WebSocket transport error; removing session (active sessions: {})", sessions.size());
        closeQuietly(session);
    }

    /**
     * Broadcasts a JSON payload to all currently connected and authenticated WebSocket sessions.
     */
    public void broadcast(String payload) {
        if (payload == null || payload.isBlank() || sessions.isEmpty()) {
            return;
        }
        TextMessage message = new TextMessage(payload);
        for (Map.Entry<String, WebSocketSession> entry : sessions.entrySet()) {
            WebSocketSession session = entry.getValue();
            if (!session.isOpen()) {
                sessions.remove(entry.getKey());
                continue;
            }
            try {
                session.sendMessage(message);
            } catch (IOException | RuntimeException ex) {
                sessions.remove(entry.getKey());
                log.warn("Failed to deliver WebSocket broadcast; closing session");
                closeQuietly(session);
            }
        }
    }

    public int getActiveSessionCount() {
        return sessions.size();
    }

    private void closeQuietly(WebSocketSession session) {
        try {
            if (session.isOpen()) {
                session.close(CloseStatus.SERVER_ERROR);
            }
        } catch (IOException ignored) {
            // Best-effort cleanup
        }
    }
}
