//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package audit.messaging;

import audit.model.AuditEvent;
import audit.repository.AuditRepository;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AuditEventListener {

    private final AuditRepository auditRepository;

    public AuditEventListener(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    // Receive evidence events from RabbitMQ.
    @RabbitListener(queues = "evidence.queue")
    public void receiveEvent(AuditEvent event) {

        boolean saved = auditRepository.save(event);

        if (saved) {
            System.out.println(
                    "Audit event saved successfully. Event ID: "
                            + event.getEventId()
            );
        } else {
            System.out.println(
                    "Duplicate audit event ignored. Event ID: "
                            + event.getEventId()
            );
        }
    }
}
