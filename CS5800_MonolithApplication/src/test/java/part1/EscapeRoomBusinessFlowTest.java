//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import part1.model.Booking;
import part1.model.CustomerTeam;
import part1.model.Room;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

class EscapeRoomBusinessFlowTest {

    private EscapeRoomFacade facade;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.clearDatabase();
        facade = new EscapeRoomFacade();
    }

    // ==========================================
    // UC-01: REGISTER ESCAPE ROOM
    // ==========================================

    @Test
    void shouldRegisterRoomSuccessfully() {

        Room room = facade.registerRoom(
                "Haunted Mansion",
                "Hard",
                50.0
        );

        assertTrue(room.id() > 0);
        assertEquals("Haunted Mansion", room.name());
        assertEquals("HARD", room.difficulty());
        assertEquals(50.0, room.hourlyPrice());

        assertEquals(1, facade.rooms().size());
    }

    @Test
    void shouldRejectEmptyRoomName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerRoom("", "Easy", 30.0)
        );
    }

    @Test
    void shouldRejectNullRoomName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerRoom(null, "Easy", 30.0)
        );
    }

    @Test
    void shouldRejectInvalidRoomDifficulty() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerRoom(
                        "Mystery Room",
                        "Extreme",
                        30.0
                )
        );
    }

    @Test
    void shouldRejectZeroRoomPrice() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerRoom(
                        "Mystery Room",
                        "Easy",
                        0.0
                )
        );
    }

    @Test
    void shouldRejectNegativeRoomPrice() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerRoom(
                        "Mystery Room",
                        "Easy",
                        -20.0
                )
        );
    }

    // ==========================================
    // UC-02: REGISTER CUSTOMER TEAM
    // ==========================================

    @Test
    void shouldRegisterTeamSuccessfully() {

        CustomerTeam team = facade.registerTeam(
                "The Explorers",
                4
        );

        assertTrue(team.id() > 0);
        assertEquals("The Explorers", team.name());
        assertEquals(4, team.playerCount());

        assertEquals(1, facade.teams().size());
    }

    @Test
    void shouldRejectEmptyTeamName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerTeam("", 4)
        );
    }

    @Test
    void shouldRejectNullTeamName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerTeam(null, 4)
        );
    }

    @Test
    void shouldRejectZeroPlayers() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerTeam("Explorers", 0)
        );
    }

    @Test
    void shouldRejectNegativePlayerCount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.registerTeam("Explorers", -2)
        );
    }

    // ==========================================
    // UC-03: CREATE BOOKING
    // ==========================================

    @Test
    void shouldCreateBookingSuccessfully() {

        Room room = facade.registerRoom(
                "Space Adventure",
                "Medium",
                40.0
        );

        CustomerTeam team = facade.registerTeam(
                "Code Breakers",
                5
        );

        Booking booking = facade.createBooking(
                room.id(),
                team.id(),
                TestDatabaseSupport.futureDate(10),
                3
        );

        assertTrue(booking.getId() > 0);
        assertEquals(room.id(), booking.getRoomId());
        assertEquals(team.id(), booking.getTeamId());
        assertEquals("PENDING", booking.getStatus());
        assertEquals(120.0, booking.getTotalPrice());

        assertEquals(1, facade.bookings().size());
    }

    @Test
    void shouldRejectBookingWithUnknownRoom() {

        CustomerTeam team = facade.registerTeam("Explorers", 4);

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.createBooking(
                        999,
                        team.id(),
                        TestDatabaseSupport.futureDate(10),
                        2
                )
        );
    }

    @Test
    void shouldRejectBookingWithUnknownTeam() {

        Room room = facade.registerRoom("Space", "Easy", 30.0);

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.createBooking(
                        room.id(),
                        999,
                        TestDatabaseSupport.futureDate(10),
                        2
                )
        );
    }

    @Test
    void shouldRejectPastBookingDate() {

        Room room = facade.registerRoom("Space", "Easy", 30.0);
        CustomerTeam team = facade.registerTeam("Explorers", 4);

        String pastDate = LocalDateTime.now()
                .minusDays(2)
                .toString();

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.createBooking(
                        room.id(),
                        team.id(),
                        pastDate,
                        2
                )
        );
    }

    @Test
    void shouldRejectInvalidBookingDateFormat() {

        Room room = facade.registerRoom("Space", "Easy", 30.0);
        CustomerTeam team = facade.registerTeam("Explorers", 4);

        assertThrows(
                DateTimeParseException.class,
                () -> facade.createBooking(
                        room.id(),
                        team.id(),
                        "not-a-date",
                        2
                )
        );
    }

    @Test
    void shouldRejectZeroBookingDuration() {

        Room room = facade.registerRoom("Space", "Easy", 30.0);
        CustomerTeam team = facade.registerTeam("Explorers", 4);

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.createBooking(
                        room.id(),
                        team.id(),
                        TestDatabaseSupport.futureDate(10),
                        0
                )
        );
    }

    @Test
    void shouldRejectNegativeBookingDuration() {

        Room room = facade.registerRoom("Space", "Easy", 30.0);
        CustomerTeam team = facade.registerTeam("Explorers", 4);

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.createBooking(
                        room.id(),
                        team.id(),
                        TestDatabaseSupport.futureDate(10),
                        -2
                )
        );
    }

    @Test
    void shouldRejectOverlappingBookingForSameRoom() {

        Room room = facade.registerRoom("Space", "Easy", 30.0);
        CustomerTeam team1 = facade.registerTeam("Team One", 4);
        CustomerTeam team2 = facade.registerTeam("Team Two", 3);

        String date = TestDatabaseSupport.futureDate(10);

        facade.createBooking(room.id(), team1.id(), date, 3);

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.createBooking(
                        room.id(),
                        team2.id(),
                        LocalDateTime.parse(date).plusHours(2).toString(),
                        2
                )
        );
    }

    @Test
    void shouldAllowBookingForDifferentRoomAtSameTime() {

        Room room1 = facade.registerRoom("Space", "Easy", 30.0);
        Room room2 = facade.registerRoom("Haunted House", "Hard", 50.0);

        CustomerTeam team1 = facade.registerTeam("Team One", 4);
        CustomerTeam team2 = facade.registerTeam("Team Two", 3);

        String date = TestDatabaseSupport.futureDate(10);

        facade.createBooking(room1.id(), team1.id(), date, 2);

        Booking secondBooking = facade.createBooking(
                room2.id(),
                team2.id(),
                date,
                2
        );

        assertEquals("PENDING", secondBooking.getStatus());
    }

    @Test
    void shouldAllowNewBookingAfterPreviousBookingIsCancelled() {

        Room room = facade.registerRoom("Space", "Easy", 30.0);
        CustomerTeam team1 = facade.registerTeam("Team One", 4);
        CustomerTeam team2 = facade.registerTeam("Team Two", 3);

        String date = TestDatabaseSupport.futureDate(10);

        Booking first = facade.createBooking(
                room.id(), team1.id(), date, 2
        );

        facade.cancelBooking(first.getId());

        Booking second = facade.createBooking(
                room.id(), team2.id(), date, 2
        );

        assertEquals("PENDING", second.getStatus());
    }

    // ==========================================
    // UC-04: CONFIRM OR CANCEL BOOKING
    // ==========================================

    @Test
    void shouldConfirmPendingBooking() {

        Booking booking = createTestBooking();

        Booking result = facade.confirmBooking(booking.getId());

        assertEquals("CONFIRMED", result.getStatus());
    }

    @Test
    void shouldCancelPendingBooking() {

        Booking booking = createTestBooking();

        Booking result = facade.cancelBooking(booking.getId());

        assertEquals("CANCELLED", result.getStatus());
    }

    @Test
    void shouldCancelConfirmedBooking() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());

        Booking result = facade.cancelBooking(booking.getId());

        assertEquals("CANCELLED", result.getStatus());
    }

    @Test
    void shouldRejectConfirmingAlreadyConfirmedBooking() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());

        assertThrows(
                IllegalStateException.class,
                () -> facade.confirmBooking(booking.getId())
        );
    }

    @Test
    void shouldRejectCancellingAlreadyCancelledBooking() {

        Booking booking = createTestBooking();

        facade.cancelBooking(booking.getId());

        assertThrows(
                IllegalStateException.class,
                () -> facade.cancelBooking(booking.getId())
        );
    }

    @Test
    void shouldRejectConfirmingCancelledBooking() {

        Booking booking = createTestBooking();

        facade.cancelBooking(booking.getId());

        assertThrows(
                IllegalStateException.class,
                () -> facade.confirmBooking(booking.getId())
        );
    }

    @Test
    void shouldRejectUnknownBookingId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.confirmBooking(999)
        );
    }

    // ==========================================
    // UC-05: MANAGE GAME SESSION
    // ==========================================

    @Test
    void shouldStartSessionForConfirmedBooking() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());

        assertDoesNotThrow(
                () -> facade.startSession(booking.getId())
        );
    }

    @Test
    void shouldRejectStartingSessionForPendingBooking() {

        Booking booking = createTestBooking();

        assertThrows(
                IllegalStateException.class,
                () -> facade.startSession(booking.getId())
        );
    }

    @Test
    void shouldRejectStartingSessionForCancelledBooking() {

        Booking booking = createTestBooking();

        facade.cancelBooking(booking.getId());

        assertThrows(
                IllegalStateException.class,
                () -> facade.startSession(booking.getId())
        );
    }

    @Test
    void shouldRejectStartingSessionForUnknownBooking() {

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.startSession(999)
        );
    }

    @Test
    void shouldRejectStartingSameSessionTwice() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());
        facade.startSession(booking.getId());

        assertThrows(
                IllegalStateException.class,
                () -> facade.startSession(booking.getId())
        );
    }

    @Test
    void shouldFinishActiveSessionAndCompleteBooking() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());
        facade.startSession(booking.getId());
        facade.finishSession(booking.getId(), 2);

        Booking updated = facade.bookings().get(0);

        assertEquals("COMPLETED", updated.getStatus());
    }

    @Test
    void shouldRejectNegativeHintCount() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());
        facade.startSession(booking.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.finishSession(booking.getId(), -1)
        );
    }

    @Test
    void shouldRejectFinishingSessionThatWasNotStarted() {

        Booking booking = createTestBooking();

        assertThrows(
                IllegalStateException.class,
                () -> facade.finishSession(booking.getId(), 1)
        );
    }

    @Test
    void shouldRejectFinishingSessionTwice() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());
        facade.startSession(booking.getId());
        facade.finishSession(booking.getId(), 1);

        assertThrows(
                IllegalStateException.class,
                () -> facade.finishSession(booking.getId(), 1)
        );
    }

    // ==========================================
    // UC-06: BUSINESS REPORTS
    // ==========================================

    @Test
    void shouldGenerateCorrectBusinessReport() {

        Booking first = createTestBooking();
        Booking second = createTestBooking();

        facade.confirmBooking(first.getId());
        facade.startSession(first.getId());
        facade.finishSession(first.getId(), 2);

        facade.cancelBooking(second.getId());

        String report = facade.report();

        assertTrue(report.contains("===== BUSINESS REPORT ====="));
        assertTrue(report.contains("Total bookings: 2"));
        assertTrue(report.contains("Completed sessions: 1"));
        assertTrue(report.contains("Cancelled bookings: 1"));
    }

    @Test
    void shouldGenerateReportWhenThereAreNoBookings() {

        String report = facade.report();

        assertTrue(report.contains("Total bookings: 0"));
        assertTrue(report.contains("Completed sessions: 0"));
        assertTrue(report.contains("Cancelled bookings: 0"));
    }

    @Test
    void shouldRejectCancellingCompletedBooking() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());
        facade.startSession(booking.getId());
        facade.finishSession(booking.getId(), 2);

        assertThrows(
                IllegalStateException.class,
                () -> facade.cancelBooking(booking.getId())
        );
    }

    @Test
    void shouldRejectConfirmingCompletedBooking() {

        Booking booking = createTestBooking();

        facade.confirmBooking(booking.getId());
        facade.startSession(booking.getId());
        facade.finishSession(booking.getId(), 2);

        assertThrows(
                IllegalStateException.class,
                () -> facade.confirmBooking(booking.getId())
        );
    }

    // ==========================================
    // DATABASE LISTING
    // ==========================================

    @Test
    void shouldListRegisteredRoomsTeamsAndBookings() {

        createTestBooking();

        assertEquals(1, facade.rooms().size());
        assertEquals(1, facade.teams().size());
        assertEquals(1, facade.bookings().size());
    }

    // ==========================================
    // HELPER METHOD
    // ==========================================

    private Booking createTestBooking() {

        Room room = facade.registerRoom(
                "Test Escape Room",
                "Medium",
                40.0
        );

        CustomerTeam team = facade.registerTeam(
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
}