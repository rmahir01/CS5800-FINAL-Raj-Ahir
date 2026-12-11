//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import part1.model.Booking;
import part1.model.CustomerTeam;
import part1.model.Room;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class EscapeRoomAcceptanceTest {

    private EscapeRoomFacade facade;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.clearDatabase();
        facade = new EscapeRoomFacade();
    }

    // AT-01: Register an escape room
    @Test
    void shouldRegisterEscapeRoom() throws Exception {

        Room room = facade.registerRoom(
                "Haunted Mansion",
                "Hard",
                50.0
        );

        assertNotNull(room);
        assertTrue(room.id() > 0);
        assertEquals("Haunted Mansion", room.name());
        assertEquals("HARD", room.difficulty());
        assertEquals(50.0, room.hourlyPrice());

        assertEquals(1, facade.rooms().size());
    }

    // AT-02: Register a customer team
    @Test
    void shouldRegisterCustomerTeam() throws Exception {

        CustomerTeam team = facade.registerTeam(
                "The Explorers",
                4
        );

        assertNotNull(team);
        assertTrue(team.id() > 0);
        assertEquals("The Explorers", team.name());
        assertEquals(4, team.playerCount());

        assertEquals(1, facade.teams().size());
    }

    // AT-03: Create a booking
    @Test
    void shouldCreateBookingSuccessfully() throws Exception {

        Room room = facade.registerRoom(
                "Haunted Mansion", "Hard", 50.0
        );

        CustomerTeam team = facade.registerTeam(
                "The Explorers", 4
        );

        Booking booking = facade.createBooking(
                room.id(),
                team.id(),
                futureDateAt(10, 0),
                2
        );

        assertNotNull(booking);
        assertTrue(booking.getId() > 0);
        assertEquals(room.id(), booking.getRoomId());
        assertEquals(team.id(), booking.getTeamId());
        assertEquals(2, booking.getDurationHours());
        assertEquals(100.0, booking.getTotalPrice());
        assertEquals("PENDING", booking.getStatus());

        assertEquals(1, facade.bookings().size());
    }

    // AT-04: Prevent overlapping bookings
    @Test
    void shouldPreventOverlappingBookings() throws Exception {

        Room room = facade.registerRoom(
                "Haunted Mansion", "Hard", 50.0
        );

        CustomerTeam team1 = facade.registerTeam(
                "The Explorers", 4
        );

        CustomerTeam team2 = facade.registerTeam(
                "Code Breakers", 5
        );

        String firstTime = futureDateAt(10, 0);
        String overlappingTime = futureDateAt(11, 0);

        facade.createBooking(
                room.id(), team1.id(), firstTime, 2
        );

        assertThrows(RuntimeException.class, () ->
                facade.createBooking(
                        room.id(),
                        team2.id(),
                        overlappingTime,
                        2
                )
        );

        assertEquals(1, facade.bookings().size());
    }

    // AT-05: Confirm a booking
    @Test
    void shouldConfirmPendingBooking() throws Exception {

        Booking booking = createTestBooking();

        Booking confirmed = facade.confirmBooking(
                booking.getId()
        );

        assertNotNull(confirmed);
        assertEquals("CONFIRMED", confirmed.getStatus());
    }

    // AT-06: Cancel a booking and release its time slot
    @Test
    void shouldCancelBookingAndReleaseTimeSlot() throws Exception {

        Room room = facade.registerRoom(
                "Haunted Mansion", "Hard", 50.0
        );

        CustomerTeam team = facade.registerTeam(
                "The Explorers", 4
        );

        String date = futureDateAt(10, 0);

        Booking firstBooking = facade.createBooking(
                room.id(), team.id(), date, 2
        );

        Booking cancelled = facade.cancelBooking(
                firstBooking.getId()
        );

        assertEquals("CANCELLED", cancelled.getStatus());

        // A cancelled booking must release its time slot.
        Booking secondBooking = facade.createBooking(
                room.id(), team.id(), date, 2
        );

        assertNotNull(secondBooking);

        assertNotEquals(
                firstBooking.getId(),
                secondBooking.getId()
        );
    }

    // AT-07 and AT-09: Start and finish a game session
    @Test
    void shouldCompleteConfirmedGameSession() throws Exception {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());

        assertDoesNotThrow(() ->
                facade.startSession(booking.getId())
        );

        assertDoesNotThrow(() ->
                facade.finishSession(booking.getId(), 2)
        );

        Booking completedBooking = findBooking(
                booking.getId()
        );

        assertEquals(
                "COMPLETED",
                completedBooking.getStatus()
        );
    }

    // AT-08: Prevent starting a session for a pending booking
    @Test
    void shouldRejectSessionForPendingBooking() throws Exception {

        Booking booking = createTestBooking();

        assertThrows(RuntimeException.class, () ->
                facade.startSession(booking.getId())
        );
    }

    // AT-10: View business reports
    @Test
    void shouldGenerateBusinessReport() throws Exception {

        Booking first = createTestBookingAt(10, 0);
        Booking second = createTestBookingAt(14, 0);
        Booking third = createTestBookingAt(16, 0);

        facade.confirmBooking(first.getId());
        facade.confirmBooking(second.getId());

        facade.cancelBooking(third.getId());

        facade.startSession(first.getId());
        facade.finishSession(first.getId(), 2);

        facade.startSession(second.getId());
        facade.finishSession(second.getId(), 1);

        String report = facade.report();

        assertNotNull(report);
        assertFalse(report.isBlank());

        assertTrue(report.contains("3"));
        assertTrue(report.contains("2"));
        assertTrue(report.contains("1"));
    }

    // AT-11: List application data
    @Test
    void shouldDisplayRegisteredApplicationData() throws Exception {

        Room room = facade.registerRoom(
                "Haunted Mansion", "Hard", 50.0
        );

        CustomerTeam team = facade.registerTeam(
                "The Explorers", 4
        );

        facade.createBooking(
                room.id(),
                team.id(),
                futureDateAt(10, 0),
                2
        );

        assertEquals(1, facade.rooms().size());
        assertEquals(1, facade.teams().size());
        assertEquals(1, facade.bookings().size());
    }

    // AT-12: Reject invalid input
    @Test
    void shouldRejectInvalidRoomAndTeamInformation()
            throws Exception {

        assertThrows(RuntimeException.class, () ->
                facade.registerRoom(
                        "", "Hard", 50.0
                )
        );

        assertThrows(RuntimeException.class, () ->
                facade.registerRoom(
                        "Invalid Room", "Hard", 0.0
                )
        );

        assertThrows(RuntimeException.class, () ->
                facade.registerTeam(
                        "Invalid Team", 0
                )
        );

        assertTrue(facade.rooms().isEmpty());
        assertTrue(facade.teams().isEmpty());
    }

    // AT-13: Complete business workflow
    @Test
    void shouldCompleteEntireEscapeRoomBusinessWorkflow()
            throws Exception {

        // Register three rooms
        Room room1 = facade.registerRoom(
                "Haunted Mansion", "Hard", 50.0
        );

        Room room2 = facade.registerRoom(
                "Space Adventure", "Medium", 40.0
        );

        Room room3 = facade.registerRoom(
                "Mystery Laboratory", "Easy", 30.0
        );

        // Register three customer teams
        CustomerTeam team1 = facade.registerTeam(
                "The Explorers", 4
        );

        CustomerTeam team2 = facade.registerTeam(
                "Code Breakers", 5
        );

        CustomerTeam team3 = facade.registerTeam(
                "Mystery Hunters", 3
        );

        // Create three bookings
        Booking booking1 = facade.createBooking(
                room1.id(),
                team1.id(),
                futureDateAt(10, 0),
                2
        );

        Booking booking2 = facade.createBooking(
                room2.id(),
                team2.id(),
                futureDateAt(14, 0),
                3
        );

        Booking booking3 = facade.createBooking(
                room3.id(),
                team3.id(),
                futureDateAt(16, 0),
                2
        );

        // Confirm two bookings
        facade.confirmBooking(booking1.getId());
        facade.confirmBooking(booking2.getId());

        // Cancel the third booking
        facade.cancelBooking(booking3.getId());

        // Start and finish the first session
        facade.startSession(booking1.getId());
        facade.finishSession(booking1.getId(), 2);

        // Start and finish the second session
        facade.startSession(booking2.getId());
        facade.finishSession(booking2.getId(), 1);

        // Verify final booking statuses
        assertEquals(
                "COMPLETED",
                findBooking(booking1.getId()).getStatus()
        );

        assertEquals(
                "COMPLETED",
                findBooking(booking2.getId()).getStatus()
        );

        assertEquals(
                "CANCELLED",
                findBooking(booking3.getId()).getStatus()
        );

        // Verify final records
        assertEquals(3, facade.rooms().size());
        assertEquals(3, facade.teams().size());
        assertEquals(3, facade.bookings().size());

        String report = facade.report();

        assertNotNull(report);
        assertFalse(report.isBlank());
    }

    // AT-14: Reject confirmation of a cancelled booking
    @Test
    void shouldRejectConfirmingCancelledBooking()
            throws Exception {

        Booking booking = createTestBooking();

        facade.cancelBooking(booking.getId());

        assertThrows(RuntimeException.class, () ->
                facade.confirmBooking(booking.getId())
        );

        assertEquals(
                "CANCELLED",
                findBooking(booking.getId()).getStatus()
        );
    }

    // AT-15: Reject cancellation of a completed booking
    @Test
    void shouldRejectCancellingCompletedBooking()
            throws Exception {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());
        facade.startSession(booking.getId());
        facade.finishSession(booking.getId(), 2);

        assertThrows(RuntimeException.class, () ->
                facade.cancelBooking(booking.getId())
        );

        assertEquals(
                "COMPLETED",
                findBooking(booking.getId()).getStatus()
        );
    }

    // AT-16: Reject finishing a session that has not started
    @Test
    void shouldRejectFinishingSessionThatHasNotStarted()
            throws Exception {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());

        assertThrows(RuntimeException.class, () ->
                facade.finishSession(booking.getId(), 2)
        );

        assertEquals(
                "CONFIRMED",
                findBooking(booking.getId()).getStatus()
        );
    }

    // AT-17: Reject starting the same session twice
    @Test
    void shouldRejectStartingTheSameSessionTwice()
            throws Exception {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());

        facade.startSession(booking.getId());

        assertThrows(RuntimeException.class, () ->
                facade.startSession(booking.getId())
        );
    }

    // AT-18: Allow a booking immediately after another booking ends
    @Test
    void shouldAllowBookingWhenPreviousBookingEnds()
            throws Exception {

        Room room = facade.registerRoom(
                "Haunted Mansion", "Hard", 50.0
        );

        CustomerTeam team1 = facade.registerTeam(
                "The Explorers", 4
        );

        CustomerTeam team2 = facade.registerTeam(
                "Code Breakers", 5
        );

        // First booking: 10:00 to 12:00
        Booking firstBooking = facade.createBooking(
                room.id(),
                team1.id(),
                futureDateAt(10, 0),
                2
        );

        // Second booking starts exactly at 12:00
        Booking secondBooking = facade.createBooking(
                room.id(),
                team2.id(),
                futureDateAt(12, 0),
                2
        );

        assertNotNull(firstBooking);
        assertNotNull(secondBooking);

        assertNotEquals(
                firstBooking.getId(),
                secondBooking.getId()
        );

        assertEquals(2, facade.bookings().size());
    }

    // AT-19: Verify exact business report statistics
    @Test
    void shouldDisplayCorrectBusinessReportStatistics()
            throws Exception {

        Booking first = createTestBookingAt(10, 0);
        Booking second = createTestBookingAt(14, 0);
        Booking third = createTestBookingAt(16, 0);

        // Complete two bookings
        facade.confirmBooking(first.getId());
        facade.startSession(first.getId());
        facade.finishSession(first.getId(), 2);

        facade.confirmBooking(second.getId());
        facade.startSession(second.getId());
        facade.finishSession(second.getId(), 1);

        // Cancel the third booking
        facade.cancelBooking(third.getId());

        String report = facade.report();

        assertNotNull(report);
        assertFalse(report.isBlank());

        // Verify each statistic against its report label.
        assertReportMetric(
                report,
                "total\\s+bookings|bookings\\s+total",
                3
        );

        assertReportMetric(
                report,
                "completed\\s+sessions|sessions\\s+completed",
                2
        );

        assertReportMetric(
                report,
                "cancelled\\s+bookings|canceled\\s+bookings|bookings\\s+cancelled|bookings\\s+canceled",
                1
        );
    }

    // Helper: Verify a report label and its expected value
    private void assertReportMetric(
            String report,
            String labelRegex,
            int expectedValue
    ) {

        String expression =
                "(?im)^.*(?:"
                        + labelRegex
                        + ").*\\b"
                        + expectedValue
                        + "\\b.*$";

        assertTrue(
                Pattern.compile(expression).matcher(report).find(),
                "Report should contain the expected metric: "
                        + labelRegex
                        + " = "
                        + expectedValue
                        + "\nActual report:\n"
                        + report
        );
    }

    // Helper: Create a standard test booking
    private Booking createTestBooking() throws Exception {

        return createTestBookingAt(10, 0);
    }

    // Helper: Create a booking at a specified time
    private Booking createTestBookingAt(
            int hour,
            int minute
    ) throws Exception {

        Room room = facade.registerRoom(
                "Test Escape Room " + hour + minute,
                "Hard",
                50.0
        );

        CustomerTeam team = facade.registerTeam(
                "Test Team " + hour + minute,
                4
        );

        return facade.createBooking(
                room.id(),
                team.id(),
                futureDateAt(hour, minute),
                2
        );
    }

    // Helper: Find a booking by its ID
    private Booking findBooking(int bookingId) {

        return facade.bookings()
                .stream()
                .filter(b -> b.getId() == bookingId)
                .findFirst()
                .orElseThrow();
    }

    // Helper: Generate a future date
    private String futureDateAt(int hour, int minute) {

        return LocalDateTime.now()
                .plusDays(10)
                .withHour(hour)
                .withMinute(minute)
                .withSecond(0)
                .withNano(0)
                .toString();
    }
}
