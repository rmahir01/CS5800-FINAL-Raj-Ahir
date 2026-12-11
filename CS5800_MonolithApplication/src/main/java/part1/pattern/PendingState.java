//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

public final class PendingState implements BookingState {

    public String name() {
        return "PENDING";
    }

    public BookingState confirm() {
        return new ConfirmedState();
    }

    public BookingState cancel() {
        return new CancelledState();
    }
}