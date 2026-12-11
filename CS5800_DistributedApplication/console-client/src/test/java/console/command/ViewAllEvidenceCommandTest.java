//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.command;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import console.service.EvidenceApiClient;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class ViewAllEvidenceCommandTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void viewAllEvidenceSuccessfully() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();

        apiClient.response = objectMapper.readTree(
                """
                [
                    {
                        "evidenceId": 1,
                        "fileName": "evidence-one.txt",
                        "status": "REGISTERED"
                    },
                    {
                        "evidenceId": 2,
                        "fileName": "evidence-two.txt",
                        "status": "ASSIGNED"
                    }
                ]
                """
        );

        ViewAllEvidenceCommand command =
                new ViewAllEvidenceCommand(apiClient);

        String output = executeAndCaptureOutput(command);

        assertTrue(apiClient.requested);
        assertTrue(output.contains("Registered Evidence:"));
        assertTrue(output.contains("evidence-one.txt"));
        assertTrue(output.contains("evidence-two.txt"));
    }

    @Test
    void viewAllEvidenceReturnsEmptyList() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();

        apiClient.response = objectMapper.readTree("[]");

        ViewAllEvidenceCommand command =
                new ViewAllEvidenceCommand(apiClient);

        String output = executeAndCaptureOutput(command);

        assertTrue(apiClient.requested);
        assertTrue(output.contains("Registered Evidence:"));

        // Confirm the fake API returned an empty JSON array.
        assertNotNull(apiClient.response);
        assertTrue(apiClient.response.isArray());
        assertEquals(0, apiClient.response.size());
    }

    @Test
    void viewAllEvidenceHandlesApiFailure() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();
        apiClient.exception = new IOException("Service unavailable");

        ViewAllEvidenceCommand command =
                new ViewAllEvidenceCommand(apiClient);

        String output = executeAndCaptureOutput(command);

        assertTrue(output.contains("Could not retrieve evidence"));
        assertTrue(output.contains("Service unavailable"));
    }

    private String executeAndCaptureOutput(
            ViewAllEvidenceCommand command
    ) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));
            command.execute();
        } finally {
            System.setOut(originalOutput);
        }

        return output.toString();
    }

    private static class FakeEvidenceApiClient extends EvidenceApiClient {

        private boolean requested;
        private JsonNode response;
        private IOException exception;

        @Override
        public JsonNode getAllEvidence() throws IOException {

            requested = true;

            if (exception != null) {
                throw exception;
            }

            return response;
        }
    }
}
