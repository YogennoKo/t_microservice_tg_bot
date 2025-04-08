package backend.academy.bot.models;

import lombok.Getter;

@Getter
public enum EDialogState {
    IDLE(""),

    IDLE_TRACKED("Введите ссылку для отслеживания:"),
    AWAITING_LINK("Введите тэги (опционально) или отправьте /skip:"),
    AWAITING_TAGS("Настройте фильтры (опционально) или отправьте /skip:"),
    AWAITING_FILTERS("Ссылка добавлена в отслеживание!"),

    IDLE_UNTRACKED("Введите ссылку для удаления из отслеживания:"),
    AWAITING_UNTRACKED_LINK("Ссылка удалена из отслеживания!"),

    IDLE_FOR_FILTERING("Введите теги для фильтрации через запятую или отправьте /skip:"),
    AWAITING_TAGS_FOR_FILTERING("");

    private final String message;

    EDialogState(String message) {
        this.message = message;
    }
}
