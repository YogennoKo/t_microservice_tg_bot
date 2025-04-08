package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.utility.services.DialogStateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("IDLE_FOR_FILTERING")
public class IDLEForFilteringStateHandler implements IStateHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(IDLEForFilteringStateHandler.class);

    private final DialogStateService dialogStateService;

    @Autowired
    public IDLEForFilteringStateHandler(DialogStateService dialogStateService) {
        this.dialogStateService = dialogStateService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        dialogStateService.setState(chatId, EDialogState.AWAITING_TAGS_FOR_FILTERING);
        LOGGER.info("State has been changed to AWAITING_LINK for chat {}", chatId);
        return state.getMessage();
    }
}
