package backend.academy.bot.handlers;

import org.springframework.stereotype.Component;

@Component
public class StartHandler implements IHandler {
    @Override
    public String handleCommand(Long chatId) {
        return "Hi";
    }

    @Override
    public ECommands getCommand() {
        return ECommands.START;
    }
}
