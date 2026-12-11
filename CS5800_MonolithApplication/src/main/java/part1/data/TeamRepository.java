//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.data;

import part1.model.CustomerTeam;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TeamRepository {

    private final DatabaseManager db =
            DatabaseManager.getInstance();

    //Saves a customer team and returns it with its database ID.

    public CustomerTeam save(CustomerTeam team) {

        String sql = """
                INSERT INTO teams(name, player_count)
                VALUES (?, ?)
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, team.name());
            statement.setInt(2, team.playerCount());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return new CustomerTeam(
                            resultSet.getInt(1),
                            team.name(),
                            team.playerCount()
                    );
                }

                throw new SQLException(
                        "Team was saved, but no generated ID was returned."
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not save customer team.", e
            );
        }
    }

    //Finds a customer team using its database ID.

    public Optional<CustomerTeam> findById(int id) {

        String sql = """
                SELECT id, name, player_count
                FROM teams
                WHERE id = ?
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(map(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not find customer team with ID: " + id, e
            );
        }
    }

    //Retrieves all customer teams ordered by database ID.

    public List<CustomerTeam> findAll() {

        String sql = """
                SELECT id, name, player_count
                FROM teams
                ORDER BY id
                """;

        List<CustomerTeam> teams = new ArrayList<>();

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                teams.add(map(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not retrieve customer teams.", e
            );
        }

        return teams;
    }

    //Converts a database record into a CustomerTeam object.

    private CustomerTeam map(ResultSet resultSet) throws SQLException {

        return new CustomerTeam(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getInt("player_count")
        );
    }
}
