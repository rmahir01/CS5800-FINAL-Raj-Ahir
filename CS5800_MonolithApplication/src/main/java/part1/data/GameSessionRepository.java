//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.data;

import part1.model.GameSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GameSessionRepository {

    private final DatabaseManager db =
            DatabaseManager.getInstance();

    //Starts a new game session for a booking.

    public void start(int bookingId, String start) {

        String sql = """
                INSERT INTO sessions(booking_id, start_time)
                VALUES (?, ?)
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);
            statement.setString(2, start);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not start session. A session may already exist.",
                    e
            );
        }
    }

    //Finds an active session for a booking.
    //An active session is one that has not yet been finished.

    public Optional<GameSession> findActive(int bookingId) {

        String sql = """
                SELECT id, booking_id, start_time, end_time, hint_count
                FROM sessions
                WHERE booking_id = ?
                  AND end_time IS NULL
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(map(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not find active session.", e
            );
        }
    }

    //Finishes an active game session.

    public void finish(
            int bookingId,
            String end,
            int hints
    ) {

        String sql = """
                UPDATE sessions
                SET end_time = ?,
                    hint_count = ?
                WHERE booking_id = ?
                  AND end_time IS NULL
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, end);
            statement.setInt(2, hints);
            statement.setInt(3, bookingId);

            int updatedRows = statement.executeUpdate();

            if (updatedRows == 0) {
                throw new IllegalStateException(
                        "No active session found."
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not finish game session.", e
            );
        }
    }

    //Counts all completed game sessions.

    public long countCompleted() {

        String sql = """
                SELECT COUNT(*)
                FROM sessions
                WHERE end_time IS NOT NULL
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getLong(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not count completed sessions.", e
            );
        }
    }

    //Retrieves all game sessions ordered by database ID.

    public List<GameSession> all() {

        String sql = """
                SELECT id, booking_id, start_time, end_time, hint_count
                FROM sessions
                ORDER BY id
                """;

        List<GameSession> sessions = new ArrayList<>();

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                sessions.add(map(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not retrieve game sessions.", e
            );
        }

        return sessions;
    }

    //Converts a database record into a GameSession object.

    private GameSession map(ResultSet resultSet) throws SQLException {

        return new GameSession(
                resultSet.getInt("id"),
                resultSet.getInt("booking_id"),
                resultSet.getString("start_time"),
                resultSet.getString("end_time"),
                resultSet.getInt("hint_count")
        );
    }
}
