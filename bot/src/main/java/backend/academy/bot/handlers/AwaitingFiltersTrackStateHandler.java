package backend.academy.bot.handlers;

import backend.academy.bot.models.AddLinkRequest;
import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.BotService;
import backend.academy.bot.services.DialogStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

@Component("AWAITING_FILTERS")
public class AwaitingFiltersTrackStateHandler implements ITrackStateHandler {

    private final DialogStateService dialogStateService;
    private final BotService botService;

    @Autowired
    public AwaitingFiltersTrackStateHandler(DialogStateService dialogStateService, BotService botService) {
        this.dialogStateService = dialogStateService;
        this.botService = botService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        List<String> filters = message.equalsIgnoreCase("/skip") || message.isBlank() ?
            List.of() : List.of(message.split(" "));

        dialogStateService.setUserTrackingFilters(chatId, filters);

        botService.trackLink(chatId, (AddLinkRequest)dialogStateService.getTrackingLink(chatId));
        dialogStateService.clear(chatId);
        return state.getMessage();
    }
}
