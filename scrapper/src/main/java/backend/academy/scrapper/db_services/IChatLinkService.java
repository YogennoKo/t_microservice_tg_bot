package backend.academy.scrapper.db_services;

import java.util.List;
import reactor.core.publisher.Mono;

public interface IChatLinkService {
    void addTracking(Long chatId, Long linkId, List<String> tags, List<String> filters);

    List<Long> getTrackedLinks(Long chatId);

    Mono<Void> deleteAllByLink(Long linkId);

    boolean removeTracking(Long chatId, Long linkId);

    List<Long> getChatIdsByLinkId(Long linkId);

    List<String> getTags(Long chatId, Long linkId);

    List<String> getFilters(Long chatId, Long linkId);

    List<String> getAllTags(Long chatId);

    List<Long> getAllLinksByTags(Long chatId, List<String> tag);
}
