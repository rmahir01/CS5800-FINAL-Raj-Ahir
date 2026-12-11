//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

import part1.model.Booking;

public interface BookingObserver {

    void update(Booking booking);
}