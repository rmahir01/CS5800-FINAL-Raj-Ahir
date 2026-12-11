//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

import part1.model.Room;

public interface RoomFactory {

    Room create(
            String name,
            String difficulty,
            double hourlyPrice
    );
}