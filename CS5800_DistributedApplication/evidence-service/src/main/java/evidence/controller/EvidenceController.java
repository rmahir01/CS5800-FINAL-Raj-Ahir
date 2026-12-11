//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.controller;

import evidence.dto.IntegrityVerificationResult;
import evidence.model.Evidence;
import evidence.pattern.MalwareHashLookup;
import evidence.service.EvidenceService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evidence")
public class EvidenceController {

    private final EvidenceService evidenceService;
    private final MalwareHashLookup malwareHashLookup;

    public EvidenceController(
            EvidenceService evidenceService,
            MalwareHashLookup malwareHashLookup
    ) {
        this.evidenceService = evidenceService;
        this.malwareHashLookup = malwareHashLookup;
    }

    // Register new evidence.
    @PostMapping
    public ResponseEntity<Evidence> registerEvidence(
            @RequestBody RegisterEvidenceRequest request
    ) throws IOException {

        Evidence evidence = evidenceService.registerEvidence(
                request.fileName(),
                request.description(),
                request.filePath()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(evidence);
    }

    // Retrieve all evidence records.
    @GetMapping
    public ResponseEntity<List<Evidence>> getAllEvidence() {

        return ResponseEntity.ok(
                evidenceService.getAllEvidence()
        );
    }

    // Retrieve evidence by ID.
    @GetMapping("/{id}")
    public ResponseEntity<Evidence> getEvidence(
            @PathVariable int id
    ) {

        return ResponseEntity.ok(
                evidenceService.getEvidence(id)
        );
    }

    // Assign evidence to an investigator.
    @PostMapping("/{id}/assign")
    public ResponseEntity<Evidence> assignEvidence(
            @PathVariable int id,
            @RequestBody InvestigatorRequest request
    ) {

        Evidence evidence = evidenceService.assignEvidence(
                id,
                request.investigator()
        );

        return ResponseEntity.ok(evidence);
    }

    // Transfer evidence to another investigator.
    @PostMapping("/{id}/transfer")
    public ResponseEntity<Evidence> transferEvidence(
            @PathVariable int id,
            @RequestBody InvestigatorRequest request
    ) {

        Evidence evidence = evidenceService.transferEvidence(
                id,
                request.investigator()
        );

        return ResponseEntity.ok(evidence);
    }

    // Verify the integrity of an evidence file.
    @PostMapping("/{id}/verify")
    public ResponseEntity<IntegrityVerificationResult> verifyIntegrity(
            @PathVariable int id
    ) throws IOException {

        IntegrityVerificationResult result =
                evidenceService.verifyIntegrity(id);

        return ResponseEntity.ok(result);
    }

    // Check whether the evidence hash is known to MalwareBazaar.
    @GetMapping("/{id}/malware-check")
    public ResponseEntity<MalwareCheckResult> checkMalware(
            @PathVariable int id
    ) {

        Evidence evidence = evidenceService.getEvidence(id);

        boolean knownMalware = malwareHashLookup.isKnownMalware(
                evidence.getOriginalHash()
        );

        MalwareCheckResult result = new MalwareCheckResult(
                evidence.getEvidenceId(),
                evidence.getOriginalHash(),
                knownMalware
        );

        return ResponseEntity.ok(result);
    }

    // Request DTO for evidence registration.
    public record RegisterEvidenceRequest(
            String fileName,
            String description,
            String filePath
    ) {}

    // Request DTO for investigator assignment and transfer.
    public record InvestigatorRequest(
            String investigator
    ) {}

    // Response DTO for malware lookup.
    public record MalwareCheckResult(
            int evidenceId,
            String hash,
            boolean knownMalware
    ) {}

    // Handle invalid requests and missing evidence.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(
            IllegalArgumentException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    // Handle invalid evidence state operations.
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleInvalidState(
            IllegalStateException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("error", exception.getMessage()));
    }

    // Handle file access and hashing errors.
    @ExceptionHandler(IOException.class)
    public ResponseEntity<Map<String, String>> handleFileError(
            IOException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Unable to process the evidence file."));
    }
}
