//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class EvidenceApiClient {

    private static final String DEFAULT_BASE_URL =
            "http://localhost:8081/api/evidence";

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    // Constructor used by the actual application.
    public EvidenceApiClient() {
        this(DEFAULT_BASE_URL);
    }

    // Constructor used by unit tests.
    EvidenceApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public JsonNode registerEvidence(
            String fileName,
            String description,
            String filePath
    ) throws IOException, InterruptedException {

        Map<String, String> requestBody = Map.of(
                "fileName", fileName,
                "description", description,
                "filePath", filePath
        );

        return sendPost(baseUrl, requestBody);
    }

    public JsonNode getEvidence(int evidenceId)
            throws IOException, InterruptedException {

        return sendGet(baseUrl + "/" + evidenceId);
    }

    public JsonNode getAllEvidence()
            throws IOException, InterruptedException {

        return sendGet(baseUrl);
    }

    public JsonNode assignEvidence(
            int evidenceId,
            String investigator
    ) throws IOException, InterruptedException {

        Map<String, String> requestBody =
                Map.of("investigator", investigator);

        return sendPost(
                baseUrl + "/" + evidenceId + "/assign",
                requestBody
        );
    }

    public JsonNode transferEvidence(
            int evidenceId,
            String newInvestigator
    ) throws IOException, InterruptedException {

        Map<String, String> requestBody =
                Map.of("investigator", newInvestigator);

        return sendPost(
                baseUrl + "/" + evidenceId + "/transfer",
                requestBody
        );
    }

    public JsonNode verifyEvidence(int evidenceId)
            throws IOException, InterruptedException {

        return sendPost(
                baseUrl + "/" + evidenceId + "/verify",
                Map.of()
        );
    }

    public JsonNode checkMalware(int evidenceId)
            throws IOException, InterruptedException {

        return sendGet(
                baseUrl + "/" + evidenceId + "/malware-check"
        );
    }

    private JsonNode sendGet(String url)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return sendRequest(request);
    }

    private JsonNode sendPost(
            String url,
            Object body
    ) throws IOException, InterruptedException {

        String json = objectMapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return sendRequest(request);
    }

    private JsonNode sendRequest(HttpRequest request)
            throws IOException, InterruptedException {

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new IOException(
                    "Evidence Service returned HTTP "
                            + response.statusCode()
                            + ": "
                            + response.body()
            );
        }

        return objectMapper.readTree(response.body());
    }
}
