package backend.academy.bot.handlers;

import backend.academy.bot.TelegramBotService;
import backend.academy.bot.models.ECommands;
import org.springframework.beans.factory.annotation.Autowired;

public interface ICommandHandler {

    String handleCommand(Long chatId);

    ECommands getCommand();

    @Autowired
    default void register(TelegramBotService telegramBotService) {
        telegramBotService.registerHandler(getCommand(), this);
    }
}
