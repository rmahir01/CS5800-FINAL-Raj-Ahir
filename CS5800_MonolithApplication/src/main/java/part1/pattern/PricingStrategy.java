//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

import part1.model.Room;

public interface PricingStrategy {

    double calculatePrice(
            Room room,
            int durationHours
    );
}