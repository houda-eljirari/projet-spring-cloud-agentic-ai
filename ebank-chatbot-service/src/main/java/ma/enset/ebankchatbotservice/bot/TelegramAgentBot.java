package ma.enset.ebankchatbotservice.bot;

import ma.enset.ebankchatbotservice.service.AgentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class TelegramAgentBot extends TelegramLongPollingBot {

    private final AgentService agentService;
    private final CreditConversation conversation;
    private final String botUsername;

    public TelegramAgentBot(AgentService agentService, CreditConversation conversation,
                            @Value("${telegram.bot.token}") String botToken,
                            @Value("${telegram.bot.username}") String botUsername) {
        super(botToken);
        this.agentService = agentService;
        this.conversation = conversation;
        this.botUsername = botUsername;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()
                || !update.getMessage().getChat().isUserChat()) {
            return;
        }
        String chatId = update.getMessage().getChatId().toString();
        String text = update.getMessage().getText().trim();
        String answer = conversation.handle(chatId, text);
        if (answer == null) {
            answer = agentService.ask(text);
        }
        try {
            execute(new SendMessage(chatId, answer));
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
