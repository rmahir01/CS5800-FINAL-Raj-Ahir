//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.command;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import console.service.AuditApiClient;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ViewCustodyHistoryCommandTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void viewCustodyHistorySuccessfully() throws Exception {

        FakeAuditApiClient apiClient = new FakeAuditApiClient();

        apiClient.response = objectMapper.readTree(
                """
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
                """
        );

        Scanner scanner = new Scanner("1\n");

        ViewCustodyHistoryCommand command =
                new ViewCustodyHistoryCommand(apiClient, scanner);

        String output = executeAndCaptureOutput(command);

        assertEquals(1, apiClient.requestedEvidenceId);

        assertTrue(output.contains("Evidence Custody History:"));
        assertTrue(output.contains("REGISTERED"));
        assertTrue(output.contains("ASSIGNED"));
        assertTrue(output.contains("Investigator A"));
    }

    @Test
    void viewCustodyHistoryHandlesApiFailure() throws Exception {

        FakeAuditApiClient apiClient = new FakeAuditApiClient();
        apiClient.exception = new IOException("Audit Service unavailable");

        Scanner scanner = new Scanner("1\n");

        ViewCustodyHistoryCommand command =
                new ViewCustodyHistoryCommand(apiClient, scanner);

        String output = executeAndCaptureOutput(command);

        assertEquals(1, apiClient.requestedEvidenceId);

        assertTrue(output.contains("Could not retrieve custody history"));
        assertTrue(output.contains("Audit Service unavailable"));
    }

    private String executeAndCaptureOutput(
            ViewCustodyHistoryCommand command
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

    private static class FakeAuditApiClient extends AuditApiClient {

        private int requestedEvidenceId;
        private JsonNode response;
        private IOException exception;

        @Override
        public JsonNode getCustodyHistory(int evidenceId)
                throws IOException, InterruptedException {

            this.requestedEvidenceId = evidenceId;

            if (exception != null) {
                throw exception;
            }

            return response;
        }
    }
}
