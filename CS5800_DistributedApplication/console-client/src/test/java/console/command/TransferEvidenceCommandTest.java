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

class TransferEvidenceCommandTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void transferEvidenceSuccessfully() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();

        apiClient.response = objectMapper.readTree(
                """
                {
                    "evidenceId": 1,
                    "status": "ASSIGNED",
                    "assignedInvestigator": "Investigator B"
                }
                """
        );

        Scanner scanner = new Scanner("1\nInvestigator B\n");

        TransferEvidenceCommand command =
                new TransferEvidenceCommand(apiClient, scanner);

        String output = executeAndCaptureOutput(command);

        assertEquals(1, apiClient.requestedEvidenceId);
        assertEquals("Investigator B", apiClient.requestedInvestigator);

        assertTrue(output.contains("Evidence transferred successfully!"));
        assertTrue(output.contains("Investigator B"));
        assertTrue(output.contains("ASSIGNED"));
    }

    @Test
    void transferEvidenceHandlesApiFailure() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();
        apiClient.exception = new IOException("Transfer not allowed");

        Scanner scanner = new Scanner("1\nInvestigator B\n");

        TransferEvidenceCommand command =
                new TransferEvidenceCommand(apiClient, scanner);

        String output = executeAndCaptureOutput(command);

        assertEquals(1, apiClient.requestedEvidenceId);
        assertEquals("Investigator B", apiClient.requestedInvestigator);

        assertTrue(output.contains("Transfer failed"));
        assertTrue(output.contains("Transfer not allowed"));
    }

    private String executeAndCaptureOutput(
            TransferEvidenceCommand command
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
        private String requestedInvestigator;

        private JsonNode response;
        private IOException exception;

        @Override
        public JsonNode transferEvidence(
                int evidenceId,
                String newInvestigator
        ) throws IOException {

            this.requestedEvidenceId = evidenceId;
            this.requestedInvestigator = newInvestigator;

            if (exception != null) {
                throw exception;
            }

            return response;
        }
    }
}
