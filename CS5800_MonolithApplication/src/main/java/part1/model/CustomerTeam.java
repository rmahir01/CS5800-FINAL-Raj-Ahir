//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.model;

public record CustomerTeam(
        int id,
        String name,
        int playerCount
) {

    public CustomerTeam {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Team name is required."
            );
        }

        if (playerCount <= 0) {
            throw new IllegalArgumentException(
                    "Player count must be positive."
            );
        }
    }
}