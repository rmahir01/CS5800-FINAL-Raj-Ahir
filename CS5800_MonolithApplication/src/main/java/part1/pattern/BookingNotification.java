//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

import part1.model.Booking;

public class BookingNotification
        implements BookingObserver {

    public void update(Booking booking) {

        System.out.println(
                "[Notification] Booking #" +
                        booking.getId() +
                        " status changed to " +
                        booking.getStatus()
        );
    }
}