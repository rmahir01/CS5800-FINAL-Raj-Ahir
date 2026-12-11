//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

public interface BookingState {

    String name();

    BookingState confirm();

    BookingState cancel();
}