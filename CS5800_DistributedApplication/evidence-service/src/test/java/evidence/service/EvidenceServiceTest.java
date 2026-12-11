//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.service;

import evidence.dto.IntegrityVerificationResult;
import evidence.messaging.EvidenceEvent;
import evidence.messaging.EvidenceEventPublisher;
import evidence.model.Evidence;
import evidence.model.EvidenceStatus;
import evidence.pattern.EvidenceFactory;
import evidence.pattern.HashingStrategy;
import evidence.repository.EvidenceRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvidenceServiceTest {

    @Mock
    private EvidenceRepository evidenceRepository;

    @Mock
    private EvidenceFactory evidenceFactory;

    @Mock
    private EvidenceEventPublisher eventPublisher;

    @Mock
    private HashingStrategy hashingStrategy;

    private EvidenceService evidenceService;

    private Evidence sampleEvidence;

    @BeforeEach
    void setUp() {
        evidenceService = new EvidenceService(
                evidenceRepository,
                evidenceFactory,
                eventPublisher,
                hashingStrategy
        );

        sampleEvidence = new Evidence(
                1,
                "sample-evidence.txt",
                "Sample evidence for testing",
                "C:\\evidence\\sample-evidence.txt",
                "original-hash",
                EvidenceStatus.REGISTERED,
                null
        );
    }

    // TEST 1: Register evidence successfully.
    @Test
    void registerEvidenceSuccessfully() throws IOException {

        when(evidenceFactory.createEvidence(
                "sample-evidence.txt",
                "Sample evidence for testing",
                "C:\\evidence\\sample-evidence.txt"
        )).thenReturn(sampleEvidence);

        when(evidenceRepository.save(sampleEvidence)).thenReturn(1);

        Evidence result = evidenceService.registerEvidence(
                "sample-evidence.txt",
                "Sample evidence for testing",
                "C:\\evidence\\sample-evidence.txt"
        );

        assertNotNull(result);
        assertEquals(1, result.getEvidenceId());
        assertEquals("sample-evidence.txt", result.getFileName());
        assertEquals(EvidenceStatus.REGISTERED, result.getStatus());

        verify(eventPublisher).publishEvent(any(EvidenceEvent.class));
    }

    // TEST 2: Retrieve evidence successfully.
    @Test
    void getEvidenceSuccessfully() {

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        Evidence result = evidenceService.getEvidence(1);

        assertNotNull(result);
        assertEquals(1, result.getEvidenceId());
        assertEquals("sample-evidence.txt", result.getFileName());
    }

    // TEST 3: Reject evidence retrieval when ID does not exist.
    @Test
    void getEvidenceThrowsExceptionWhenNotFound() {

        when(evidenceRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> evidenceService.getEvidence(99)
        );
    }

    // TEST 4: Retrieve all evidence successfully.
    @Test
    void getAllEvidenceSuccessfully() {

        when(evidenceRepository.findAll())
                .thenReturn(List.of(sampleEvidence));

        List<Evidence> result = evidenceService.getAllEvidence();

        assertEquals(1, result.size());
        assertEquals(
                "sample-evidence.txt",
                result.get(0).getFileName()
        );
    }

    // TEST 5: Assign evidence successfully.
    @Test
    void assignEvidenceSuccessfully() {

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        when(evidenceRepository.updateAssignment(
                1,
                "Investigator A",
                EvidenceStatus.ASSIGNED
        )).thenReturn(true);

        Evidence result = evidenceService.assignEvidence(
                1,
                "Investigator A"
        );

        assertEquals(EvidenceStatus.ASSIGNED, result.getStatus());
        assertEquals(
                "Investigator A",
                result.getAssignedInvestigator()
        );

        verify(eventPublisher).publishEvent(any(EvidenceEvent.class));
    }

    // TEST 6: Transfer evidence successfully.
    @Test
    void transferEvidenceSuccessfully() {

        sampleEvidence.setStatus(EvidenceStatus.ASSIGNED);
        sampleEvidence.setAssignedInvestigator("Investigator A");

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        when(evidenceRepository.updateAssignment(
                1,
                "Investigator B",
                EvidenceStatus.ASSIGNED
        )).thenReturn(true);

        Evidence result = evidenceService.transferEvidence(
                1,
                "Investigator B"
        );

        assertEquals(
                "Investigator B",
                result.getAssignedInvestigator()
        );

        verify(eventPublisher).publishEvent(any(EvidenceEvent.class));
    }

    // TEST 7: Reject transfer when evidence is not assigned.
    @Test
    void transferEvidenceFailsWhenNotAssigned() {

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        assertThrows(
                IllegalStateException.class,
                () -> evidenceService.transferEvidence(
                        1,
                        "Investigator B"
                )
        );

        verify(eventPublisher, never())
                .publishEvent(any(EvidenceEvent.class));
    }

    // TEST 8: Verify integrity when file has not changed.
    @Test
    void verifyIntegritySuccessfully() throws IOException {

        String originalHash = "abc123";

        sampleEvidence.setOriginalHash(originalHash);

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        when(hashingStrategy.calculateHash(
                Path.of(sampleEvidence.getFilePath())
        )).thenReturn(originalHash);

        IntegrityVerificationResult result =
                evidenceService.verifyIntegrity(1);

        assertNotNull(result);
        assertTrue(result.isIntegrityVerified());
    }

    // TEST 9: Detect file modification.
    @Test
    void verifyIntegrityDetectsModifiedFile() throws IOException {

        sampleEvidence.setOriginalHash("original-hash");

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        when(hashingStrategy.calculateHash(
                Path.of(sampleEvidence.getFilePath())
        )).thenReturn("modified-hash");

        IntegrityVerificationResult result =
                evidenceService.verifyIntegrity(1);

        assertNotNull(result);
        assertFalse(result.isIntegrityVerified());
    }

    // TEST 10: Reject an empty investigator name.
    @Test
    void assignEvidenceRejectsEmptyInvestigator() {

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        assertThrows(
                IllegalArgumentException.class,
                () -> evidenceService.assignEvidence(1, " ")
        );

        verify(evidenceRepository, never())
                .updateAssignment(anyInt(), any(), any());

        verify(eventPublisher, never())
                .publishEvent(any(EvidenceEvent.class));
    }

    // TEST 11: Reject assignment when evidence is already assigned.
    @Test
    void assignEvidenceFailsWhenAlreadyAssigned() {

        sampleEvidence.setStatus(EvidenceStatus.ASSIGNED);
        sampleEvidence.setAssignedInvestigator("Investigator A");

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        assertThrows(
                IllegalStateException.class,
                () -> evidenceService.assignEvidence(
                        1,
                        "Investigator B"
                )
        );

        verify(evidenceRepository, never())
                .updateAssignment(anyInt(), any(), any());

        verify(eventPublisher, never())
                .publishEvent(any(EvidenceEvent.class));
    }

    // TEST 12: Reject transfer to the same investigator.
    @Test
    void transferEvidenceRejectsSameInvestigator() {

        sampleEvidence.setStatus(EvidenceStatus.ASSIGNED);
        sampleEvidence.setAssignedInvestigator("Investigator A");

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        assertThrows(
                IllegalArgumentException.class,
                () -> evidenceService.transferEvidence(
                        1,
                        "Investigator A"
                )
        );

        verify(evidenceRepository, never())
                .updateAssignment(anyInt(), any(), any());

        verify(eventPublisher, never())
                .publishEvent(any(EvidenceEvent.class));
    }

    // TEST 13: Reject transfer when the current investigator is missing.
    @Test
    void transferEvidenceRejectsMissingCurrentInvestigator() {

        sampleEvidence.setStatus(EvidenceStatus.ASSIGNED);
        sampleEvidence.setAssignedInvestigator(null);

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        assertThrows(
                IllegalStateException.class,
                () -> evidenceService.transferEvidence(
                        1,
                        "Investigator B"
                )
        );

        verify(evidenceRepository, never())
                .updateAssignment(anyInt(), any(), any());

        verify(eventPublisher, never())
                .publishEvent(any(EvidenceEvent.class));
    }

    // TEST 14: Reject assignment when the database update fails.
    @Test
    void assignEvidenceFailsWhenDatabaseUpdateFails() {

        when(evidenceRepository.findById(1))
                .thenReturn(Optional.of(sampleEvidence));

        when(evidenceRepository.updateAssignment(
                1,
                "Investigator A",
                EvidenceStatus.ASSIGNED
        )).thenReturn(false);

        assertThrows(
                IllegalStateException.class,
                () -> evidenceService.assignEvidence(
                        1,
                        "Investigator A"
                )
        );

        verify(eventPublisher, never())
                .publishEvent(any(EvidenceEvent.class));
    }
}
