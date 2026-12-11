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

class AssignEvidenceCommandTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void assignEvidenceSuccessfully() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();

        apiClient.response = objectMapper.readTree(
                """
                {
                    "evidenceId": 1,
                    "status": "ASSIGNED",
                    "assignedInvestigator": "Investigator A"
                }
                """
        );

        Scanner scanner = new Scanner("1\nInvestigator A\n");

        AssignEvidenceCommand command =
                new AssignEvidenceCommand(apiClient, scanner);

        String output = executeAndCaptureOutput(command);

        assertEquals(1, apiClient.requestedEvidenceId);
        assertEquals("Investigator A", apiClient.requestedInvestigator);

        assertTrue(output.contains("Evidence assigned successfully!"));
        assertTrue(output.contains("Investigator A"));
        assertTrue(output.contains("ASSIGNED"));
    }

    @Test
    void assignEvidenceHandlesApiFailure() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();
        apiClient.exception = new IOException("Evidence not found");

        Scanner scanner = new Scanner("99\nInvestigator A\n");

        AssignEvidenceCommand command =
                new AssignEvidenceCommand(apiClient, scanner);

        String output = executeAndCaptureOutput(command);

        assertEquals(99, apiClient.requestedEvidenceId);
        assertEquals("Investigator A", apiClient.requestedInvestigator);

        assertTrue(output.contains("Assignment failed"));
        assertTrue(output.contains("Evidence not found"));
    }

    private String executeAndCaptureOutput(
            AssignEvidenceCommand command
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
        public JsonNode assignEvidence(
                int evidenceId,
                String investigator
        ) throws IOException {

            this.requestedEvidenceId = evidenceId;
            this.requestedInvestigator = investigator;

            if (exception != null) {
                throw exception;
            }

            return response;
        }
    }
}
