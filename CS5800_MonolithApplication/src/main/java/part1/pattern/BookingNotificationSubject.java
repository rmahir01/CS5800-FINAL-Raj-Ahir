//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

import part1.model.Booking;

import java.util.ArrayList;
import java.util.List;

//Observer Pattern: Notifies listeners after booking status changes.

public class BookingNotificationSubject {

    private final List<BookingObserver> observers =
            new ArrayList<>();

    public void addObserver(BookingObserver observer) {
        observers.add(observer);
    }

    public void notifyObservers(Booking booking) {

        for (BookingObserver observer : observers) {
            observer.update(booking);
        }
    }
}