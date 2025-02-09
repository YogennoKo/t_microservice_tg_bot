package backend.academy.bot.handlers;

import org.springframework.stereotype.Component;

@Component
public class HelpHandler implements IHandler {
    @Override
    public String handleCommand(Long chatId) {
        return "Help";
    }

    @Override
    public ECommands getCommand() {
        return ECommands.HELP;
    }
}
