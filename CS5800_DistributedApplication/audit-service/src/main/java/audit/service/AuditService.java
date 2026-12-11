//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package audit.service;

import audit.model.AuditEvent;
import audit.repository.AuditRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    // Retrieve the complete custody history for an evidence record.
    public List<AuditEvent> getCustodyHistory(int evidenceId) {

        if (evidenceId <= 0) {
            throw new IllegalArgumentException(
                    "Evidence ID must be greater than zero."
            );
        }

        return auditRepository.findByEvidenceId(evidenceId);
    }
}
