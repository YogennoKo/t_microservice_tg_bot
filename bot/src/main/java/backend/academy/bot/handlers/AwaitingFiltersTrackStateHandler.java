package backend.academy.bot.handlers;

import backend.academy.bot.models.AddLinkRequest;
import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.BotService;
import backend.academy.bot.utility.services.DialogStateService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("AWAITING_FILTERS")
public class AwaitingFiltersTrackStateHandler implements ITrackStateHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(AwaitingFiltersTrackStateHandler.class);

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
        LOGGER.info("Filters {} are being tracked for chat {}", filters, chatId);

        botService.trackLink(chatId, (AddLinkRequest) dialogStateService.getTrackingLink(chatId));
        LOGGER.info("Link {} has been tracked for chat {}", dialogStateService.getTrackingLink(chatId).getLink(), chatId);
        dialogStateService.clear(chatId);
        LOGGER.info("State has been cleared for chat {}", chatId);
        return state.getMessage();
    }
}
