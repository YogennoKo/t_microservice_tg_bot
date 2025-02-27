package backend.academy.bot.services;

import backend.academy.models.models.AddLinkRequest;
import backend.academy.models.models.ListLinksResponse;
import backend.academy.models.models.RemoveLinkRequest;
import reactor.core.publisher.Mono;

public interface IService {
    String trackLink(Long chatId, AddLinkRequest request);

    void untrackLink(Long chatId, RemoveLinkRequest request);

    ListLinksResponse getTrackedLinks(Long chatId);

    void addChat(Long chatId);

    void removeChat(Long chatId);
}
