package backend.academy.bot;

import backend.academy.bot.handlers.ECommands;
import backend.academy.bot.handlers.IHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.SendResponse;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class TelegramBotService {

    private final TelegramBot bot;
    private final Map<ECommands, IHandler> handlers = new HashMap<>();

    private final static String UNKNOWN_COMMAND = "Неизвестная команда, используйте /help для получения списка команд";

    public TelegramBotService(TelegramBot bot) {
        this.bot = bot;
    }

    public void registerHandler(ECommands command, IHandler handler) {
        handlers.put(command, handler);
    }

    private void registerBotCommands(TelegramBot bot) {
        bot.execute(new SetMyCommands(Arrays.asList(ECommands.values()).stream()
            .map(command -> new BotCommand(command.getCommand(), command.getDescription()))
            .toArray(BotCommand[]::new))
        );
    }

    @PostConstruct
    public void init() {
        registerBotCommands(bot);
        bot.setUpdatesListener(this::processUpdates);
    }

    private int processUpdates(List<Update> updates) {
        for (Update update : updates) {
            if (update.message() != null && update.message().text() != null) {
                String commandText = update.message().text();
                ECommands command = getCommandByText(commandText);
                if (command != null) {
                    IHandler handler = handlers.get(command);
                    if (handler != null) {
                        String response = handler.handleCommand(update.message().chat().id());
                        sendMessage(update.message().chat().id(), response);
                    }
                } else {
                    sendMessage(update.message().chat().id(), UNKNOWN_COMMAND);
                }
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private ECommands getCommandByText(String text) {
        for (ECommands command : ECommands.values()) {
            if (command.getCommand().equalsIgnoreCase(text)) {
                return command;
            }
        }
        return null;
    }

    private void sendMessage(Long chatId, String text) {
        SendResponse response = bot.execute(new SendMessage(chatId, text));
        if (!response.isOk()) {
            System.err.println("Ошибка отправки сообщения: " + response.description());
        }
    }

}
