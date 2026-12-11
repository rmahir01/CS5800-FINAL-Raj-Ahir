//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.service;

import evidence.dto.IntegrityVerificationResult;
import evidence.messaging.EvidenceEvent;
import evidence.messaging.EvidenceEventPublisher;
import evidence.model.Evidence;
import evidence.model.EvidenceStatus;
import evidence.pattern.AssignedEvidenceState;
import evidence.pattern.EvidenceFactory;
import evidence.pattern.EvidenceState;
import evidence.pattern.HashingStrategy;
import evidence.pattern.RegisteredEvidenceState;
import evidence.repository.EvidenceRepository;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Service
public class EvidenceService {

    private final EvidenceRepository evidenceRepository;
    private final EvidenceFactory evidenceFactory;
    private final EvidenceEventPublisher eventPublisher;
    private final HashingStrategy hashingStrategy;

    public EvidenceService(
            EvidenceRepository evidenceRepository,
            EvidenceFactory evidenceFactory,
            EvidenceEventPublisher eventPublisher,
            HashingStrategy hashingStrategy
    ) {
        this.evidenceRepository = evidenceRepository;
        this.evidenceFactory = evidenceFactory;
        this.eventPublisher = eventPublisher;
        this.hashingStrategy = hashingStrategy;
    }

    // Register new evidence and calculate its original SHA-256 hash.
    public Evidence registerEvidence(
            String fileName,
            String description,
            String filePath
    ) throws IOException {

        Evidence evidence = evidenceFactory.createEvidence(
                fileName,
                description,
                filePath
        );

        int evidenceId = evidenceRepository.save(evidence);
        evidence.setEvidenceId(evidenceId);

        eventPublisher.publishEvent(
                new EvidenceEvent(
                        evidenceId,
                        "REGISTERED",
                        null,
                        null
                )
        );

        return evidence;
    }

    // Retrieve one evidence record using its ID.
    public Evidence getEvidence(int evidenceId) {

        return evidenceRepository.findById(evidenceId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Evidence not found with ID: " + evidenceId
                        )
                );
    }

    // Retrieve all registered evidence records.
    public List<Evidence> getAllEvidence() {

        return evidenceRepository.findAll();
    }

    // Assign evidence to an investigator for the first time.
    public Evidence assignEvidence(
            int evidenceId,
            String investigator
    ) {

        Evidence evidence = getEvidence(evidenceId);

        EvidenceState state = getState(evidence.getStatus());

        state.assign(evidence, investigator);

        boolean updated = evidenceRepository.updateAssignment(
                evidenceId,
                evidence.getAssignedInvestigator(),
                evidence.getStatus()
        );

        if (!updated) {
            throw new IllegalStateException(
                    "Could not update evidence assignment."
            );
        }

        eventPublisher.publishEvent(
                new EvidenceEvent(
                        evidenceId,
                        "ASSIGNED",
                        null,
                        investigator
                )
        );

        return evidence;
    }

    // Transfer evidence from its current investigator to another investigator.
    public Evidence transferEvidence(
            int evidenceId,
            String newInvestigator
    ) {

        Evidence evidence = getEvidence(evidenceId);

        if (evidence.getStatus() != EvidenceStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Evidence must be assigned before it can be transferred."
            );
        }

        if (newInvestigator == null || newInvestigator.isBlank()) {
            throw new IllegalArgumentException(
                    "New investigator name cannot be empty."
            );
        }

        String previousInvestigator =
                evidence.getAssignedInvestigator();

        if (previousInvestigator == null
                || previousInvestigator.isBlank()) {
            throw new IllegalStateException(
                    "Assigned evidence has no current investigator."
            );
        }

        newInvestigator = newInvestigator.trim();

        if (previousInvestigator.equalsIgnoreCase(newInvestigator)) {
            throw new IllegalArgumentException(
                    "Evidence is already assigned to this investigator."
            );
        }

        evidence.setAssignedInvestigator(newInvestigator);

        boolean updated = evidenceRepository.updateAssignment(
                evidenceId,
                evidence.getAssignedInvestigator(),
                EvidenceStatus.ASSIGNED
        );

        if (!updated) {
            throw new IllegalStateException(
                    "Could not update evidence transfer."
            );
        }

        eventPublisher.publishEvent(
                new EvidenceEvent(
                        evidenceId,
                        "TRANSFERRED",
                        previousInvestigator,
                        newInvestigator
                )
        );

        return evidence;
    }

    // Select the appropriate state based on the evidence's current status.
    private EvidenceState getState(EvidenceStatus status) {

        if (status == EvidenceStatus.REGISTERED) {
            return new RegisteredEvidenceState();
        }

        if (status == EvidenceStatus.ASSIGNED) {
            return new AssignedEvidenceState();
        }

        throw new IllegalStateException(
                "Unsupported evidence status: " + status
        );
    }

    // Recalculate the file's SHA-256 hash and compare it with the original.
    public IntegrityVerificationResult verifyIntegrity(
            int evidenceId
    ) throws IOException {

        Evidence evidence = getEvidence(evidenceId);

        String currentHash = hashingStrategy.calculateHash(
                Path.of(evidence.getFilePath())
        );

        boolean verified = evidence.getOriginalHash()
                .equalsIgnoreCase(currentHash);

        return new IntegrityVerificationResult(
                evidenceId,
                evidence.getOriginalHash(),
                currentHash,
                verified
        );
    }
}
