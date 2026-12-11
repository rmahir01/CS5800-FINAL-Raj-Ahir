//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.pattern;

import evidence.model.Evidence;

public class AssignedEvidenceState implements EvidenceState {

    @Override
    public void assign(Evidence evidence, String investigator) {

        throw new IllegalStateException(
                "Evidence is already assigned. Use the transfer operation instead."
        );
    }

    @Override
    public String getStatus() {
        return "ASSIGNED";
    }
}