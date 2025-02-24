package backend.academy.bot.handlers;

import backend.academy.bot.BotApplication;
import backend.academy.bot.models.ECommands;
import backend.academy.bot.services.BotService;
import org.springframework.stereotype.Component;

@Component
public class StartCommandHandler implements ICommandHandler {

    private final BotService botService;

    public StartCommandHandler(BotService botService) {
        this.botService = botService;
    }

    @Override
    public String handleCommand(Long chatId) {
        botService.addChat(chatId);
        return "Привет! Я бот, который поможет вам отслеживать активность на GitHub и Stack Overflow. " +
            "Для начала работы добавьте ссылку на репозиторий или вопрос.";
    }

    @Override
    public ECommands getCommand() {
        return ECommands.START;
    }
}
