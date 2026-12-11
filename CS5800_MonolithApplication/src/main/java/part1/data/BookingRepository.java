//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.data;

import part1.model.Booking;
import part1.pattern.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//State Pattern: is used to restore the correct booking state.

public class BookingRepository {

    private final DatabaseManager db =
            DatabaseManager.getInstance();

    //Saves a booking and returns it with its database ID.

    public Booking save(Booking booking) {

        String sql = """
                INSERT INTO bookings(
                    room_id,
                    team_id,
                    start_time,
                    duration_hours,
                    total_price,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, booking.getRoomId());
            statement.setInt(2, booking.getTeamId());
            statement.setString(3, booking.getStartTime());
            statement.setInt(4, booking.getDurationHours());
            statement.setDouble(5, booking.getTotalPrice());
            statement.setString(6, booking.getStatus());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return new Booking(
                            resultSet.getInt(1),
                            booking.getRoomId(),
                            booking.getTeamId(),
                            booking.getStartTime(),
                            booking.getDurationHours(),
                            booking.getTotalPrice(),
                            new PendingState()
                    );
                }

                throw new SQLException(
                        "Booking was saved, but no generated ID was returned."
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not save booking.", e
            );
        }
    }

    //Updates the status of an existing booking.

    public void update(Booking booking) {

        String sql = """
                UPDATE bookings
                SET status = ?
                WHERE id = ?
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, booking.getStatus());
            statement.setInt(2, booking.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not update booking.", e
            );
        }
    }

    //Finds a booking using its database ID.

    public Optional<Booking> findById(int id) {

        String sql = """
                SELECT
                    id,
                    room_id,
                    team_id,
                    start_time,
                    duration_hours,
                    total_price,
                    status
                FROM bookings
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
                    "Could not find booking with ID: " + id, e
            );
        }
    }

    //Retrieves all bookings ordered by database ID.

    public List<Booking> findAll() {

        String sql = """
                SELECT
                    id,
                    room_id,
                    team_id,
                    start_time,
                    duration_hours,
                    total_price,
                    status
                FROM bookings
                ORDER BY id
                """;

        List<Booking> bookings = new ArrayList<>();

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                bookings.add(map(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not retrieve bookings.", e
            );
        }

        return bookings;
    }

    /**
     * Checks whether a room is available for a requested time period.
     * Cancelled bookings do not block room availability.
     * Adjacent bookings are allowed.
     */
    public boolean isAvailable(
            int roomId,
            String start,
            int duration
    ) {

        LocalDateTime requestedStart =
                LocalDateTime.parse(start);

        LocalDateTime requestedEnd =
                requestedStart.plusHours(duration);

        String sql = """
                SELECT
                    start_time,
                    duration_hours
                FROM bookings
                WHERE room_id = ?
                  AND status <> 'CANCELLED'
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    LocalDateTime existingStart =
                            LocalDateTime.parse(
                                    resultSet.getString("start_time")
                            );

                    LocalDateTime existingEnd =
                            existingStart.plusHours(
                                    resultSet.getInt("duration_hours")
                            );

                    boolean overlaps =
                            requestedStart.isBefore(existingEnd)
                                    && existingStart.isBefore(requestedEnd);

                    if (overlaps) {
                        return false;
                    }
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not check room availability.", e
            );
        }

        return true;
    }

    //Counts bookings with a specific status.

    public long countStatus(String status) {

        String sql = """
                SELECT COUNT(*)
                FROM bookings
                WHERE status = ?
                """;

        try (Connection connection = db.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }

                return 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not count bookings with status: " + status, e
            );
        }
    }

    //Converts a database record into a Booking object.

    private Booking map(ResultSet resultSet) throws SQLException {

        String status = resultSet.getString("status");

        Booking booking = new Booking(
                resultSet.getInt("id"),
                resultSet.getInt("room_id"),
                resultSet.getInt("team_id"),
                resultSet.getString("start_time"),
                resultSet.getInt("duration_hours"),
                resultSet.getDouble("total_price"),
                new PendingState()
        );

        booking.setState(stateFromStatus(status));

        return booking;
    }

    //Restores the correct State Pattern object from the database status.

    private BookingState stateFromStatus(String status) {

        return switch (status) {

            case "CONFIRMED" -> new ConfirmedState();

            case "CANCELLED" -> new CancelledState();

            case "COMPLETED" -> new CompletedState();

            default -> new PendingState();
        };
    }
}
