package ma.enset.notificationservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class DecisionListener {

    record DecisionEvent(String eventId, String type, String reference, String clientId,
                         String status, String reason, String occurredAt) {}

    private static final Logger log = LoggerFactory.getLogger(DecisionListener.class);
    private final NotificationRepository repository;
    private final ObjectMapper mapper;

    public DecisionListener(NotificationRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "credit.decided")
    public void onDecision(String json) {
        DecisionEvent e = mapper.readValue(json, DecisionEvent.class);
        if (repository.existsByEventId(e.eventId())) {
            log.info("Doublon ignore eventId={}", e.eventId());
            return;
        }
        String message = "Demande " + e.reference() + " : " + e.status() + ". Motif : " + e.reason();
        repository.save(new Notification(e.eventId(), e.clientId(), e.reference(), message));
        log.info("Notification creee eventId={}", e.eventId());
    }
}
