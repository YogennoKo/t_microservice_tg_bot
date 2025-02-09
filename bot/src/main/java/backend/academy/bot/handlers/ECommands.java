package backend.academy.bot.handlers;

import com.pengrad.telegrambot.model.BotCommand;
import lombok.Getter;

@Getter
public enum ECommands {
    START("/start", "Start using the bot"),
    HELP("/help", "Get info about commands and how to use them"),
    LIST("/list", "List all tracked links"),
    TRACK("/track", "Track a new link"),
    UNTRACK("/untrack", "Untrack a link");

    private final String command;
    private final String description;

    ECommands(String command, String description) {
        this.command = command;
        this.description = description;
    }

    public BotCommand toBotCommand() {
        return new BotCommand(command, description);
    }

}
