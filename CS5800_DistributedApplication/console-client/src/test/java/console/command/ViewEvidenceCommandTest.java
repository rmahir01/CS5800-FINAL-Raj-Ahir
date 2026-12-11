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

class ViewEvidenceCommandTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void viewEvidenceSuccessfully() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();

        apiClient.response = objectMapper.readTree(
                """
                {
                    "evidenceId": 1,
                    "fileName": "sample-evidence.txt",
                    "status": "REGISTERED"
                }
                """
        );

        Scanner scanner = new Scanner("1\n");

        ViewEvidenceCommand command =
                new ViewEvidenceCommand(apiClient, scanner);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));
            command.execute();
        } finally {
            System.setOut(originalOutput);
        }

        assertEquals(1, apiClient.requestedEvidenceId);

        assertTrue(output.toString().contains("Evidence Details:"));
        assertTrue(output.toString().contains("sample-evidence.txt"));
        assertTrue(output.toString().contains("REGISTERED"));
    }

    @Test
    void viewEvidenceHandlesApiFailure() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();
        apiClient.exception = new IOException("Evidence not found");

        Scanner scanner = new Scanner("99\n");

        ViewEvidenceCommand command =
                new ViewEvidenceCommand(apiClient, scanner);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));
            command.execute();
        } finally {
            System.setOut(originalOutput);
        }

        assertEquals(99, apiClient.requestedEvidenceId);

        assertTrue(output.toString().contains(
                "Could not retrieve evidence"
        ));

        assertTrue(output.toString().contains("Evidence not found"));
    }

    private static class FakeEvidenceApiClient extends EvidenceApiClient {

        private int requestedEvidenceId;
        private JsonNode response;
        private IOException exception;

        @Override
        public JsonNode getEvidence(int evidenceId) throws IOException {

            this.requestedEvidenceId = evidenceId;

            if (exception != null) {
                throw exception;
            }

            return response;
        }
    }
}
