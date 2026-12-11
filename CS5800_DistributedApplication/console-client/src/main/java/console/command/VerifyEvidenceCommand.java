//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.command;

import console.service.EvidenceApiClient;

import java.util.Scanner;

public class VerifyEvidenceCommand implements Command {

    private final EvidenceApiClient evidenceApiClient;
    private final Scanner scanner;

    public VerifyEvidenceCommand(
            EvidenceApiClient evidenceApiClient,
            Scanner scanner
    ) {
        this.evidenceApiClient = evidenceApiClient;
        this.scanner = scanner;
    }

    @Override
    public void execute() {

        try {
            System.out.print("Enter evidence ID: ");
            int evidenceId = Integer.parseInt(scanner.nextLine());

            var response = evidenceApiClient.verifyEvidence(evidenceId);

            System.out.println("\nIntegrity Verification Result:");
            System.out.println(response.toPrettyString());

        } catch (Exception e) {
            System.out.println("Verification failed: " + e.getMessage());
        }
    }
}