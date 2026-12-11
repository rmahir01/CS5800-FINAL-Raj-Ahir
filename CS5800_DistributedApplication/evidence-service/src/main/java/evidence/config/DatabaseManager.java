//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.config;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

//Singleton Pattern: Spring manages one shared DatabaseManager instance throughout the Evidence Service application.
//This class provides centralized database access through a shared JdbcTemplate.

@Component
public final class DatabaseManager {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseManager(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }
}
