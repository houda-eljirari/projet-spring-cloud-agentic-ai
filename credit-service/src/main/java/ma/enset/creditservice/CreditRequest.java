package ma.enset.creditservice;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "credit_requests")
public class CreditRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    @Column(unique = true, nullable = false)
    private String reference;
    private String clientId;
    private String clientUsername;
    private BigDecimal amount;
    private int durationMonths;
    @Enumerated(EnumType.STRING)
    private Channel channel;
    @Enumerated(EnumType.STRING)
    private CreditStatus status;
    private Instant createdAt;
    private Instant decidedAt;
    @Column(length = 500)
    private String decisionReason;
    private String decidedBy;

    protected CreditRequest() {}

    public CreditRequest(String clientId, String clientUsername, BigDecimal amount,
                         int durationMonths, Channel channel) {
        this.reference = "CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.clientId = clientId;
        this.clientUsername = clientUsername;
        this.amount = amount;
        this.durationMonths = durationMonths;
        this.channel = channel;
        this.status = CreditStatus.EN_ATTENTE;
        this.createdAt = Instant.now();
    }

    public void decide(boolean accepted, String reason, String conseiller) {
        this.status = accepted ? CreditStatus.ACCEPTEE : CreditStatus.REFUSEE;
        this.decisionReason = reason;
        this.decidedBy = conseiller;
        this.decidedAt = Instant.now();
    }

    public String getReference() { return reference; }
    public String getClientId() { return clientId; }
    public String getClientUsername() { return clientUsername; }
    public BigDecimal getAmount() { return amount; }
    public int getDurationMonths() { return durationMonths; }
    public Channel getChannel() { return channel; }
    public CreditStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDecidedAt() { return decidedAt; }
    public String getDecisionReason() { return decisionReason; }
    public String getDecidedBy() { return decidedBy; }
}
