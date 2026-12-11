//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.dto;

public class IntegrityVerificationResult {

    private final int evidenceId;
    private final String originalHash;
    private final String currentHash;
    private final boolean integrityVerified;

    public IntegrityVerificationResult(
            int evidenceId,
            String originalHash,
            String currentHash,
            boolean integrityVerified
    ) {
        this.evidenceId = evidenceId;
        this.originalHash = originalHash;
        this.currentHash = currentHash;
        this.integrityVerified = integrityVerified;
    }

    public int getEvidenceId() {
        return evidenceId;
    }

    public String getOriginalHash() {
        return originalHash;
    }

    public String getCurrentHash() {
        return currentHash;
    }

    public boolean isIntegrityVerified() {
        return integrityVerified;
    }
}