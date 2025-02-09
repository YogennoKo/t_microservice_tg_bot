package backend.academy.bot.handlers;

import org.springframework.stereotype.Component;

@Component
public class UntrackHandler implements IHandler {
    @Override
    public String handleCommand(Long chatId) {
        return "Untrack";
    }

    @Override
    public ECommands getCommand() {
        return ECommands.UNTRACK;
    }
}
