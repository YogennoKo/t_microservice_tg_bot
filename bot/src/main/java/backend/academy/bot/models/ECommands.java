package backend.academy.bot.models;

import com.pengrad.telegrambot.model.BotCommand;
import lombok.Getter;

@Getter
public enum ECommands {
    START("/start", "Start using the bot"),
    HELP("/help", "Get info about commands and how to use them"),
    LIST("/list", "List all tracked links"),
    TRACK("/track", "Track a new link"),
    UNTRACK("/untrack", "Untrack a link"),
    CANCEL("/cancel", "Cancel current command and you will be able to start a new one");

    private final String command;
    private final String description;

    ECommands(String command, String description) {
        this.command = command;
        this.description = description;
    }

    public BotCommand toBotCommand() {
        return new BotCommand(command, description);
    }

    public static ECommands getCommandByText(String text) {
        for (ECommands command : ECommands.values()) {
            if (command.getCommand().equalsIgnoreCase(text)) {
                return command;
            }
        }
        return null;
    }

}
