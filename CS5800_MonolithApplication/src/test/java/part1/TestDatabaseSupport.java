//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1;

import part1.data.DatabaseManager;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;

class TestDatabaseSupport {

    static void clearDatabase() throws Exception {

        DatabaseManager db = DatabaseManager.getInstance();

        try (Connection connection = db.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("DELETE FROM sessions");
            statement.executeUpdate("DELETE FROM bookings");
            statement.executeUpdate("DELETE FROM teams");
            statement.executeUpdate("DELETE FROM rooms");
        }
    }

    static String futureDate(int days) {
        return LocalDateTime.now()
                .plusDays(days)
                .withMinute(0)
                .withSecond(0)
                .withNano(0)
                .toString();
    }
}