//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package audit.service;

import audit.model.AuditEvent;
import audit.repository.AuditRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AuditRepository auditRepository;

    private AuditService auditService;

    @BeforeEach
    void setUp() {
        auditService = new AuditService(auditRepository);
    }

    // TEST 1: Retrieve custody history successfully.
    @Test
    void getCustodyHistorySuccessfully() {

        AuditEvent event = new AuditEvent(
                "event-001",
                1,
                "REGISTERED",
                null,
                null,
                LocalDateTime.now()
        );

        when(auditRepository.findByEvidenceId(1))
                .thenReturn(List.of(event));

        List<AuditEvent> result =
                auditService.getCustodyHistory(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("event-001", result.get(0).getEventId());
        assertEquals("REGISTERED", result.get(0).getEventType());

        verify(auditRepository).findByEvidenceId(1);
    }

    // TEST 2: Return an empty list when no history exists.
    @Test
    void getCustodyHistoryReturnsEmptyList() {

        when(auditRepository.findByEvidenceId(99))
                .thenReturn(List.of());

        List<AuditEvent> result =
                auditService.getCustodyHistory(99);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // TEST 3: Reject an evidence ID of zero.
    @Test
    void getCustodyHistoryRejectsZeroId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> auditService.getCustodyHistory(0)
        );

        verifyNoInteractions(auditRepository);
    }

    // TEST 4: Reject a negative evidence ID.
    @Test
    void getCustodyHistoryRejectsNegativeId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> auditService.getCustodyHistory(-1)
        );

        verifyNoInteractions(auditRepository);
    }

    // TEST 5: Return multiple custody events in history.
    @Test
    void getCustodyHistoryReturnsMultipleEvents() {

        AuditEvent registration = new AuditEvent(
                "event-001",
                1,
                "REGISTERED",
                null,
                null,
                LocalDateTime.now().minusMinutes(10)
        );

        AuditEvent assignment = new AuditEvent(
                "event-002",
                1,
                "ASSIGNED",
                null,
                "Investigator A",
                LocalDateTime.now().minusMinutes(5)
        );

        AuditEvent transfer = new AuditEvent(
                "event-003",
                1,
                "TRANSFERRED",
                "Investigator A",
                "Investigator B",
                LocalDateTime.now()
        );

        when(auditRepository.findByEvidenceId(1))
                .thenReturn(List.of(
                        registration,
                        assignment,
                        transfer
                ));

        List<AuditEvent> result =
                auditService.getCustodyHistory(1);

        assertEquals(3, result.size());

        assertEquals("REGISTERED", result.get(0).getEventType());
        assertEquals("ASSIGNED", result.get(1).getEventType());
        assertEquals("TRANSFERRED", result.get(2).getEventType());

        assertEquals(
                "Investigator B",
                result.get(2).getNewInvestigator()
        );
    }
}
