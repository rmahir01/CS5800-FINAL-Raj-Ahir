//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

public final class CancelledState implements BookingState {

    public String name() {
        return "CANCELLED";
    }

    public BookingState confirm() {

        throw new IllegalStateException(
                "A cancelled booking cannot be confirmed."
        );
    }

    public BookingState cancel() {

        throw new IllegalStateException(
                "Booking is already cancelled."
        );
    }
}