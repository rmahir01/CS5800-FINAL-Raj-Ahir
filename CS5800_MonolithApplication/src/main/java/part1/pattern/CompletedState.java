//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

public final class CompletedState implements BookingState {

    public String name() {
        return "COMPLETED";
    }

    public BookingState confirm() {

        throw new IllegalStateException(
                "A completed booking cannot be confirmed."
        );
    }

    public BookingState cancel() {

        throw new IllegalStateException(
                "A completed booking cannot be cancelled."
        );
    }
}