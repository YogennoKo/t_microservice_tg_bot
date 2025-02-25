package backend.academy.bot.services;

import backend.academy.bot.models.AddLinkRequest;
import backend.academy.bot.models.ListLinksResponse;
import backend.academy.bot.models.RemoveLinkRequest;
import reactor.core.publisher.Mono;

public interface IService {
    void trackLink(Long chatId, AddLinkRequest request);
    void untrackLink(Long chatId, RemoveLinkRequest request);
    Mono<ListLinksResponse> getTrackedLinks(Long chatId);
    void addChat(Long chatId);
    void removeChat(Long chatId);
}
