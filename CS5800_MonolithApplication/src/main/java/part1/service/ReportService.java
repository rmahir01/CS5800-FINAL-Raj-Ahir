//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.service;

import part1.data.BookingRepository;
import part1.data.GameSessionRepository;

import java.util.Objects;

public class ReportService {

    private final BookingRepository bookingRepository;
    private final GameSessionRepository sessionRepository;

    public ReportService(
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

    public String generate() {

        long totalBookings = bookingRepository.findAll().size();

        long completedSessions = sessionRepository.countCompleted();

        long cancelledBookings =
                bookingRepository.countStatus("CANCELLED");

        return "===== BUSINESS REPORT =====\n" +
                "Total bookings: " + totalBookings +
                "\nCompleted sessions: " + completedSessions +
                "\nCancelled bookings: " + cancelledBookings;
    }
}
