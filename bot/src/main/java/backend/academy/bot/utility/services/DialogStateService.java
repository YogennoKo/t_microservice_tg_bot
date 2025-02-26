package backend.academy.bot.utility.services;

import backend.academy.bot.models.EDialogState;
import backend.academy.models.models.AddLinkRequest;
import backend.academy.models.models.LinkRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DialogStateService {

    private final Map<Long, EDialogState> userStates = new HashMap<>();
    private final Map<Long, LinkRequest> userTrackingLinks = new HashMap<>();

    public void setState(Long chatId, EDialogState state) {
        userStates.put(chatId, state);
    }

    public EDialogState getState(Long chatId) {
        return userStates.getOrDefault(chatId, EDialogState.IDLE);
    }

    public void setTrackingLink(Long chatId, String link) {
        userTrackingLinks.put(chatId, new AddLinkRequest(link, null, null));
    }

    public void setUserTrackingFilters(Long chatId, List<String> filters) {
        LinkRequest request = userTrackingLinks.get(chatId);
        if (request instanceof AddLinkRequest addLinkRequest) {
            addLinkRequest.setFilters(filters);
        }
    }

    public void setUserTrackingTags(Long chatId, List<String> tags) {
        LinkRequest request = userTrackingLinks.get(chatId);
        if (request instanceof AddLinkRequest addLinkRequest) {
            addLinkRequest.setTags(tags);
        }
    }

    public LinkRequest getTrackingLink(Long chatId) {
        return userTrackingLinks.get(chatId);
    }

    public void clear(Long chatId) {
        userStates.remove(chatId);
        userTrackingLinks.remove(chatId);
    }
}
