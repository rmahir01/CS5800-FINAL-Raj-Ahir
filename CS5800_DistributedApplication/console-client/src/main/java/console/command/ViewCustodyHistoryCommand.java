//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.command;

import console.service.AuditApiClient;

import java.util.Scanner;

public class ViewCustodyHistoryCommand implements Command {

    private final AuditApiClient auditApiClient;
    private final Scanner scanner;

    public ViewCustodyHistoryCommand(
            AuditApiClient auditApiClient,
            Scanner scanner
    ) {
        this.auditApiClient = auditApiClient;
        this.scanner = scanner;
    }

    @Override
    public void execute() {

        try {
            System.out.print("Enter evidence ID: ");
            int evidenceId = Integer.parseInt(scanner.nextLine());

            var response =
                    auditApiClient.getCustodyHistory(evidenceId);

            System.out.println("\nEvidence Custody History:");
            System.out.println(response.toPrettyString());

        } catch (Exception e) {
            System.out.println("Could not retrieve custody history: "
                    + e.getMessage());
        }
    }
}