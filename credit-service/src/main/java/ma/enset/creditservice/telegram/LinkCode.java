package ma.enset.creditservice.telegram;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class LinkCode {
    @Id
    private String code;
    private String clientId;
    private String username;
    private Instant expiresAt;

    protected LinkCode() {}

    public LinkCode(String code, String clientId, String username) {
        this.code = code;
        this.clientId = clientId;
        this.username = username;
        this.expiresAt = Instant.now().plusSeconds(600);
    }

    public String getClientId() { return clientId; }
    public String getUsername() { return username; }
    public Instant getExpiresAt() { return expiresAt; }
}
