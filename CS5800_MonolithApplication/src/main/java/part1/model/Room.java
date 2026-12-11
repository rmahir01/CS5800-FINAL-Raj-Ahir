//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.model;

public record Room(
        int id,
        String name,
        String difficulty,
        double hourlyPrice
) {

    public Room {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Room name is required."
            );
        }

        if (difficulty == null ||
                !difficulty.matches("(?i)easy|medium|hard")) {

            throw new IllegalArgumentException(
                    "Difficulty must be Easy, Medium, or Hard."
            );
        }

        if (hourlyPrice <= 0) {
            throw new IllegalArgumentException(
                    "Hourly price must be greater than zero."
            );
        }
    }
}