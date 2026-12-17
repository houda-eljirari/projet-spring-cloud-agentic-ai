package ma.enset.creditservice.telegram;

import jakarta.persistence.*;

@Entity
public class TelegramLink {
    @Id
    private String chatId;
    private String clientId;
    private String username;

    protected TelegramLink() {}

    public TelegramLink(String chatId, String clientId, String username) {
        this.chatId = chatId;
        this.clientId = clientId;
        this.username = username;
    }

    public String getClientId() { return clientId; }
    public String getUsername() { return username; }
}
