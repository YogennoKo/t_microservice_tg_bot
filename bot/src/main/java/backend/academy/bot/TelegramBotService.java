package backend.academy.bot;

import backend.academy.bot.handlers.ICommandHandler;
import backend.academy.bot.handlers.TrackCommandHandler;
import backend.academy.bot.handlers.UntrackCommandHandler;
import backend.academy.bot.models.ECommands;
import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.DialogStateService;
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
    private final Map<ECommands, ICommandHandler> commandHandlers = new HashMap<>();
    private final DialogStateService dialogStateService;

    private final static String UNKNOWN_COMMAND = "Неизвестная команда, используйте /help для получения списка команд";

    public TelegramBotService(TelegramBot bot, DialogStateService dialogStateService) {
        this.bot = bot;
        this.dialogStateService = dialogStateService;
    }

    public void registerHandler(ECommands command, ICommandHandler handler) {
        commandHandlers.put(command, handler);
    }

    private void registerBotCommands(TelegramBot bot) {
        bot.execute(new SetMyCommands(Arrays.stream(ECommands.values())
            .map(ECommands::toBotCommand)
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
                long chatId = update.message().chat().id();
                String messageText = update.message().text();

                String response = processCommand(chatId, messageText);
                sendMessage(chatId, response);
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private String processCommand(Long chatId, String messageText) {
        EDialogState state = dialogStateService.getState(chatId);
        ECommands command = ECommands.getCommandByText(messageText);
        if (command == ECommands.CANCEL) {
            dialogStateService.setState(chatId, EDialogState.IDLE);
            return command.getDescription();
        }

        if (state == EDialogState.IDLE) {

            if (command != null) {
                if (command == ECommands.TRACK) {
                    dialogStateService.setState(chatId, EDialogState.IDLE_TRACKED);
                }
                if (command == ECommands.UNTRACK) {
                    dialogStateService.setState(chatId, EDialogState.IDLE_UNTRACKED);
                }
                ICommandHandler handler = commandHandlers.get(command);
                return (handler != null) ? handler.handleCommand(chatId) : "Ошибка обработки команды.";
            } else {
                return UNKNOWN_COMMAND;
            }

        } else if (state == EDialogState.IDLE_UNTRACKED || state == EDialogState.AWAITING_UNTRACKED_LINK) {
            UntrackCommandHandler untrackHandler = (UntrackCommandHandler) commandHandlers.get(ECommands.UNTRACK);
            untrackHandler.setCurrentMessage(messageText);
            return untrackHandler.handleCommand(chatId);
        } else {
            TrackCommandHandler trackHandler = (TrackCommandHandler) commandHandlers.get(ECommands.TRACK);
            trackHandler.setCurrentMessage(messageText);
            return trackHandler.handleCommand(chatId);
        }
    }

    private void sendMessage(Long chatId, String text) {
        SendResponse response = bot.execute(new SendMessage(chatId, text));
        if (!response.isOk()) {
            System.err.println("Ошибка отправки сообщения: " + response.description());
        }
    }

}
