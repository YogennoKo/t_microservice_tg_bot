package backend.academy.bot.utility.services;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ChatMessageService implements IMessageService {

    private final Logger LOGGER = LoggerFactory.getLogger(ChatMessageService.class);
    private final TelegramBot bot;

    public ChatMessageService(TelegramBot bot) {
        this.bot = bot;
    }

    @Override
    public void sendMessage(Long chatId, String text) {
        SendResponse response = bot.execute(new SendMessage(chatId, text));
        if (!response.isOk()) {
            LOGGER.error("Error during sending message to chat {}: {}", chatId, response.description());
        }
        LOGGER.info("Message sent to chat {}: {}", chatId, text);
    }
}
