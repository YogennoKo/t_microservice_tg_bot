package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.DialogStateService;
import org.springframework.stereotype.Component;

@Component("IDLE_UNTRACKED")
public class IDLEUntrackStateHandler implements IUntrackStateHandler {

    private final DialogStateService dialogStateService;

    public IDLEUntrackStateHandler(DialogStateService dialogStateService) {
        this.dialogStateService = dialogStateService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        dialogStateService.setState(chatId, EDialogState.AWAITING_UNTRACKED_LINK);
        return state.getMessage();
    }
}
