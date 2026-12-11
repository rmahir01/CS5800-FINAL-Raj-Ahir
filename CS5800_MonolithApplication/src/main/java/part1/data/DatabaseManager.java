//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

//Singleton Pattern: Provides one shared database manager for the application.

public final class DatabaseManager {

    // Singleton instance
    private static final DatabaseManager INSTANCE =
            new DatabaseManager();

    // Database configuration
    private static final String DATABASE_URL =
            "jdbc:sqlite:escape_room.db";

    //Private constructor prevents creating other instances.

    private DatabaseManager() {
        loadDriver();
        initializeDatabase();
    }

    //Returns the shared DatabaseManager instance.

    public static DatabaseManager getInstance() {
        return INSTANCE;
    }

    //Loads the SQLite JDBC driver.

    private void loadDriver() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "SQLite JDBC driver could not be loaded.", e
            );
        }
    }

    //Creates and configures a database connection.
    //Foreign-key enforcement is enabled for every connection.

    public Connection getConnection() throws SQLException {

        Connection connection =
                DriverManager.getConnection(DATABASE_URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            return connection;

        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }

    //Creates all database tables if they do not already exist.

    private void initializeDatabase() {

        String[] tables = {

                // Escape rooms
                """
                CREATE TABLE IF NOT EXISTS rooms (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    difficulty TEXT NOT NULL,
                    hourly_price REAL NOT NULL CHECK(hourly_price > 0)
                )
                """,

                // Customer teams
                """
                CREATE TABLE IF NOT EXISTS teams (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    player_count INTEGER NOT NULL CHECK(player_count > 0)
                )
                """,

                // Bookings
                """
                CREATE TABLE IF NOT EXISTS bookings (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    room_id INTEGER NOT NULL,
                    team_id INTEGER NOT NULL,
                    start_time TEXT NOT NULL,
                    duration_hours INTEGER NOT NULL,
                    total_price REAL NOT NULL,
                    status TEXT NOT NULL,
                    FOREIGN KEY(room_id) REFERENCES rooms(id),
                    FOREIGN KEY(team_id) REFERENCES teams(id)
                )
                """,

                // Game sessions
                """
                CREATE TABLE IF NOT EXISTS sessions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    booking_id INTEGER NOT NULL UNIQUE,
                    start_time TEXT,
                    end_time TEXT,
                    hint_count INTEGER DEFAULT 0,
                    FOREIGN KEY(booking_id) REFERENCES bookings(id)
                )
                """
        };

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            for (String sql : tables) {
                statement.execute(sql);
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not initialize SQLite database.", e
            );
        }
    }
}
