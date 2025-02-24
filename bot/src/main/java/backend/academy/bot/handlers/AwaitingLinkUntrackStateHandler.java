package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.models.RemoveLinkRequest;
import backend.academy.bot.services.BotService;
import backend.academy.bot.utility.services.DialogStateService;
import backend.academy.bot.utility.services.LinkValidatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("AWAITING_UNTRACKED_LINK")
public class AwaitingLinkUntrackStateHandler implements IUntrackStateHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(AwaitingLinkUntrackStateHandler.class);

    private final DialogStateService dialogStateService;
    private final BotService botService;

    public AwaitingLinkUntrackStateHandler(DialogStateService dialogStateService, BotService botService) {
        this.dialogStateService = dialogStateService;
        this.botService = botService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        if (!LinkValidatorService.isValidUrl(message)) {
            LOGGER.info("Invalid URL: {}", message);
            return "Ошибка: введите корректную ссылку на GitHub или Stack Overflow.";
        }
        botService.untrackLink(chatId, new RemoveLinkRequest(message));
        LOGGER.info("Link {} has been untracked for chat {}", message, chatId);
        dialogStateService.clear(chatId);
        LOGGER.info("State has been cleared for chat {}", chatId);
        return state.getMessage();
    }
}
