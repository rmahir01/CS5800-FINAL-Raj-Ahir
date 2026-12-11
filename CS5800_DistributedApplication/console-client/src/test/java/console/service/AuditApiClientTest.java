//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class AuditApiClientTest {

    private HttpServer server;
    private AuditApiClient apiClient;

    private String receivedMethod;
    private String receivedPath;

    private int responseStatus;
    private String responseBody;

    @BeforeEach
    void setUp() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress("localhost", 0), 0);

        server.createContext("/api/audit", exchange -> {

            receivedMethod = exchange.getRequestMethod();
            receivedPath = exchange.getRequestURI().getPath();

            byte[] response = responseBody.getBytes(
                    StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json");

            exchange.sendResponseHeaders(
                    responseStatus, response.length);

            exchange.getResponseBody().write(response);
            exchange.close();
        });

        server.start();

        String baseUrl = "http://localhost:"
                + server.getAddress().getPort()
                + "/api/audit";

        apiClient = new AuditApiClient(baseUrl);

        responseStatus = 200;

        responseBody = """
                [
                    {
                        "evidenceId": 1,
                        "eventType": "REGISTERED"
                    },
                    {
                        "evidenceId": 1,
                        "eventType": "ASSIGNED",
                        "newInvestigator": "Investigator A"
                    }
                ]
                """;
    }

    @AfterEach
    void tearDown() {

        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void getCustodyHistorySuccessfully() throws Exception {

        JsonNode result = apiClient.getCustodyHistory(1);

        assertEquals("GET", receivedMethod);
        assertEquals("/api/audit/1/history", receivedPath);

        assertTrue(result.isArray());
        assertEquals(2, result.size());

        assertEquals(
                "REGISTERED",
                result.get(0).get("eventType").asText()
        );

        assertEquals(
                "ASSIGNED",
                result.get(1).get("eventType").asText()
        );

        assertEquals(
                "Investigator A",
                result.get(1).get("newInvestigator").asText()
        );
    }

    @Test
    void getCustodyHistoryReturnsEmptyArray() throws Exception {

        responseBody = "[]";

        JsonNode result = apiClient.getCustodyHistory(2);

        assertEquals("GET", receivedMethod);
        assertEquals("/api/audit/2/history", receivedPath);

        assertTrue(result.isArray());
        assertEquals(0, result.size());
    }

    @Test
    void unsuccessfulHttpResponseThrowsException() {

        responseStatus = 404;
        responseBody = "{\"error\":\"Evidence history not found\"}";

        IOException exception = assertThrows(
                IOException.class,
                () -> apiClient.getCustodyHistory(999)
        );

        assertTrue(exception.getMessage().contains("HTTP 404"));
        assertTrue(exception.getMessage().contains(
                "Evidence history not found"));
    }
}
