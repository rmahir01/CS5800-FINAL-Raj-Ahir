//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.service;

import part1.data.BookingRepository;
import part1.data.GameSessionRepository;
import part1.model.Booking;
import part1.pattern.CompletedState;

import java.time.LocalDateTime;
import java.util.Objects;

public class GameSessionService {

    private final BookingRepository bookingRepository;
    private final GameSessionRepository sessionRepository;

    public GameSessionService(
            BookingRepository bookingRepository,
            GameSessionRepository sessionRepository
    ) {

        this.bookingRepository = Objects.requireNonNull(
                bookingRepository,
                "BookingRepository cannot be null"
        );

        this.sessionRepository = Objects.requireNonNull(
                sessionRepository,
                "GameSessionRepository cannot be null"
        );
    }

    public void start(int bookingId) {

        // 1. Find the booking.
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found."
                        )
                );

        // 2. Only confirmed bookings can start a session.
        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new IllegalStateException(
                    "Only confirmed bookings can start a session."
            );
        }

        // 3. Start the game session.
        String startTime = LocalDateTime.now().toString();

        sessionRepository.start(
                bookingId,
                startTime
        );
    }

    public void finish(int bookingId, int hints) {

        // 1. Validate the hint count.
        if (hints < 0) {
            throw new IllegalArgumentException(
                    "Hint count cannot be negative."
            );
        }

        // 2. Check whether an active session exists.
        if (sessionRepository.findActive(bookingId).isEmpty()) {
            throw new IllegalStateException(
                    "No active session found."
            );
        }

        // 3. Find the associated booking.
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found."
                        )
                );

        // 4. Finish the session.
        String endTime = LocalDateTime.now().toString();

        sessionRepository.finish(
                bookingId,
                endTime,
                hints
        );

        // 5. Update the booking using the State pattern.
        booking.setState(new CompletedState());

        // 6. Save the updated booking.
        bookingRepository.update(booking);
    }
}
