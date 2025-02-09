package backend.academy.bot.handlers;

import backend.academy.bot.TelegramBotService;
import org.springframework.beans.factory.annotation.Autowired;

public interface IHandler {

    String handleCommand(Long chatId);
    ECommands getCommand();

    @Autowired
    default void register(TelegramBotService telegramBotService) {
        telegramBotService.registerHandler(getCommand(), this);
    }
}
