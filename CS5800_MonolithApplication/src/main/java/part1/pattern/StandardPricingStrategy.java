//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

import part1.model.Room;

//Strategy Pattern: Booking service delegates price calculation to this strategy.

public class StandardPricingStrategy
        implements PricingStrategy {

    public double calculatePrice(
            Room room,
            int durationHours
    ) {

        if (durationHours <= 0) {
            throw new IllegalArgumentException(
                    "Duration must be positive."
            );
        }

        return room.hourlyPrice() * durationHours;
    }
}