//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.repository;

import evidence.config.DatabaseManager;
import evidence.model.Evidence;
import evidence.model.EvidenceStatus;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class EvidenceRepository {

    private final JdbcTemplate jdbcTemplate;

    public EvidenceRepository(DatabaseManager databaseManager) {
        this.jdbcTemplate = databaseManager.getJdbcTemplate();
    }

    // Converts database rows into Evidence objects.
    private final RowMapper<Evidence> evidenceRowMapper =
            (rs, rowNum) -> new Evidence(
                    rs.getInt("evidence_id"),
                    rs.getString("file_name"),
                    rs.getString("description"),
                    rs.getString("file_path"),
                    rs.getString("original_hash"),
                    EvidenceStatus.valueOf(rs.getString("status")),
                    rs.getString("assigned_investigator")
            );

    // Saves evidence and returns its generated ID.
    public int save(Evidence evidence) {

        String sql = """
                INSERT INTO Evidence (
                    file_name,
                    description,
                    file_path,
                    original_hash,
                    status,
                    assigned_investigator
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement statement =
                    connection.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS
                    );

            statement.setString(1, evidence.getFileName());
            statement.setString(2, evidence.getDescription());
            statement.setString(3, evidence.getFilePath());
            statement.setString(4, evidence.getOriginalHash());
            statement.setString(5, evidence.getStatus().name());
            statement.setString(
                    6,
                    evidence.getAssignedInvestigator()
            );

            return statement;

        }, keyHolder);

        Number generatedKey = keyHolder.getKey();

        if (generatedKey == null) {
            throw new IllegalStateException(
                    "Could not retrieve generated evidence ID."
            );
        }

        return generatedKey.intValue();
    }

    // Finds one evidence record by ID.
    public Optional<Evidence> findById(int evidenceId) {

        String sql = """
                SELECT
                    evidence_id,
                    file_name,
                    description,
                    file_path,
                    original_hash,
                    status,
                    assigned_investigator
                FROM Evidence
                WHERE evidence_id = ?
                """;

        List<Evidence> results = jdbcTemplate.query(
                sql,
                evidenceRowMapper,
                evidenceId
        );

        return results.stream().findFirst();
    }

    // Retrieves all evidence records.
    public List<Evidence> findAll() {

        String sql = """
                SELECT
                    evidence_id,
                    file_name,
                    description,
                    file_path,
                    original_hash,
                    status,
                    assigned_investigator
                FROM Evidence
                ORDER BY evidence_id
                """;

        return jdbcTemplate.query(sql, evidenceRowMapper);
    }

    // Updates the investigator and status of evidence.
    public boolean updateAssignment(
            int evidenceId,
            String investigator,
            EvidenceStatus status
    ) {

        String sql = """
                UPDATE Evidence
                SET assigned_investigator = ?,
                    status = ?
                WHERE evidence_id = ?
                """;

        int rowsUpdated = jdbcTemplate.update(
                sql,
                investigator,
                status.name(),
                evidenceId
        );

        return rowsUpdated > 0;
    }
}
