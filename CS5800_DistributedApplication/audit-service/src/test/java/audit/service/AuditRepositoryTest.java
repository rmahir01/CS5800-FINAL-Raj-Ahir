//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package audit.service;

import audit.model.AuditEvent;
import audit.repository.AuditRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuditRepositoryTest {

    @TempDir
    Path tempDir;

    private AuditRepository auditRepository;

    @BeforeEach
    void setUp() {

        String databasePath = tempDir.resolve("audit-test.db").toString();

        DriverManagerDataSource dataSource =
                new DriverManagerDataSource(
                        "jdbc:sqlite:" + databasePath
                );

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS AuditEvent (
                    event_id TEXT PRIMARY KEY,
                    evidence_id INTEGER NOT NULL,
                    event_type TEXT NOT NULL,
                    previous_investigator TEXT,
                    new_investigator TEXT,
                    timestamp TEXT NOT NULL
                )
                """);

        auditRepository = new AuditRepository(jdbcTemplate);
    }

    // TEST 1: Save an audit event successfully.
    @Test
    void saveAuditEventSuccessfully() {

        AuditEvent event = new AuditEvent(
                "event-001",
                1,
                "REGISTERED",
                null,
                null,
                LocalDateTime.now()
        );

        boolean result = auditRepository.save(event);

        assertTrue(result);
    }

    // TEST 2: Prevent duplicate audit events.
    @Test
    void saveDuplicateEventReturnsFalse() {

        AuditEvent event = new AuditEvent(
                "event-001",
                1,
                "REGISTERED",
                null,
                null,
                LocalDateTime.now()
        );

        boolean firstSave = auditRepository.save(event);
        boolean secondSave = auditRepository.save(event);

        assertTrue(firstSave);
        assertFalse(secondSave);
    }

    // TEST 3: Retrieve custody history for an evidence ID.
    @Test
    void findByEvidenceIdSuccessfully() {

        AuditEvent event = new AuditEvent(
                "event-001",
                1,
                "REGISTERED",
                null,
                null,
                LocalDateTime.now()
        );

        auditRepository.save(event);

        List<AuditEvent> result =
                auditRepository.findByEvidenceId(1);

        assertEquals(1, result.size());
        assertEquals("event-001", result.get(0).getEventId());
        assertEquals("REGISTERED", result.get(0).getEventType());
    }

    // TEST 4: Return an empty list when no events exist.
    @Test
    void findByEvidenceIdReturnsEmptyList() {

        List<AuditEvent> result =
                auditRepository.findByEvidenceId(99);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // TEST 5: Retrieve events in chronological order.
    @Test
    void findByEvidenceIdReturnsEventsInChronologicalOrder() {

        LocalDateTime firstTime =
                LocalDateTime.of(2026, 12, 8, 10, 0);

        LocalDateTime secondTime =
                LocalDateTime.of(2026, 12, 8, 11, 0);

        LocalDateTime thirdTime =
                LocalDateTime.of(2026, 12, 8, 12, 0);

        AuditEvent registration = new AuditEvent(
                "event-001",
                1,
                "REGISTERED",
                null,
                null,
                firstTime
        );

        AuditEvent assignment = new AuditEvent(
                "event-002",
                1,
                "ASSIGNED",
                null,
                "Investigator A",
                secondTime
        );

        AuditEvent transfer = new AuditEvent(
                "event-003",
                1,
                "TRANSFERRED",
                "Investigator A",
                "Investigator B",
                thirdTime
        );

        // Save events in reverse chronological order.
        auditRepository.save(transfer);
        auditRepository.save(assignment);
        auditRepository.save(registration);

        List<AuditEvent> result =
                auditRepository.findByEvidenceId(1);

        assertEquals(3, result.size());

        assertEquals("event-001", result.get(0).getEventId());
        assertEquals("event-002", result.get(1).getEventId());
        assertEquals("event-003", result.get(2).getEventId());

        assertEquals(firstTime, result.get(0).getTimestamp());
        assertEquals(secondTime, result.get(1).getTimestamp());
        assertEquals(thirdTime, result.get(2).getTimestamp());
    }
}
