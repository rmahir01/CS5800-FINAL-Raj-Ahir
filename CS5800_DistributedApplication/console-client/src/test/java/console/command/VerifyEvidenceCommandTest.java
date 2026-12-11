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
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class VerifyEvidenceCommandTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void verifyEvidenceSuccessfully() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();

        apiClient.response = objectMapper.readTree(
                """
                {
                    "evidenceId": 1,
                    "originalHash": "abc123",
                    "currentHash": "abc123",
                    "integrityVerified": true
                }
                """
        );

        Scanner scanner = new Scanner("1\n");

        VerifyEvidenceCommand command =
                new VerifyEvidenceCommand(apiClient, scanner);

        String output = executeAndCaptureOutput(command);

        assertEquals(1, apiClient.requestedEvidenceId);

        assertTrue(output.contains("Integrity Verification Result:"));
        assertTrue(output.contains("integrityVerified"));
        assertTrue(output.contains("true"));
    }

    @Test
    void verifyEvidenceHandlesApiFailure() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();
        apiClient.exception = new IOException("Evidence file unavailable");

        Scanner scanner = new Scanner("1\n");

        VerifyEvidenceCommand command =
                new VerifyEvidenceCommand(apiClient, scanner);

        String output = executeAndCaptureOutput(command);

        assertEquals(1, apiClient.requestedEvidenceId);

        assertTrue(output.contains("Verification failed"));
        assertTrue(output.contains("Evidence file unavailable"));
    }

    private String executeAndCaptureOutput(
            VerifyEvidenceCommand command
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

        private int requestedEvidenceId;
        private JsonNode response;
        private IOException exception;

        @Override
        public JsonNode verifyEvidence(int evidenceId) throws IOException {

            this.requestedEvidenceId = evidenceId;

            if (exception != null) {
                throw exception;
            }

            return response;
        }
    }
}
