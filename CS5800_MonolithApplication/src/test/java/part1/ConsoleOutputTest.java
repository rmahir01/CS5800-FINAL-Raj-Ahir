//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import part1.command.*;
import part1.model.Booking;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleOutputTest {

    private EscapeRoomFacade facade;

    private ByteArrayOutputStream output;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() throws Exception {

        TestDatabaseSupport.clearDatabase();

        facade = new EscapeRoomFacade();

        output = new ByteArrayOutputStream();
        originalOut = System.out;

        System.setOut(new PrintStream(output));
    }

    private String printedOutput() {
        return output.toString();
    }

    // ==========================================
    // REGISTER ROOM COMMAND
    // ==========================================

    @Test
    void shouldPrintRoomRegistrationMessage() {

        Scanner scanner = new Scanner(
                "Haunted Mansion\nHard\n50\n"
        );

        RegisterRoomCommand command =
                new RegisterRoomCommand(scanner, facade);

        command.execute();

        assertTrue(
                printedOutput().contains("Room name:")
        );

        assertTrue(
                printedOutput().contains("Room registered. ID:")
        );
    }

    // ==========================================
    // REGISTER TEAM COMMAND
    // ==========================================

    @Test
    void shouldPrintTeamRegistrationMessage() {

        Scanner scanner = new Scanner(
                "The Explorers\n4\n"
        );

        RegisterTeamCommand command =
                new RegisterTeamCommand(scanner, facade);

        command.execute();

        assertTrue(
                printedOutput().contains("Team name:")
        );

        assertTrue(
                printedOutput().contains("Team registered. ID:")
        );
    }

    // ==========================================
    // CREATE BOOKING COMMAND
    // ==========================================

    @Test
    void shouldPrintBookingCreationMessage() {

        var room = facade.registerRoom(
                "Space Adventure",
                "Medium",
                40.0
        );

        var team = facade.registerTeam(
                "Code Breakers",
                5
        );

        String date = TestDatabaseSupport.futureDate(10);

        Scanner scanner = new Scanner(
                room.id() + "\n" +
                        team.id() + "\n" +
                        date + "\n" +
                        "3\n"
        );

        CreateBookingCommand command =
                new CreateBookingCommand(scanner, facade);

        command.execute();

        assertTrue(
                printedOutput().contains("Booking created.")
        );

        assertTrue(
                printedOutput().contains("Status: PENDING")
        );

        assertTrue(
                printedOutput().contains("Price: $120.00")
        );
    }

    // ==========================================
    // CONFIRM BOOKING COMMAND
    // ==========================================

    @Test
    void shouldPrintConfirmationMessage() {

        Booking booking = createBooking();

        Scanner scanner = new Scanner(
                booking.getId() + "\n"
        );

        ChangeBookingCommand command =
                new ChangeBookingCommand(scanner, facade, true);

        command.execute();

        assertTrue(
                printedOutput().contains(
                        "Booking #" + booking.getId() +
                                " is now CONFIRMED"
                )
        );

        assertTrue(
                printedOutput().contains("[Notification]")
        );
    }

    // ==========================================
    // CANCEL BOOKING COMMAND
    // ==========================================

    @Test
    void shouldPrintCancellationMessage() {

        Booking booking = createBooking();

        Scanner scanner = new Scanner(
                booking.getId() + "\n"
        );

        ChangeBookingCommand command =
                new ChangeBookingCommand(scanner, facade, false);

        command.execute();

        assertTrue(
                printedOutput().contains(
                        "Booking #" + booking.getId() +
                                " is now CANCELLED"
                )
        );

        assertTrue(
                printedOutput().contains("[Notification]")
        );
    }

    // ==========================================
    // START SESSION COMMAND
    // ==========================================

    @Test
    void shouldPrintSessionStartedMessage() {

        Booking booking = createBooking();

        facade.confirmBooking(booking.getId());

        output.reset();

        Scanner scanner = new Scanner(
                booking.getId() + "\n"
        );

        StartSessionCommand command =
                new StartSessionCommand(scanner, facade);

        command.execute();

        assertTrue(
                printedOutput().contains("Game session started.")
        );
    }

    // ==========================================
    // FINISH SESSION COMMAND
    // ==========================================

    @Test
    void shouldPrintSessionCompletedMessage() {

        Booking booking = createBooking();

        facade.confirmBooking(booking.getId());
        facade.startSession(booking.getId());

        output.reset();

        Scanner scanner = new Scanner(
                booking.getId() + "\n2\n"
        );

        FinishSessionCommand command =
                new FinishSessionCommand(scanner, facade);

        command.execute();

        assertTrue(
                printedOutput().contains("Game session completed.")
        );
    }

    // ==========================================
    // VIEW REPORT COMMAND
    // ==========================================

    @Test
    void shouldPrintBusinessReport() {

        ViewReportCommand command =
                new ViewReportCommand(facade);

        command.execute();

        assertTrue(
                printedOutput().contains("===== BUSINESS REPORT =====")
        );

        assertTrue(
                printedOutput().contains("Total bookings: 0")
        );
    }

    // ==========================================
    // LIST DATA COMMAND
    // ==========================================

    @Test
    void shouldPrintRoomsTeamsAndBookings() {

        createBooking();

        ListDataCommand command =
                new ListDataCommand(facade);

        command.execute();

        assertTrue(printedOutput().contains("-- ROOMS --"));
        assertTrue(printedOutput().contains("-- TEAMS --"));
        assertTrue(printedOutput().contains("-- BOOKINGS --"));

        assertTrue(printedOutput().contains("Test Room"));
        assertTrue(printedOutput().contains("Test Team"));
    }

    // ==========================================
    // CONSOLE MENU
    // ==========================================

    @Test
    void shouldPrintMenuAndExitMessage() {

        InputStream originalIn = System.in;

        try {
            System.setIn(
                    new ByteArrayInputStream("0\n".getBytes())
            );

            ConsoleUI console = new ConsoleUI(facade);

            console.run();

        } finally {
            System.setIn(originalIn);
        }

        assertTrue(
                printedOutput().contains("ESCAPE ROOM MANAGEMENT")
        );

        assertTrue(
                printedOutput().contains("1 Register room")
        );

        assertTrue(
                printedOutput().contains("9 List rooms, teams and bookings")
        );

        assertTrue(
                printedOutput().contains("Choose:")
        );

        assertTrue(
                printedOutput().contains("Goodbye.")
        );
    }

    @Test
    void shouldPrintErrorForInvalidMenuOption() {

        InputStream originalIn = System.in;

        try {
            System.setIn(
                    new ByteArrayInputStream("99\n0\n".getBytes())
            );

            ConsoleUI console = new ConsoleUI(facade);

            console.run();

        } finally {
            System.setIn(originalIn);
        }

        assertTrue(
                printedOutput().contains(
                        "Choose a number from 0 to 9."
                )
        );
    }

    @Test
    void shouldPrintErrorForNonNumericMenuOption() {

        InputStream originalIn = System.in;

        try {
            System.setIn(
                    new ByteArrayInputStream("hello\n0\n".getBytes())
            );

            ConsoleUI console = new ConsoleUI(facade);

            console.run();

        } finally {
            System.setIn(originalIn);
        }

        assertTrue(
                printedOutput().contains("Error:")
        );
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private Booking createBooking() {

        var room = facade.registerRoom(
                "Test Room",
                "Easy",
                30.0
        );

        var team = facade.registerTeam(
                "Test Team",
                4
        );

        return facade.createBooking(
                room.id(),
                team.id(),
                TestDatabaseSupport.futureDate(10),
                2
        );
    }

    @org.junit.jupiter.api.AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }
}