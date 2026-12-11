//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.data;

import part1.model.Room;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoomRepository {

    private final DatabaseManager db =
            DatabaseManager.getInstance();

    //Saves a room and returns the saved room with its database ID.

    public Room save(Room room) {

        String sql = """
                INSERT INTO rooms(name, difficulty, hourly_price)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, room.name());
            statement.setString(2, room.difficulty());
            statement.setDouble(3, room.hourlyPrice());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return new Room(
                            resultSet.getInt(1),
                            room.name(),
                            room.difficulty(),
                            room.hourlyPrice()
                    );
                }

                throw new SQLException(
                        "Room was saved, but no generated ID was returned."
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not save room.", e
            );
        }
    }

    //Finds a room using its database ID.

    public Optional<Room> findById(int id) {

        String sql = """
                SELECT id, name, difficulty, hourly_price
                FROM rooms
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
                    "Could not find room with ID: " + id, e
            );
        }
    }

    //Retrieves all rooms ordered by their database ID.

    public List<Room> findAll() {

        String sql = """
                SELECT id, name, difficulty, hourly_price
                FROM rooms
                ORDER BY id
                """;

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                rooms.add(map(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not retrieve rooms.", e
            );
        }

        return rooms;
    }

    //Converts a database record into a Room object.

    private Room map(ResultSet resultSet) throws SQLException {

        return new Room(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("difficulty"),
                resultSet.getDouble("hourly_price")
        );
    }
}
