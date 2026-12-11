//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.command;

import part1.EscapeRoomFacade;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

//Command pattern: each menu action is represented by a Command object.

public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);
    private final Map<Integer, Command> commands = new LinkedHashMap<>();

    public ConsoleUI(EscapeRoomFacade facade) {
        commands.put(1, new RegisterRoomCommand(scanner, facade));
        commands.put(2, new RegisterTeamCommand(scanner, facade));
        commands.put(3, new CreateBookingCommand(scanner, facade));
        commands.put(4, new ChangeBookingCommand(scanner, facade, true));
        commands.put(5, new ChangeBookingCommand(scanner, facade, false));
        commands.put(6, new StartSessionCommand(scanner, facade));
        commands.put(7, new FinishSessionCommand(scanner, facade));
        commands.put(8, new ViewReportCommand(facade));
        commands.put(9, new ListDataCommand(facade));
    }

    public void run() {
        while (true) {
            System.out.println("\n=== ESCAPE ROOM MANAGEMENT ===");
            System.out.println(
                    "1 Register room\n" +
                            "2 Register customer team\n" +
                            "3 Create booking\n" +
                            "4 Confirm booking\n" +
                            "5 Cancel booking\n" +
                            "6 Start game session\n" +
                            "7 Finish game session\n" +
                            "8 View business report\n" +
                            "9 List rooms, teams and bookings\n" +
                            "0 Exit"
            );

            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Goodbye.");
                return;
            }

            try {
                int n = Integer.parseInt(choice);
                Command command = commands.get(n);

                if (command == null) {
                    System.out.println("Choose a number from 0 to 9.");
                } else {
                    command.execute();
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static String ask(Scanner s, String label) {
        System.out.print(label);
        return s.nextLine().trim();
    }
}