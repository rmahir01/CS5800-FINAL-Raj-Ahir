//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.pattern;

import evidence.model.Evidence;
import evidence.model.EvidenceStatus;

public class RegisteredEvidenceState implements EvidenceState {

    @Override
    public void assign(Evidence evidence, String investigator) {

        if (investigator == null || investigator.isBlank()) {
            throw new IllegalArgumentException(
                    "Investigator name cannot be empty."
            );
        }

        evidence.setAssignedInvestigator(investigator);
        evidence.setStatus(EvidenceStatus.ASSIGNED);
    }

    @Override
    public String getStatus() {
        return EvidenceStatus.REGISTERED.name();
    }
}