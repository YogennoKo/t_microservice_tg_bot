package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.utility.services.DialogStateService;
import backend.academy.bot.utility.services.LinkValidatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("AWAITING_LINK")
public class AwaitingLinkTrackStateHandler implements ITrackStateHandler {

    private final DialogStateService dialogStateService;
    private static final Logger LOGGER = LoggerFactory.getLogger(AwaitingLinkTrackStateHandler.class);

    @Autowired
    public AwaitingLinkTrackStateHandler(DialogStateService dialogStateService) {
        this.dialogStateService = dialogStateService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        if (!LinkValidatorService.isValidUrl(message)) {
            LOGGER.info("Invalid URL: {}", message);
            return "Ошибка: введите корректную ссылку на GitHub или Stack Overflow.";
        }
        dialogStateService.setTrackingLink(chatId, message);
        LOGGER.info("Link {} is being tracked for chat {}", message, chatId);
        dialogStateService.setState(chatId, EDialogState.AWAITING_TAGS);
        LOGGER.info("State has been changed to AWAITING_TAGS for chat {}", chatId);
        return state.getMessage();
    }
}
