//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.pattern;

import evidence.model.Evidence;

public interface EvidenceState {

    void assign(Evidence evidence, String investigator);

    String getStatus();
}
