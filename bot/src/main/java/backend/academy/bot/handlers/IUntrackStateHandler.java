package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;

public interface IUntrackStateHandler {
    String handleState(Long chatId, EDialogState state, String message);
}
