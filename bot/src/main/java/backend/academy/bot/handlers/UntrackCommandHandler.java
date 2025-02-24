package backend.academy.bot.handlers;

import backend.academy.bot.models.ECommands;
import backend.academy.bot.models.EDialogState;
import backend.academy.bot.utility.services.DialogStateService;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
public class UntrackCommandHandler implements ICommandHandler {

    private final DialogStateService dialogStateService;
    private final Map<String, IUntrackStateHandler> stateHandlers;

    @Getter
    @Setter
    private String currentMessage = "";

    public UntrackCommandHandler(DialogStateService dialogStateService, Map<String, IUntrackStateHandler> stateHandlers) {
        this.dialogStateService = dialogStateService;
        this.stateHandlers = stateHandlers;
    }

    @Override
    public String handleCommand(Long chatId) {
        EDialogState state = dialogStateService.getState(chatId);
        IUntrackStateHandler stateHandler = stateHandlers.get(state.name());
        return stateHandler.handleState(chatId, state, currentMessage);
    }

    @Override
    public ECommands getCommand() {
        return ECommands.UNTRACK;
    }

}
