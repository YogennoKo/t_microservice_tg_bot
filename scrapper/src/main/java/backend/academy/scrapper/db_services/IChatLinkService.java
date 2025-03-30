package backend.academy.scrapper.db_services;

import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

public interface IChatLinkService {
    void addTracking(Long chatId, Long linkId, List<String> tags, List<String> filters);

    List<Long> getTrackedLinks(Long chatId);

    @Modifying
    @Transactional
    Mono<Void> deleteAllByLink(Long linkId);

    boolean removeTracking(Long chatId, Long linkId);

    List<Long> getChatIdsByLinkId(Long linkId);

    List<String> getTags(Long chatId, Long linkId);

    List<String> getFilters(Long chatId, Long linkId);
}
