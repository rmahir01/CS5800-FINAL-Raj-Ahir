
package acceptance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class EvidenceAcceptanceTest {

    private static final String EVIDENCE_URL =
            "http://localhost:8081/api/evidence";

    private static final String AUDIT_URL =
            "http://localhost:8082/api/audit";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @TempDir
    Path tempDirectory;

    // =====================================================
    // ACCEPTANCE TEST 1
    // Evidence Registration and Initial Integrity Verification
    // =====================================================

    @Test
    void registerEvidenceAndVerifyCompleteWorkflow() throws Exception {

        // STEP 1: Create a temporary evidence file.
        Path evidenceFile =
                tempDirectory.resolve("registration-test-evidence.txt");

        Files.writeString(
                evidenceFile,
                "Registration acceptance testing sample.",
                StandardCharsets.UTF_8
        );

        String expectedHash = calculateSha256(evidenceFile);

        // STEP 2: Register evidence through the REST API.
        String registrationBody = objectMapper.writeValueAsString(
                new RegisterEvidenceRequest(
                        "registration-test-evidence.txt",
                        "Evidence for registration acceptance testing",
                        evidenceFile.toAbsolutePath().toString()
                )
        );

        HttpResponse<String> registrationResponse =
                sendPost(EVIDENCE_URL, registrationBody);

        assertTrue(
                isSuccessful(registrationResponse.statusCode()),
                "Registration failed: " + registrationResponse.body()
        );

        JsonNode registeredEvidence =
                objectMapper.readTree(registrationResponse.body());

        int evidenceId =
                registeredEvidence.get("evidenceId").asInt();

        assertTrue(evidenceId > 0);

        assertEquals(
                expectedHash,
                registeredEvidence.get("originalHash").asText()
        );

        assertEquals(
                "REGISTERED",
                registeredEvidence.get("status").asText()
        );

        // STEP 3: Retrieve evidence from the database.
        HttpResponse<String> retrievalResponse =
                sendGet(EVIDENCE_URL + "/" + evidenceId);

        assertEquals(200, retrievalResponse.statusCode());

        JsonNode retrievedEvidence =
                objectMapper.readTree(retrievalResponse.body());

        assertEquals(
                evidenceId,
                retrievedEvidence.get("evidenceId").asInt()
        );

        assertEquals(
                expectedHash,
                retrievedEvidence.get("originalHash").asText()
        );

        // STEP 4: Verify original file integrity.
        HttpResponse<String> verificationResponse =
                sendPost(
                        EVIDENCE_URL + "/" + evidenceId + "/verify",
                        "{}"
                );

        assertTrue(
                isSuccessful(verificationResponse.statusCode()),
                "Integrity verification failed."
        );

        JsonNode verification =
                objectMapper.readTree(verificationResponse.body());

        assertTrue(
                verification.get("integrityVerified").asBoolean()
        );

        // STEP 5: Verify RabbitMQ registration event delivery.
        JsonNode history =
                waitForEvent(evidenceId, "REGISTERED");

        assertTrue(history.isArray());

        System.out.println("Registration Acceptance Test Successful!");
        System.out.println("Evidence ID: " + evidenceId);
        System.out.println("SHA-256 verification: PASSED");
        System.out.println("RabbitMQ registration event: PASSED");
    }

    // =====================================================
    // ACCEPTANCE TEST 2
    // Complete Evidence Custody Lifecycle
    // =====================================================

    @Test
    void completeEvidenceCustodyLifecycle() throws Exception {

        // STEP 1: Create a temporary evidence file.
        Path evidenceFile =
                tempDirectory.resolve("lifecycle-test-evidence.txt");

        Files.writeString(
                evidenceFile,
                "Digital evidence acceptance testing sample.",
                StandardCharsets.UTF_8
        );

        String expectedHash = calculateSha256(evidenceFile);

        // STEP 2: Register evidence.
        String registrationBody = objectMapper.writeValueAsString(
                new RegisterEvidenceRequest(
                        "lifecycle-test-evidence.txt",
                        "Evidence created for automated lifecycle testing",
                        evidenceFile.toAbsolutePath().toString()
                )
        );

        HttpResponse<String> registrationResponse =
                sendPost(EVIDENCE_URL, registrationBody);

        assertTrue(
                isSuccessful(registrationResponse.statusCode()),
                "Registration failed: " + registrationResponse.body()
        );

        JsonNode registeredEvidence =
                objectMapper.readTree(registrationResponse.body());

        int evidenceId =
                registeredEvidence.get("evidenceId").asInt();

        assertTrue(evidenceId > 0);

        assertEquals(
                expectedHash,
                registeredEvidence.get("originalHash").asText()
        );

        assertEquals(
                "REGISTERED",
                registeredEvidence.get("status").asText()
        );

        // STEP 3: Retrieve evidence.
        HttpResponse<String> retrievalResponse =
                sendGet(EVIDENCE_URL + "/" + evidenceId);

        assertEquals(200, retrievalResponse.statusCode());

        JsonNode retrievedEvidence =
                objectMapper.readTree(retrievalResponse.body());

        assertEquals(
                evidenceId,
                retrievedEvidence.get("evidenceId").asInt()
        );

        // STEP 4: Verify initial integrity.
        HttpResponse<String> verificationResponse =
                sendPost(
                        EVIDENCE_URL + "/" + evidenceId + "/verify",
                        "{}"
                );

        assertTrue(
                isSuccessful(verificationResponse.statusCode())
        );

        JsonNode verification =
                objectMapper.readTree(verificationResponse.body());

        assertTrue(
                verification.get("integrityVerified").asBoolean()
        );

        // STEP 5: Wait for registration event.
        waitForEvent(evidenceId, "REGISTERED");

        // STEP 6: Assign evidence to Investigator A.
        String assignmentBody = objectMapper.writeValueAsString(
                new InvestigatorRequest("Investigator A")
        );

        HttpResponse<String> assignmentResponse =
                sendPost(
                        EVIDENCE_URL + "/" + evidenceId + "/assign",
                        assignmentBody
                );

        assertTrue(
                isSuccessful(assignmentResponse.statusCode()),
                "Assignment failed: " + assignmentResponse.body()
        );

        JsonNode assignedEvidence =
                objectMapper.readTree(assignmentResponse.body());

        assertEquals(
                "ASSIGNED",
                assignedEvidence.get("status").asText()
        );

        assertEquals(
                "Investigator A",
                assignedEvidence.get("assignedInvestigator").asText()
        );

        // STEP 7: Wait for assignment event.
        waitForEvent(evidenceId, "ASSIGNED");

        // STEP 8: Transfer evidence to Investigator B.
        String transferBody = objectMapper.writeValueAsString(
                new InvestigatorRequest("Investigator B")
        );

        HttpResponse<String> transferResponse =
                sendPost(
                        EVIDENCE_URL + "/" + evidenceId + "/transfer",
                        transferBody
                );

        assertTrue(
                isSuccessful(transferResponse.statusCode()),
                "Transfer failed: " + transferResponse.body()
        );

        JsonNode transferredEvidence =
                objectMapper.readTree(transferResponse.body());

        assertEquals(
                "Investigator B",
                transferredEvidence.get("assignedInvestigator").asText()
        );

        assertEquals(
                "ASSIGNED",
                transferredEvidence.get("status").asText()
        );

        // STEP 9: Wait for transfer event.
        waitForEvent(evidenceId, "TRANSFERRED");

        // STEP 10: Verify complete custody history.
        JsonNode history = getCustodyHistory(evidenceId);

        assertTrue(history.isArray());
        assertEquals(3, history.size());

        assertEquals(
                "REGISTERED",
                history.get(0).path("eventType").asText()
        );

        assertEquals(
                "ASSIGNED",
                history.get(1).path("eventType").asText()
        );

        assertEquals(
                "TRANSFERRED",
                history.get(2).path("eventType").asText()
        );

        // STEP 11: Modify the evidence file.
        Files.writeString(
                evidenceFile,
                "\nThis file was modified during acceptance testing.",
                StandardCharsets.UTF_8,
                StandardOpenOption.APPEND
        );

        // STEP 12: Verify modification detection.
        HttpResponse<String> modifiedVerificationResponse =
                sendPost(
                        EVIDENCE_URL + "/" + evidenceId + "/verify",
                        "{}"
                );

        assertTrue(
                isSuccessful(modifiedVerificationResponse.statusCode()),
                "Modified-file verification request failed."
        );

        JsonNode modifiedVerification =
                objectMapper.readTree(
                        modifiedVerificationResponse.body()
                );

        assertFalse(
                modifiedVerification.get("integrityVerified").asBoolean(),
                "The system should detect file modification."
        );

        assertNotEquals(
                modifiedVerification.get("originalHash").asText(),
                modifiedVerification.get("currentHash").asText()
        );

        System.out.println("Complete Custody Lifecycle Successful!");
        System.out.println("Evidence ID: " + evidenceId);
        System.out.println("Registration: PASSED");
        System.out.println("Assignment: PASSED");
        System.out.println("Transfer: PASSED");
        System.out.println("Custody History: PASSED");
        System.out.println("Modified File Detection: PASSED");
    }

    // =====================================================
    // ACCEPTANCE TEST 3
    // MalwareBazaar Hash Lookup
    // =====================================================

    @Test
    void malwareBazaarHashLookupSuccessfully() throws Exception {

        // STEP 1: Create a temporary evidence file.
        Path evidenceFile =
                tempDirectory.resolve("malware-check-evidence.txt");

        Files.writeString(
                evidenceFile,
                "MalwareBazaar acceptance testing sample.",
                StandardCharsets.UTF_8
        );

        String expectedHash = calculateSha256(evidenceFile);

        // STEP 2: Register evidence.
        String registrationBody = objectMapper.writeValueAsString(
                new RegisterEvidenceRequest(
                        "malware-check-evidence.txt",
                        "Evidence for MalwareBazaar acceptance testing",
                        evidenceFile.toAbsolutePath().toString()
                )
        );

        HttpResponse<String> registrationResponse =
                sendPost(EVIDENCE_URL, registrationBody);

        assertTrue(
                isSuccessful(registrationResponse.statusCode()),
                "Registration failed: " + registrationResponse.body()
        );

        JsonNode registeredEvidence =
                objectMapper.readTree(registrationResponse.body());

        int evidenceId =
                registeredEvidence.get("evidenceId").asInt();

        assertTrue(evidenceId > 0);

        assertEquals(
                expectedHash,
                registeredEvidence.get("originalHash").asText()
        );

        // STEP 3: Request MalwareBazaar hash lookup.
        HttpResponse<String> malwareResponse =
                sendGet(
                        EVIDENCE_URL + "/" + evidenceId + "/malware-check"
                );

        assertTrue(
                isSuccessful(malwareResponse.statusCode()),
                "MalwareBazaar lookup failed: " + malwareResponse.body()
        );

        // STEP 4: Validate the response.
        JsonNode malwareResult =
                objectMapper.readTree(malwareResponse.body());

        assertEquals(
                evidenceId,
                malwareResult.get("evidenceId").asInt()
        );

        assertEquals(
                expectedHash,
                malwareResult.get("hash").asText()
        );

        assertTrue(
                malwareResult.has("knownMalware"),
                "Malware lookup result is missing knownMalware."
        );

        assertTrue(
                malwareResult.get("knownMalware").isBoolean(),
                "knownMalware should contain a boolean result."
        );

        System.out.println("MalwareBazaar Acceptance Test Successful!");
        System.out.println("Evidence ID: " + evidenceId);
        System.out.println("SHA-256 hash lookup: PASSED");
        System.out.println(
                "Known malware: "
                        + malwareResult.get("knownMalware").asBoolean()
        );
    }

    // =====================================================
    // HELPER METHODS
    // =====================================================

    private JsonNode waitForEvent(
            int evidenceId,
            String expectedEvent
    ) throws Exception {

        long deadline = System.currentTimeMillis() + 15000;

        while (System.currentTimeMillis() < deadline) {

            JsonNode history = getCustodyHistory(evidenceId);

            for (JsonNode event : history) {

                if (expectedEvent.equals(
                        event.path("eventType").asText())) {

                    return history;
                }
            }

            Thread.sleep(250);
        }

        fail(
                expectedEvent
                        + " event was not received by Audit Service "
                        + "within 15 seconds."
        );

        return null;
    }

    private JsonNode getCustodyHistory(int evidenceId)
            throws Exception {

        HttpResponse<String> response =
                sendGet(AUDIT_URL + "/" + evidenceId + "/history");

        assertEquals(
                200,
                response.statusCode(),
                "Could not retrieve custody history."
        );

        return objectMapper.readTree(response.body());
    }

    private HttpResponse<String> sendGet(String url)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private HttpResponse<String> sendPost(
            String url,
            String body
    ) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        return httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private boolean isSuccessful(int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }

    private String calculateSha256(Path file) throws Exception {

        byte[] fileBytes = Files.readAllBytes(file);

        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(fileBytes);

        return HexFormat.of().formatHex(hash);
    }

    // =====================================================
    // REQUEST RECORDS
    // =====================================================

    private record RegisterEvidenceRequest(
            String fileName,
            String description,
            String filePath
    ) {}

    private record InvestigatorRequest(
            String investigator
    ) {}
}
