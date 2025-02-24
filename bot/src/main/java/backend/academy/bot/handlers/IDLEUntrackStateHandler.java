package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.utility.services.DialogStateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("IDLE_UNTRACKED")
public class IDLEUntrackStateHandler implements IUntrackStateHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(IDLEUntrackStateHandler.class);

    private final DialogStateService dialogStateService;

    public IDLEUntrackStateHandler(DialogStateService dialogStateService) {
        this.dialogStateService = dialogStateService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        dialogStateService.setState(chatId, EDialogState.AWAITING_UNTRACKED_LINK);
        LOGGER.info("State has been changed to AWAITING_UNTRACKED_LINK for chat {}", chatId);
        return state.getMessage();
    }
}
