package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.utility.services.DialogStateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("IDLE_TRACKED")
public class IDLETrackStateHandler implements ITrackStateHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(IDLETrackStateHandler.class);

    private final DialogStateService dialogStateService;

    @Autowired
    public IDLETrackStateHandler(DialogStateService dialogStateService) {
        this.dialogStateService = dialogStateService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        dialogStateService.setState(chatId, EDialogState.AWAITING_LINK);
        LOGGER.info("State has been changed to AWAITING_LINK for chat {}", chatId);
        return state.getMessage();
    }
}
