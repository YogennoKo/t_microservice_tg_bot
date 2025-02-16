package backend.academy.bot.services;

import backend.academy.bot.models.AddLinkRequest;
import backend.academy.bot.models.LinkResponse;
import backend.academy.bot.models.RemoveLinkRequest;
import reactor.core.publisher.Mono;
import java.util.List;

public interface IService {
    void trackLink(Long chatId, AddLinkRequest request);
    void untrackLink(Long chatId, RemoveLinkRequest request);
    Mono<List<LinkResponse>> getTrackedLinks(Long chatId);
    void addChat(Long chatId);
    void removeChat(Long chatId);
}
