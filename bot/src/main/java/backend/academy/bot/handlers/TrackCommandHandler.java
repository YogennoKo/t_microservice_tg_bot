package backend.academy.bot.handlers;

import backend.academy.bot.models.ECommands;
import backend.academy.bot.models.EDialogState;
import backend.academy.bot.utility.services.DialogStateService;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TrackCommandHandler implements ICommandHandler {

    private final DialogStateService dialogStateService;
    private final Map<String, ITrackStateHandler> stateHandlers;


    @Getter
    @Setter
    private String currentMessage = "";

    @Autowired
    public TrackCommandHandler(DialogStateService dialogStateService,
                               Map<String, ITrackStateHandler> stateHandlers) {
        this.dialogStateService = dialogStateService;
        this.stateHandlers = stateHandlers;
    }

    @Override
    public String handleCommand(Long chatId) {
        EDialogState state = dialogStateService.getState(chatId);
        ITrackStateHandler stateHandler = stateHandlers.get(state.name());
        return stateHandler.handleState(chatId, state, currentMessage);
    }

    @Override
    public ECommands getCommand() {
        return ECommands.TRACK;
    }
}
