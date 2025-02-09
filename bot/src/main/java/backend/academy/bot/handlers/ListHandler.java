package backend.academy.bot.handlers;

import org.springframework.stereotype.Component;

@Component
public class ListHandler implements IHandler {
    @Override
    public String handleCommand(Long chatId) {
        return "List";
    }

    @Override
    public ECommands getCommand() {
        return ECommands.LIST;
    }
}
