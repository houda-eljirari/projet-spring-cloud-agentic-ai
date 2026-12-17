package ma.enset.ebankchatbotservice.bot;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
public class BotRegistration {

    @Bean
    ApplicationRunner registerBot(TelegramAgentBot bot) {
        return args -> {
            try {
                new TelegramBotsApi(DefaultBotSession.class).registerBot(bot);
            } catch (TelegramApiException e) {
                System.err.println("Bot Telegram non démarré : vérifiez TELEGRAM_BOT_TOKEN");
            }
        };
    }
}