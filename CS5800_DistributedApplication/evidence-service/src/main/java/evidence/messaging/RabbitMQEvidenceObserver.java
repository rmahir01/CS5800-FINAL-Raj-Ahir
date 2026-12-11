//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQEvidenceObserver implements EvidenceEventObserver {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQEvidenceObserver(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void onEvidenceEvent(EvidenceEvent event) {

        rabbitTemplate.convertAndSend(
                "evidence.exchange",
                "evidence.event",
                event
        );
    }
}