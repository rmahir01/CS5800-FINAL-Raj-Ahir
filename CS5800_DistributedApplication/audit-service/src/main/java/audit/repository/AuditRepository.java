//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package audit.repository;

import audit.model.AuditEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class AuditRepository {

    private final JdbcTemplate jdbcTemplate;

    public AuditRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<AuditEvent> rowMapper = (rs, rowNum) -> {
        AuditEvent event = new AuditEvent();

        event.setEventId(rs.getString("event_id"));
        event.setEvidenceId(rs.getInt("evidence_id"));
        event.setEventType(rs.getString("event_type"));
        event.setPreviousInvestigator(
                rs.getString("previous_investigator"));
        event.setNewInvestigator(
                rs.getString("new_investigator"));

        String timestampValue = rs.getString("timestamp");

        if (timestampValue != null) {
            event.setTimestamp(LocalDateTime.parse(timestampValue));
        }

        return event;
    };

    public boolean save(AuditEvent event) {
        String sql = """
                INSERT OR IGNORE INTO AuditEvent
                (event_id, evidence_id, event_type,
                 previous_investigator, new_investigator, timestamp)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        int rowsAffected = jdbcTemplate.update(
                sql,
                event.getEventId(),
                event.getEvidenceId(),
                event.getEventType(),
                event.getPreviousInvestigator(),
                event.getNewInvestigator(),
                event.getTimestamp().toString()
        );

        return rowsAffected > 0;
    }

    public List<AuditEvent> findByEvidenceId(int evidenceId) {
        String sql = """
                SELECT * FROM AuditEvent
                WHERE evidence_id = ?
                ORDER BY timestamp ASC
                """;

        return jdbcTemplate.query(sql, rowMapper, evidenceId);
    }
}
