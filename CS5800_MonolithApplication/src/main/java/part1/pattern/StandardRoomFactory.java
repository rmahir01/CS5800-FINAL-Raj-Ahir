//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.pattern;

import part1.model.Room;

//Factory Method Pattern:Centralizes Room construction.

public class StandardRoomFactory implements RoomFactory {

    public Room create(
            String name,
            String difficulty,
            double hourlyPrice
    ) {

        return new Room(
                0,
                name,
                difficulty.toUpperCase(),
                hourlyPrice
        );
    }
}