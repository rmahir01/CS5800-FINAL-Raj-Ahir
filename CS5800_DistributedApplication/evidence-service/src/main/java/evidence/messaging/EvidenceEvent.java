//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.messaging;

import java.time.LocalDateTime;
import java.util.UUID;

public class EvidenceEvent {

    private String eventId;
    private int evidenceId;
    private String eventType;
    private String previousInvestigator;
    private String newInvestigator;
    private LocalDateTime timestamp;

    public EvidenceEvent() {
    }

    public EvidenceEvent(
            int evidenceId,
            String eventType,
            String previousInvestigator,
            String newInvestigator
    ) {
        this.eventId = UUID.randomUUID().toString();
        this.evidenceId = evidenceId;
        this.eventType = eventType;
        this.previousInvestigator = previousInvestigator;
        this.newInvestigator = newInvestigator;
        this.timestamp = LocalDateTime.now();
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public int getEvidenceId() {
        return evidenceId;
    }

    public void setEvidenceId(int evidenceId) {
        this.evidenceId = evidenceId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getPreviousInvestigator() {
        return previousInvestigator;
    }

    public void setPreviousInvestigator(String previousInvestigator) {
        this.previousInvestigator = previousInvestigator;
    }

    public String getNewInvestigator() {
        return newInvestigator;
    }

    public void setNewInvestigator(String newInvestigator) {
        this.newInvestigator = newInvestigator;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
