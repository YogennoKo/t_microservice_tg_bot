package backend.academy.bot.handlers;

import backend.academy.bot.models.ECommands;
import org.springframework.stereotype.Component;

@Component
public class HelpCommandHandler implements ICommandHandler {
    @Override
    public String handleCommand(Long chatId) {
        return "Help";
    }

    @Override
    public ECommands getCommand() {
        return ECommands.HELP;
    }
}
