//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.messaging;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class EvidenceEventPublisher {

    private final List<EvidenceEventObserver> observers;

    public EvidenceEventPublisher(
            List<EvidenceEventObserver> observers
    ) {
        this.observers = new ArrayList<>(observers);
    }

    public void addObserver(EvidenceEventObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(EvidenceEventObserver observer) {
        observers.remove(observer);
    }

    public void publishEvent(EvidenceEvent event) {

        for (EvidenceEventObserver observer : observers) {
            observer.onEvidenceEvent(event);
        }
    }
}