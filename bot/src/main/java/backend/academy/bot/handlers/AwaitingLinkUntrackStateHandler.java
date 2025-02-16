package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.models.RemoveLinkRequest;
import backend.academy.bot.services.BotService;
import backend.academy.bot.services.DialogStateService;
import backend.academy.bot.services.LinkValidatorService;
import org.springframework.stereotype.Component;

@Component("AWAITING_UNTRACKED_LINK")
public class AwaitingLinkUntrackStateHandler implements IUntrackStateHandler {

    private final DialogStateService dialogStateService;
    private final BotService botService;

    public AwaitingLinkUntrackStateHandler(DialogStateService dialogStateService, BotService botService) {
        this.dialogStateService = dialogStateService;
        this.botService = botService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        if (!LinkValidatorService.isValidUrl(message)) {
            return "Ошибка: введите корректную ссылку на GitHub или Stack Overflow.";
        }
        botService.untrackLink(chatId, new RemoveLinkRequest(message));
        dialogStateService.clear(chatId);
        return state.getMessage();
    }
}
