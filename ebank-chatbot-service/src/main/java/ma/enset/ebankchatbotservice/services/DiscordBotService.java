package ma.enset.ebankchatbotservice.services;

import jakarta.annotation.PostConstruct;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DiscordBotService extends ListenerAdapter {

    private final ChatClient chatClient;

    @Value("${discord.bot.token:}")
    private String discordToken;

    public DiscordBotService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @PostConstruct
    public void init() {
        if (discordToken != null && !discordToken.isBlank()) {
            try {
                JDABuilder.createDefault(discordToken)
                        .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                        .addEventListeners(this)
                        .build();
                System.out.println("🤖 Bot Discord EBank démarré avec succès !");
            } catch (Exception e) {
                System.err.println("❌ Erreur lors du démarrage du bot Discord : " + e.getMessage());
            }
        }
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String userMessage = event.getMessage().getContentRaw();

        if (userMessage.startsWith("!chat ")) {
            String prompt = userMessage.replace("!chat ", "").trim();

            String aiResponse = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            event.getChannel().sendMessage(aiResponse).queue();
        }
    }
}