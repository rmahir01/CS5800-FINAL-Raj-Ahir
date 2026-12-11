//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.model;

public class Evidence {

    private int evidenceId;

    private String fileName;

    private String description;

    private String filePath;

    private String originalHash;

    private EvidenceStatus status;

    private String assignedInvestigator;


    public Evidence() {
    }


    public Evidence(
            int evidenceId,
            String fileName,
            String description,
            String filePath,
            String originalHash,
            EvidenceStatus status,
            String assignedInvestigator
    ) {

        this.evidenceId = evidenceId;
        this.fileName = fileName;
        this.description = description;
        this.filePath = filePath;
        this.originalHash = originalHash;
        this.status = status;
        this.assignedInvestigator = assignedInvestigator;
    }


    public int getEvidenceId() {
        return evidenceId;
    }

    public void setEvidenceId(int evidenceId) {
        this.evidenceId = evidenceId;
    }


    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }


    public String getOriginalHash() {
        return originalHash;
    }

    public void setOriginalHash(String originalHash) {
        this.originalHash = originalHash;
    }


    public EvidenceStatus getStatus() {
        return status;
    }

    public void setStatus(EvidenceStatus status) {
        this.status = status;
    }


    public String getAssignedInvestigator() {
        return assignedInvestigator;
    }

    public void setAssignedInvestigator(String assignedInvestigator) {
        this.assignedInvestigator = assignedInvestigator;
    }
}
