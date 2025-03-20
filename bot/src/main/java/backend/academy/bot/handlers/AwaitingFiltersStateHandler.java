package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.BotService;
import backend.academy.bot.utility.services.DialogStateService;
import backend.academy.models.models.AddLinkRequest;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("AWAITING_FILTERS")
public class AwaitingFiltersStateHandler implements IStateHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(AwaitingFiltersStateHandler.class);

    private final DialogStateService dialogStateService;
    private final BotService botService;

    @Autowired
    public AwaitingFiltersStateHandler(DialogStateService dialogStateService, BotService botService) {
        this.dialogStateService = dialogStateService;
        this.botService = botService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        List<String> filters =
                message.equalsIgnoreCase("/skip") || message.isBlank() ? List.of() : List.of(message.split(" "));

        dialogStateService.setUserTrackingFilters(chatId, filters);
        LOGGER.info("Filters {} are being tracked for chat {}", filters, chatId);

        AddLinkRequest linkRequest = (AddLinkRequest) dialogStateService.getTrackingLink(chatId);

        String response = botService.trackLink(chatId, linkRequest);

        dialogStateService.clear(chatId);
        LOGGER.info("Dialog state has been cleared for chat {}", chatId);

        if (!Objects.equals(response, "")) {
            LOGGER.error("Error while tracking link: {}", response);
            return response;
        }

        LOGGER.info("Link has been tracked for chat {}", chatId);
        return state.getMessage();
    }
}
