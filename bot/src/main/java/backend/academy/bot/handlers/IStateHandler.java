package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;

public interface IStateHandler {
    String handleState(Long chatId, EDialogState state, String message);

}

