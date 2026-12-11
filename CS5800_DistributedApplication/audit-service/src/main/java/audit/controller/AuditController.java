//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package audit.controller;

import audit.model.AuditEvent;
import audit.service.AuditService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    // Retrieve custody history for a specific evidence ID.
    @GetMapping("/{evidenceId}/history")
    public ResponseEntity<List<AuditEvent>> getCustodyHistory(
            @PathVariable int evidenceId
    ) {

        List<AuditEvent> history =
                auditService.getCustodyHistory(evidenceId);

        return ResponseEntity.ok(history);
    }

    // Handle invalid evidence IDs.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(
            IllegalArgumentException exception
    ) {

        return ResponseEntity
                .badRequest()
                .body(Map.of("error", exception.getMessage()));
    }
}
