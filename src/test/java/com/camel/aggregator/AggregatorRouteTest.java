package com.camel.aggregator;

import com.camel.aggregator.dto.AggregatedResponse;

import org.apache.camel.ProducerTemplate;
import org.apache.camel.test.spring.junit5.CamelSpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@CamelSpringBootTest
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "bucket4j.enabled=false",
    "app.admin.username=testadmin",
    "app.admin.password=testpassword"
})
class AggregatorRouteTest {

    @Autowired
    private ProducerTemplate producerTemplate;

    @LocalServerPort
    private int port;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String basicAuth(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void testAggregationRoute() {
        // We trigger the aggregation route
        AggregatedResponse response = producerTemplate.requestBody("direct:aggregate-data", null, AggregatedResponse.class);

        assertNotNull(response);
        assertEquals("SUCCESS", response.status());
        
        Map<String, Object> data = response.data();
        assertTrue(data.containsKey("id"));
        assertTrue(data.containsKey("orderId"));
        assertTrue(data.containsKey("stockCount"));
        
        assertEquals("user-123", data.get("id"));
        assertEquals("order-999", data.get("orderId"));
    }

    @Test
    void testProtectedEndpointRejectsUnauthenticated() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/camel/orders/summary"))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(401, response.statusCode());
    }

    @Test
    void testProtectedEndpointAcceptsValidAdminCredentials() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/camel/orders/summary"))
                .header("Authorization", basicAuth("testadmin", "testpassword"))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
    }

    @Test
    void testProtectedEndpointRejectsInvalidCredentials() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/camel/orders/summary"))
                .header("Authorization", basicAuth("testadmin", "wrongpassword"))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(401, response.statusCode());
    }

    @Test
    void testStateChangingRequestWithoutCsrfHeaderIsRejected() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/camel/orders/billing/ORD-1003/bill"))
                .header("Authorization", basicAuth("testadmin", "testpassword"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(403, response.statusCode());
    }

    @Test
    void testStateChangingRequestWithCsrfHeaderIsAccepted() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/camel/orders/billing/ORD-1003/bill"))
                .header("Authorization", basicAuth("testadmin", "testpassword"))
                .header("X-Requested-With", "XMLHttpRequest")
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
    }

    @Test
    void testInvalidOrderIdReturns400WithoutStackTrace() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/camel/orders/billing/bogus-id/bill"))
                .header("Authorization", basicAuth("testadmin", "testpassword"))
                .header("X-Requested-With", "XMLHttpRequest")
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, response.statusCode());
        assertFalse(response.body().contains("Exception"));
        assertFalse(response.body().contains("\tat "));
    }

    @Test
    void testCreateOrderCannotForceShippedStatus() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/camel/orders/create"))
                .header("Authorization", basicAuth("testadmin", "testpassword"))
                .header("X-Requested-With", "XMLHttpRequest")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"customer\":\"Test Corp\",\"amount\":10.5,\"status\":\"SHIPPED\"}"))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"PENDING\""));
        assertFalse(response.body().contains("\"SHIPPED\""));
    }

    @Test
    void testCreateOrderRejectsNegativeAmount() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/camel/orders/create"))
                .header("Authorization", basicAuth("testadmin", "testpassword"))
                .header("X-Requested-With", "XMLHttpRequest")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"customer\":\"Test Corp\",\"amount\":-1}"))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, response.statusCode());
    }

    @Test
    void testWebSocketRejectsUnauthenticatedUpgrade() {
        URI wsUri = URI.create("ws://localhost:" + port + "/ws/aggregated-updates");
        ExecutionException ex = assertThrows(ExecutionException.class, () ->
                httpClient.newWebSocketBuilder()
                        .buildAsync(wsUri, new WebSocket.Listener() {})
                        .get(5, TimeUnit.SECONDS));
        assertInstanceOf(WebSocketHandshakeException.class, ex.getCause());
        WebSocketHandshakeException handshakeEx = (WebSocketHandshakeException) ex.getCause();
        assertEquals(401, handshakeEx.getResponse().statusCode());
    }

    @Test
    void testWebSocketRejectsCrossOriginUpgrade() {
        URI wsUri = URI.create("ws://localhost:" + port + "/ws/aggregated-updates");
        ExecutionException ex = assertThrows(ExecutionException.class, () ->
                httpClient.newWebSocketBuilder()
                        .header("Authorization", basicAuth("testadmin", "testpassword"))
                        .header("Origin", "https://evil.example")
                        .buildAsync(wsUri, new WebSocket.Listener() {})
                        .get(5, TimeUnit.SECONDS));
        assertInstanceOf(WebSocketHandshakeException.class, ex.getCause());
        WebSocketHandshakeException handshakeEx = (WebSocketHandshakeException) ex.getCause();
        assertEquals(403, handshakeEx.getResponse().statusCode());
    }

    @Test
    void testWebSocketRejectsNullOriginUpgrade() {
        URI wsUri = URI.create("ws://localhost:" + port + "/ws/aggregated-updates");
        ExecutionException ex = assertThrows(ExecutionException.class, () ->
                httpClient.newWebSocketBuilder()
                        .header("Authorization", basicAuth("testadmin", "testpassword"))
                        .header("Origin", "null")
                        .buildAsync(wsUri, new WebSocket.Listener() {})
                        .get(5, TimeUnit.SECONDS));
        assertInstanceOf(WebSocketHandshakeException.class, ex.getCause());
        WebSocketHandshakeException handshakeEx = (WebSocketHandshakeException) ex.getCause();
        assertEquals(403, handshakeEx.getResponse().statusCode());
    }

    @Test
    void testWebSocketAuthenticatedSameOriginReceivesBroadcast() throws Exception {
        URI wsUri = URI.create("ws://localhost:" + port + "/ws/aggregated-updates");
        CompletableFuture<String> receivedMessage = new CompletableFuture<>();
        StringBuilder buffer = new StringBuilder();

        WebSocket ws = httpClient.newWebSocketBuilder()
                .header("Authorization", basicAuth("testadmin", "testpassword"))
                .header("Origin", "http://localhost:" + port)
                .buildAsync(wsUri, new WebSocket.Listener() {
                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        buffer.append(data);
                        if (last) {
                            receivedMessage.complete(buffer.toString());
                        }
                        webSocket.request(1);
                        return CompletableFuture.completedFuture(null);
                    }
                })
                .get(5, TimeUnit.SECONDS);

        try {
            producerTemplate.requestBody("direct:aggregate-data", null, AggregatedResponse.class);
            String payload = receivedMessage.get(5, TimeUnit.SECONDS);
            assertTrue(payload.contains("\"SUCCESS\""), "Expected SUCCESS status in broadcast payload");
            assertTrue(payload.contains("\"order-999\""), "Expected aggregated order data in broadcast payload");
        } finally {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "done").get(5, TimeUnit.SECONDS);
        }
    }
}
