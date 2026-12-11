//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.service;

import part1.data.BookingRepository;
import part1.data.RoomRepository;
import part1.data.TeamRepository;
import part1.model.Booking;
import part1.model.Room;
import part1.pattern.BookingNotificationSubject;
import part1.pattern.PendingState;
import part1.pattern.PricingStrategy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class BookingService {

    private final RoomRepository roomRepository;
    private final TeamRepository teamRepository;
    private final BookingRepository bookingRepository;

    private final PricingStrategy pricingStrategy;
    private final BookingNotificationSubject notifications;

    public BookingService(
            RoomRepository roomRepository,
            TeamRepository teamRepository,
            BookingRepository bookingRepository,
            PricingStrategy pricingStrategy,
            BookingNotificationSubject notifications
    ) {

        this.roomRepository = Objects.requireNonNull(
                roomRepository,
                "RoomRepository cannot be null"
        );

        this.teamRepository = Objects.requireNonNull(
                teamRepository,
                "TeamRepository cannot be null"
        );

        this.bookingRepository = Objects.requireNonNull(
                bookingRepository,
                "BookingRepository cannot be null"
        );

        this.pricingStrategy = Objects.requireNonNull(
                pricingStrategy,
                "PricingStrategy cannot be null"
        );

        this.notifications = Objects.requireNonNull(
                notifications,
                "BookingNotificationSubject cannot be null"
        );
    }

    public Booking create(
            int roomId,
            int teamId,
            String start,
            int duration
    ) {

        // 1. Verify that the room exists.
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Room not found.")
                );

        // 2. Verify that the customer team exists.
        teamRepository.findById(teamId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Team not found.")
                );

        // 3. Validate the booking date and time.
        if (start == null || start.isBlank()) {
            throw new IllegalArgumentException(
                    "Booking date/time cannot be empty."
            );
        }

        LocalDateTime bookingDateTime =
                LocalDateTime.parse(start);

        if (bookingDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Booking date/time must be in the future."
            );
        }

        // 4. Validate booking duration.
        if (duration <= 0) {
            throw new IllegalArgumentException(
                    "Duration must be positive."
            );
        }

        // 5. Check room availability.
        if (!bookingRepository.isAvailable(
                roomId,
                start,
                duration
        )) {
            throw new IllegalArgumentException(
                    "Room is unavailable for that time."
            );
        }

        // 6. Calculate the booking price using Strategy.
        double total = pricingStrategy.calculatePrice(
                room,
                duration
        );

        // 7. Create a booking with its initial Pending state.
        Booking booking = new Booking(
                0,
                roomId,
                teamId,
                start,
                duration,
                total,
                new PendingState()
        );

        // 8. Save the booking.
        return bookingRepository.save(booking);
    }

    public Booking confirm(int id) {

        Booking booking = get(id);

        // State pattern controls the transition.
        booking.confirm();

        // Save the updated booking.
        bookingRepository.update(booking);

        // Observer pattern sends notifications.
        notifications.notifyObservers(booking);

        return booking;
    }

    public Booking cancel(int id) {

        Booking booking = get(id);

        // State pattern controls the transition.
        booking.cancel();

        // Save the updated booking.
        bookingRepository.update(booking);

        // Observer pattern sends notifications.
        notifications.notifyObservers(booking);

        return booking;
    }

    public Booking get(int id) {

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found."
                        )
                );
    }

    public List<Booking> all() {
        return bookingRepository.findAll();
    }
}
