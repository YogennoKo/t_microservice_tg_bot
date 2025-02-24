package backend.academy.scrapper.repositories;

import java.util.List;

public interface IChatLinkRepository {
    void addTracking(Long chatId, Long linkId, List<String> tags, List<String> filters);

    List<Long> getTrackedLinks(Long chatId);

    List<String> getTags(Long chatId, Long linkId);

    List<String> getFilters(Long chatId, Long linkId);

    boolean removeTracking(Long chatId, Long linkId);

    List<Long> getChatIdsByLinkId(Long linkId);
}
