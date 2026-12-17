package ma.enset.notificationservice;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String eventId;
    private String clientId;
    private String reference;
    @Column(length = 1000)
    private String message;
    private Instant createdAt;

    protected Notification() {}

    public Notification(String eventId, String clientId, String reference, String message) {
        this.eventId = eventId;
        this.clientId = clientId;
        this.reference = reference;
        this.message = message;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
}
