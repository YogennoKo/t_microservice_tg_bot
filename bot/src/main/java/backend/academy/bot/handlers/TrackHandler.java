package backend.academy.bot.handlers;

import org.springframework.stereotype.Component;

@Component
public class TrackHandler implements IHandler {
    @Override
    public String handleCommand(Long chatId) {
        return "Track";
    }

    @Override
    public ECommands getCommand() {
        return ECommands.TRACK;
    }
}
