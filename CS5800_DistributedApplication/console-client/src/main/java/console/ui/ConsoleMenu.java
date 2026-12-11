//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.ui;

import console.command.*;
import console.service.AuditApiClient;
import console.service.EvidenceApiClient;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ConsoleMenu {

    private final Scanner scanner;
    private final Map<Integer, Command> commands;

    public ConsoleMenu() {

        scanner = new Scanner(System.in);
        commands = new HashMap<>();

        EvidenceApiClient evidenceApiClient =
                new EvidenceApiClient();

        AuditApiClient auditApiClient =
                new AuditApiClient();

        commands.put(1, new RegisterEvidenceCommand(
                evidenceApiClient, scanner));

        commands.put(2, new ViewEvidenceCommand(
                evidenceApiClient, scanner));

        commands.put(3, new ViewAllEvidenceCommand(
                evidenceApiClient));

        commands.put(4, new AssignEvidenceCommand(
                evidenceApiClient, scanner));

        commands.put(5, new TransferEvidenceCommand(
                evidenceApiClient, scanner));

        commands.put(6, new VerifyEvidenceCommand(
                evidenceApiClient, scanner));

        commands.put(7, new MalwareCheckCommand(
                evidenceApiClient, scanner));

        commands.put(8, new ViewCustodyHistoryCommand(
                auditApiClient, scanner));
    }

    public void start() {

        boolean running = true;

        while (running) {

            displayMenu();

            System.out.print("Select an option: ");
            String input = scanner.nextLine();

            try {
                int choice = Integer.parseInt(input);

                if (choice == 0) {
                    running = false;
                    System.out.println("Exiting application...");
                } else {
                    Command command = commands.get(choice);

                    if (command == null) {
                        System.out.println("Invalid menu option.");
                    } else {
                        command.execute();
                    }
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }

            System.out.println();
        }
    }

    private void displayMenu() {

        System.out.println("======================================");
        System.out.println(" DISTRIBUTED DIGITAL EVIDENCE SYSTEM");
        System.out.println("======================================");
        System.out.println("1. Register Evidence");
        System.out.println("2. View Evidence");
        System.out.println("3. View All Evidence");
        System.out.println("4. Assign Evidence");
        System.out.println("5. Transfer Evidence");
        System.out.println("6. Verify Evidence Integrity");
        System.out.println("7. Check MalwareBazaar");
        System.out.println("8. View Custody History");
        System.out.println("0. Exit");
        System.out.println("======================================");
    }
}