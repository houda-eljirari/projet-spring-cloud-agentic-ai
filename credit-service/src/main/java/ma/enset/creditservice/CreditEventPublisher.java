package ma.enset.creditservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

@Component
public class CreditEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CreditEventPublisher.class);
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public CreditEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    // Publication uniquement apres l'enregistrement en base ; cle = reference
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(CreditEvent event) {
        String topic = event.type().equals("CREATED") ? "credit.created" : "credit.decided";
        try {
            kafka.send(topic, event.reference(), mapper.writeValueAsString(event))
                    .whenComplete((result, error) -> {
                        if (error != null) log.error("Echec Kafka {}", event.eventId(), error);
                        else log.info("Publie {} {} eventId={}", topic, event.reference(), event.eventId());
                    });
        } catch (Exception e) {
            log.error("Kafka indisponible, evenement {} non publie", event.eventId(), e);
        }
    }
}
