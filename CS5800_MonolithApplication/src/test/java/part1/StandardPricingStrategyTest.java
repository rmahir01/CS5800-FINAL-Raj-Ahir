//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1;

import part1.model.Room;
import part1.pattern.StandardPricingStrategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StandardPricingStrategyTest {

    @Test
    void calculatesRoomPriceForDuration() {

        var strategy = new StandardPricingStrategy();

        Room room = new Room(
                1,
                "Mystery Room",
                "EASY",
                40.0
        );

        assertEquals(
                120.0,
                strategy.calculatePrice(room, 3)
        );
    }

    @Test
    void rejectsZeroDuration() {

        var strategy = new StandardPricingStrategy();

        Room room = new Room(
                1,
                "Mystery Room",
                "EASY",
                40.0
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> strategy.calculatePrice(room, 0)
        );
    }

    @Test
    void rejectsNegativeDuration() {

        var strategy = new StandardPricingStrategy();

        Room room = new Room(
                1,
                "Mystery Room",
                "EASY",
                40.0
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> strategy.calculatePrice(room, -1)
        );
    }
}