package backend.academy.bot.handlers;

import backend.academy.bot.models.ECommands;
import backend.academy.bot.services.IService;
import org.springframework.stereotype.Component;

@Component
public class TagsCommandHandler implements ICommandHandler {

    private final IService botService;

    public TagsCommandHandler(IService botService) {
        this.botService = botService;
    }

    @Override
    public String handleCommand(Long chatId) {
        return botService.getAllTags(chatId).toString();
    }

    @Override
    public ECommands getCommand() {
        return ECommands.TAGS;
    }
}
