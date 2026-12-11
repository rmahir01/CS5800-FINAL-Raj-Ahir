//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.command;

import console.service.EvidenceApiClient;

import java.util.Scanner;

public class RegisterEvidenceCommand implements Command {

    private final EvidenceApiClient evidenceApiClient;
    private final Scanner scanner;

    public RegisterEvidenceCommand(
            EvidenceApiClient evidenceApiClient,
            Scanner scanner
    ) {
        this.evidenceApiClient = evidenceApiClient;
        this.scanner = scanner;
    }

    @Override
    public void execute() {

        try {
            System.out.print("Enter file name: ");
            String fileName = scanner.nextLine();

            System.out.print("Enter description: ");
            String description = scanner.nextLine();

            System.out.print("Enter evidence file path: ");
            String filePath = scanner.nextLine();

            var response = evidenceApiClient.registerEvidence(
                    fileName,
                    description,
                    filePath
            );

            System.out.println("\nEvidence registered successfully!");
            System.out.println(response.toPrettyString());

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }
}