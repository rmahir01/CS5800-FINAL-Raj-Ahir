//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.service;

import part1.data.TeamRepository;
import part1.model.CustomerTeam;

import java.util.List;
import java.util.Objects;

public class TeamService {

    private final TeamRepository repository;

    public TeamService(TeamRepository repository) {
        this.repository = Objects.requireNonNull(
                repository,
                "TeamRepository cannot be null"
        );
    }

    public CustomerTeam register(
            String name,
            int players
    ) {

        validateTeamInformation(name, players);

        CustomerTeam team = new CustomerTeam(
                0,
                name,
                players
        );

        return repository.save(team);
    }

    public List<CustomerTeam> all() {
        return repository.findAll();
    }

    private void validateTeamInformation(
            String name,
            int players
    ) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Team name cannot be empty"
            );
        }

        if (players <= 0) {
            throw new IllegalArgumentException(
                    "Number of players must be greater than zero"
            );
        }
    }
}
