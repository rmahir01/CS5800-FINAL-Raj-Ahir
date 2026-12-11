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

class RegisterEvidenceCommandTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void registerEvidenceSuccessfully() throws Exception {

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

        Scanner scanner = new Scanner(
                "sample-evidence.txt\nSample evidence\nC:\\evidence.txt\n"
        );

        RegisterEvidenceCommand command =
                new RegisterEvidenceCommand(apiClient, scanner);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));
            command.execute();
        } finally {
            System.setOut(originalOutput);
        }

        assertEquals("sample-evidence.txt", apiClient.fileName);
        assertEquals("Sample evidence", apiClient.description);
        assertEquals("C:\\evidence.txt", apiClient.filePath);

        assertTrue(output.toString().contains(
                "Evidence registered successfully!"
        ));

        assertTrue(output.toString().contains("REGISTERED"));
    }

    @Test
    void registerEvidenceHandlesApiFailure() throws Exception {

        FakeEvidenceApiClient apiClient = new FakeEvidenceApiClient();
        apiClient.exception = new IOException("Service unavailable");

        Scanner scanner = new Scanner(
                "sample-evidence.txt\nSample evidence\nC:\\evidence.txt\n"
        );

        RegisterEvidenceCommand command =
                new RegisterEvidenceCommand(apiClient, scanner);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));
            command.execute();
        } finally {
            System.setOut(originalOutput);
        }

        assertTrue(output.toString().contains("Registration failed"));
        assertTrue(output.toString().contains("Service unavailable"));
    }

    private static class FakeEvidenceApiClient extends EvidenceApiClient {

        private String fileName;
        private String description;
        private String filePath;

        private JsonNode response;
        private IOException exception;

        @Override
        public JsonNode registerEvidence(
                String fileName,
                String description,
                String filePath
        ) throws IOException {

            this.fileName = fileName;
            this.description = description;
            this.filePath = filePath;

            if (exception != null) {
                throw exception;
            }

            return response;
        }
    }
}
