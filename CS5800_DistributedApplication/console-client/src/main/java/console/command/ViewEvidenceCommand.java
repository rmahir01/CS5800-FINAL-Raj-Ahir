//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.command;

import console.service.EvidenceApiClient;

import java.util.Scanner;

public class ViewEvidenceCommand implements Command {

    private final EvidenceApiClient evidenceApiClient;
    private final Scanner scanner;

    public ViewEvidenceCommand(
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

            var response = evidenceApiClient.getEvidence(evidenceId);

            System.out.println("\nEvidence Details:");
            System.out.println(response.toPrettyString());

        } catch (Exception e) {
            System.out.println("Could not retrieve evidence: " + e.getMessage());
        }
    }
}