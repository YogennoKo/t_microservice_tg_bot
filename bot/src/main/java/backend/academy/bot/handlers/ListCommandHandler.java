package backend.academy.bot.handlers;

import backend.academy.bot.models.ECommands;
import backend.academy.bot.services.BotService;
import org.springframework.stereotype.Component;

@Component
public class ListCommandHandler implements ICommandHandler {
    private final BotService botService;

    public ListCommandHandler(BotService botService) {
        this.botService = botService;
    }

    @Override
    public String handleCommand(Long chatId) {
        botService.getTrackedLinks(chatId);
        return "Список отслеживаемых ссылок:";
    }

    @Override
    public ECommands getCommand() {
        return ECommands.LIST;
    }
}
