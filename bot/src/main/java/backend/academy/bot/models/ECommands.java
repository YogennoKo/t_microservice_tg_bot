package backend.academy.bot.models;

import com.pengrad.telegrambot.model.BotCommand;
import lombok.Getter;

@Getter
public enum ECommands {
    START("/start", "Начать работу с ботом"),
    HELP("/help", "Руководство по использованию бота"),
    LIST("/list", "Показать список отслеживаемых ссылок"),
    TRACK("/track", "Отслеживать ссылку"),
    UNTRACK("/untrack", "Прекратить отслеживание ссылки"),
    TAGS("/tags", "Показать список тегов"),
    GET_BY_TAGS("/list_by_tags", "Получить ссылки по тегам"),
    CANCEL("/cancel", "Текущее действие отменено");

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
        for (ECommands command : values()) {
            if (command.getCommand().equalsIgnoreCase(text)) {
                return command;
            }
        }
        return null;
    }
}
