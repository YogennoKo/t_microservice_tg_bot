package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.DialogStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

@Component("AWAITING_TAGS")
public class AwaitingTagsTrackStateHandler implements ITrackStateHandler {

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
        dialogStateService.setState(chatId, EDialogState.AWAITING_FILTERS);
        return state.getMessage();

    }
}
