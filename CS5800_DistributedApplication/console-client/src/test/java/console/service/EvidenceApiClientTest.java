//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class EvidenceApiClientTest {

    private HttpServer server;
    private EvidenceApiClient apiClient;

    private String receivedMethod;
    private String receivedPath;
    private String receivedBody;

    private int responseStatus;
    private String responseBody;

    @BeforeEach
    void setUp() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress("localhost", 0), 0);

        server.createContext("/api/evidence", exchange -> {

            receivedMethod = exchange.getRequestMethod();
            receivedPath = exchange.getRequestURI().getPath();

            receivedBody = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            byte[] response = responseBody.getBytes(
                    StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json");

            exchange.sendResponseHeaders(responseStatus, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });

        server.start();

        String baseUrl = "http://localhost:"
                + server.getAddress().getPort()
                + "/api/evidence";

        apiClient = new EvidenceApiClient(baseUrl);

        responseStatus = 200;
        responseBody = "{\"success\":true}";
    }

    @AfterEach
    void tearDown() {

        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void registerEvidenceSendsPostRequest() throws Exception {

        JsonNode result = apiClient.registerEvidence(
                "evidence.txt",
                "Sample evidence",
                "C:\\evidence.txt"
        );

        assertEquals("POST", receivedMethod);
        assertEquals("/api/evidence", receivedPath);

        JsonNode request = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(receivedBody);

        assertEquals("evidence.txt", request.get("fileName").asText());
        assertEquals("Sample evidence", request.get("description").asText());
        assertEquals("C:\\evidence.txt", request.get("filePath").asText());

        assertTrue(result.get("success").asBoolean());
    }

    @Test
    void getEvidenceSendsGetRequest() throws Exception {

        JsonNode result = apiClient.getEvidence(5);

        assertEquals("GET", receivedMethod);
        assertEquals("/api/evidence/5", receivedPath);
        assertTrue(result.get("success").asBoolean());
    }

    @Test
    void getAllEvidenceSendsGetRequest() throws Exception {

        apiClient.getAllEvidence();

        assertEquals("GET", receivedMethod);
        assertEquals("/api/evidence", receivedPath);
    }

    @Test
    void assignEvidenceSendsPostRequest() throws Exception {

        apiClient.assignEvidence(5, "Investigator A");

        assertEquals("POST", receivedMethod);
        assertEquals("/api/evidence/5/assign", receivedPath);

        JsonNode request = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(receivedBody);

        assertEquals("Investigator A",
                request.get("investigator").asText());
    }

    @Test
    void transferEvidenceSendsPostRequest() throws Exception {

        apiClient.transferEvidence(5, "Investigator B");

        assertEquals("POST", receivedMethod);
        assertEquals("/api/evidence/5/transfer", receivedPath);

        JsonNode request = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(receivedBody);

        assertEquals("Investigator B",
                request.get("investigator").asText());
    }

    @Test
    void verifyEvidenceSendsPostRequest() throws Exception {

        apiClient.verifyEvidence(5);

        assertEquals("POST", receivedMethod);
        assertEquals("/api/evidence/5/verify", receivedPath);

        JsonNode request = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(receivedBody);

        assertTrue(request.isEmpty());
    }

    @Test
    void checkMalwareSendsGetRequest() throws Exception {

        apiClient.checkMalware(5);

        assertEquals("GET", receivedMethod);
        assertEquals("/api/evidence/5/malware-check", receivedPath);
    }

    @Test
    void unsuccessfulHttpResponseThrowsException() {

        responseStatus = 404;
        responseBody = "{\"error\":\"Evidence not found\"}";

        IOException exception = assertThrows(
                IOException.class,
                () -> apiClient.getEvidence(999)
        );

        assertTrue(exception.getMessage().contains("HTTP 404"));
        assertTrue(exception.getMessage().contains("Evidence not found"));
    }
}
