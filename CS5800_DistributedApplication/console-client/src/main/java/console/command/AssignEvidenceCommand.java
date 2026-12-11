//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.command;

import console.service.EvidenceApiClient;

import java.util.Scanner;

public class AssignEvidenceCommand implements Command {

    private final EvidenceApiClient evidenceApiClient;
    private final Scanner scanner;

    public AssignEvidenceCommand(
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

            System.out.print("Enter investigator name: ");
            String investigator = scanner.nextLine();

            var response = evidenceApiClient.assignEvidence(
                    evidenceId,
                    investigator
            );

            System.out.println("\nEvidence assigned successfully!");
            System.out.println(response.toPrettyString());

        } catch (Exception e) {
            System.out.println("Assignment failed: " + e.getMessage());
        }
    }
}