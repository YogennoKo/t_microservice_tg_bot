package backend.academy.bot.models;

import lombok.Getter;

@Getter
public enum EDialogState {
    IDLE(""),
    AWAITING_LINK("Введите тэги (опционально) или отправьте /skip:"),
    AWAITING_TAGS( "Настройте фильтры (опционально) или отправьте /skip:"),
    AWAITING_FILTERS( "Ссылка добавлена в отслеживание!"),
    IDLE_TRACKED("Введите ссылку для отслеживания:"),
    AWAITING_UNTRACKED_LINK("Ссылка удалена из отслеживания!"),
    IDLE_UNTRACKED("Введите ссылку для удаления из отслеживания:");


    private final String message;

    EDialogState(String message) {
        this.message = message;
    }


}
