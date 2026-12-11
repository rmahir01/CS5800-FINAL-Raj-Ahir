//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1;

import org.junit.jupiter.api.Test;

import part1.model.Booking;
import part1.model.Room;
import part1.pattern.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class DesignPatternsTest {

    // ==========================================
    // FACTORY METHOD PATTERN
    // ==========================================

    @Test
    void shouldCreateRoomUsingFactory() {

        RoomFactory factory = new StandardRoomFactory();

        Room room = factory.create(
                "Space Adventure",
                "medium",
                40.0
        );

        assertEquals("Space Adventure", room.name());
        assertEquals("MEDIUM", room.difficulty());
        assertEquals(40.0, room.hourlyPrice());
    }

    // ==========================================
    // STRATEGY PATTERN
    // ==========================================

    @Test
    void shouldCalculatePriceUsingStrategy() {

        PricingStrategy strategy = new StandardPricingStrategy();

        Room room = new Room(
                1,
                "Mystery Room",
                "EASY",
                40.0
        );

        double result = strategy.calculatePrice(room, 3);

        assertEquals(120.0, result);
    }

    @Test
    void shouldCalculatePriceForOneHour() {

        PricingStrategy strategy = new StandardPricingStrategy();

        Room room = new Room(1, "Mystery", "EASY", 40.0);

        assertEquals(
                40.0,
                strategy.calculatePrice(room, 1)
        );
    }

    @Test
    void shouldRejectZeroHoursInPricingStrategy() {

        PricingStrategy strategy = new StandardPricingStrategy();

        Room room = new Room(1, "Mystery", "EASY", 40.0);

        assertThrows(
                IllegalArgumentException.class,
                () -> strategy.calculatePrice(room, 0)
        );
    }

    @Test
    void shouldRejectNegativeHoursInPricingStrategy() {

        PricingStrategy strategy = new StandardPricingStrategy();

        Room room = new Room(1, "Mystery", "EASY", 40.0);

        assertThrows(
                IllegalArgumentException.class,
                () -> strategy.calculatePrice(room, -2)
        );
    }

    // ==========================================
    // STATE PATTERN
    // ==========================================

    @Test
    void pendingStateShouldAllowConfirmation() {

        BookingState state = new PendingState();

        BookingState result = state.confirm();

        assertEquals("CONFIRMED", result.name());
    }

    @Test
    void pendingStateShouldAllowCancellation() {

        BookingState state = new PendingState();

        BookingState result = state.cancel();

        assertEquals("CANCELLED", result.name());
    }

    @Test
    void confirmedStateShouldRejectAnotherConfirmation() {

        BookingState state = new ConfirmedState();

        assertThrows(
                IllegalStateException.class,
                state::confirm
        );
    }

    @Test
    void confirmedStateShouldAllowCancellation() {

        BookingState state = new ConfirmedState();

        assertEquals("CANCELLED", state.cancel().name());
    }

    @Test
    void cancelledStateShouldRejectConfirmation() {

        BookingState state = new CancelledState();

        assertThrows(
                IllegalStateException.class,
                state::confirm
        );
    }

    @Test
    void cancelledStateShouldRejectAnotherCancellation() {

        BookingState state = new CancelledState();

        assertThrows(
                IllegalStateException.class,
                state::cancel
        );
    }

    @Test
    void completedStateShouldRejectConfirmation() {

        BookingState state = new CompletedState();

        assertThrows(
                IllegalStateException.class,
                state::confirm
        );
    }

    @Test
    void completedStateShouldRejectCancellation() {

        BookingState state = new CompletedState();

        assertThrows(
                IllegalStateException.class,
                state::cancel
        );
    }

    // ==========================================
    // OBSERVER PATTERN
    // ==========================================

    @Test
    void shouldPrintNotificationWhenObserverIsNotified() {

        BookingNotificationSubject subject =
                new BookingNotificationSubject();

        subject.addObserver(new BookingNotification());

        Booking booking = new Booking(
                10,
                1,
                1,
                "2027-01-15T10:00",
                2,
                100.0,
                new ConfirmedState()
        );

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            subject.notifyObservers(booking);

        } finally {
            System.setOut(originalOut);
        }

        String printed = output.toString();

        assertTrue(
                printed.contains(
                        "[Notification] Booking #10 status changed to CONFIRMED"
                )
        );
    }

    @Test
    void shouldNotifyMultipleObservers() {

        BookingNotificationSubject subject =
                new BookingNotificationSubject();

        int[] notifications = {0};

        subject.addObserver(booking -> notifications[0]++);
        subject.addObserver(booking -> notifications[0]++);

        Booking booking = new Booking(
                1,
                1,
                1,
                "2027-01-15T10:00",
                2,
                100.0,
                new ConfirmedState()
        );

        subject.notifyObservers(booking);

        assertEquals(2, notifications[0]);
    }
}