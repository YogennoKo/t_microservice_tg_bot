package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.DialogStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("IDLE_TRACKED")
public class IDLETrackStateHandler implements ITrackStateHandler {

    private final DialogStateService dialogStateService;

    @Autowired
    public IDLETrackStateHandler(DialogStateService dialogStateService) {
        this.dialogStateService = dialogStateService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        dialogStateService.setState(chatId, EDialogState.AWAITING_LINK);
        return state.getMessage();
    }
}
