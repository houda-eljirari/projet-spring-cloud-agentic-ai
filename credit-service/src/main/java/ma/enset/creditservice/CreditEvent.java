package ma.enset.creditservice;

import java.time.Instant;
import java.util.UUID;

public record CreditEvent(String eventId, String type, String reference, String clientId,
                          String status, String reason, Instant occurredAt) {

    static CreditEvent of(String type, CreditRequest c) {
        return new CreditEvent(UUID.randomUUID().toString(), type, c.getReference(), c.getClientId(),
                c.getStatus().name(), c.getDecisionReason(), Instant.now());
    }
}
