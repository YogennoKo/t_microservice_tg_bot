package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.utility.services.DialogStateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

@Component("AWAITING_TAGS")
public class AwaitingTagsTrackStateHandler implements ITrackStateHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(AwaitingTagsTrackStateHandler.class);

    private final DialogStateService dialogStateService;

    @Autowired
    public AwaitingTagsTrackStateHandler(DialogStateService dialogStateService) {
        this.dialogStateService = dialogStateService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        List<String> tags = message.equalsIgnoreCase("/skip") || message.isBlank() ?
            List.of() : List.of(message.split(" "));

        dialogStateService.setUserTrackingTags(chatId, tags);
        LOGGER.info("Tags {} are being tracked for chat {}", tags, chatId);
        dialogStateService.setState(chatId, EDialogState.AWAITING_FILTERS);
        LOGGER.info("State has been changed to AWAITING_FILTERS for chat {}", chatId);
        return state.getMessage();

    }
}
