package backend.academy.scrapper.db_services;

import backend.academy.scrapper.repositories.JdbcChatLinkRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@ConditionalOnProperty(name = "access-type", havingValue = "SQL")
public class JdbcChatLinkService implements IChatLinkService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcChatLinkService.class);
    private final JdbcChatLinkRepository chatLinkRepository;

    @Autowired
    public JdbcChatLinkService(JdbcChatLinkRepository chatLinkRepository) {
        this.chatLinkRepository = chatLinkRepository;
    }

    @Override
    public void addTracking(Long chatId, Long linkId, List<String> tags, List<String> filters) {
        LOGGER.info("Adding tracking for chat {} and link {}", chatId, linkId);
        chatLinkRepository.save(chatId, linkId, tags, filters);
    }

    @Override
    public List<Long> getTrackedLinks(Long chatId) {
        return chatLinkRepository.findByChat(chatId);
    }

    @Override
    public List<Long> getChatIdsByLinkId(Long linkId) {
        return chatLinkRepository.findByLink(linkId);
    }

    @Override
    public List<String> getTags(Long chatId, Long linkId) {
        return chatLinkRepository.findTags(chatId, linkId);
    }

    @Override
    public List<String> getFilters(Long chatId, Long linkId) {
        return chatLinkRepository.findFilters(chatId, linkId);
    }

    @Override
    public List<String> getAllTags(Long chatId) {
        return chatLinkRepository.findAllTags(chatId);
    }

    @Override
    public Mono<Void> deleteAllByLink(Long linkId) {
        chatLinkRepository.deleteByLink(linkId);
        return Mono.empty();
    }

    @Override
    public boolean removeTracking(Long chatId, Long linkId) {
        return chatLinkRepository.delete(chatId, linkId);
    }
}
