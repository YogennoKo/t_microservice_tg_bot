package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.DialogStateService;
import backend.academy.bot.services.LinkValidatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("AWAITING_LINK")
public class AwaitingLinkTrackStateHandler implements ITrackStateHandler {

    private final DialogStateService dialogStateService;

    @Autowired
    public AwaitingLinkTrackStateHandler(DialogStateService dialogStateService) {
        this.dialogStateService = dialogStateService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        if (!LinkValidatorService.isValidUrl(message)) {
            return "Ошибка: введите корректную ссылку на GitHub или Stack Overflow.";
        }
        dialogStateService.setTrackingLink(chatId, message);
        dialogStateService.setState(chatId, EDialogState.AWAITING_TAGS);
        return state.getMessage();
    }
}
