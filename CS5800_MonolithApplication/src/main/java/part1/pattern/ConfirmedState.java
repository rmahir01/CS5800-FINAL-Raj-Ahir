//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

public final class ConfirmedState implements BookingState {

    public String name() {
        return "CONFIRMED";
    }

    public BookingState confirm() {

        throw new IllegalStateException(
                "Booking is already confirmed."
        );
    }

    public BookingState cancel() {
        return new CancelledState();
    }
}