package backend.academy.scrapper.db_services;

import backend.academy.scrapper.repositories.JdbcChatLinkRepository;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
public class JdbcChatLinkService implements IChatLinkService {

    private final JdbcChatLinkRepository chatLinkRepository;

    @Autowired
    public JdbcChatLinkService(JdbcChatLinkRepository chatLinkRepository) {
        this.chatLinkRepository = chatLinkRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public void addTracking(Long chatId, Long linkId, List<String> tags, List<String> filters) {
        log.info("Adding tracking for chat {} and link {}", chatId, linkId);
        chatLinkRepository.save(chatId, linkId, tags, filters);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#chatId")
    public List<Long> getTrackedLinks(Long chatId) {
        log.info("Getting tracked links for chat {}", chatId);
        return chatLinkRepository.findByChat(chatId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#linkId")
    public List<Long> getChatIdsByLinkId(Long linkId) {
        log.info("Getting chat IDs for link {}", linkId);
        return chatLinkRepository.findByLink(linkId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#chatId + #linkId")
    public List<String> getTags(Long chatId, Long linkId) {
        log.info("Getting tags for chat {} and link {}", chatId, linkId);
        return chatLinkRepository.findTags(chatId, linkId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#chatId + #linkId")
    public List<String> getFilters(Long chatId, Long linkId) {
        log.info("Getting filters for chat {} and link {}", chatId, linkId);
        return chatLinkRepository.findFilters(chatId, linkId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#chatId")
    public List<String> getAllTags(Long chatId) {
        log.info("Getting all tags for chat {}", chatId);
        return chatLinkRepository.findAllTags(chatId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getAllLinksByTags(Long chatId, List<String> tags) {
        log.info("Getting all links by tags for chat {} and tags {}", chatId, tags);
        return chatLinkRepository.findAllLinksByTags(chatId, tags);
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public Mono<Void> deleteAllByLink(Long linkId) {
        chatLinkRepository.deleteByLink(linkId);
        log.info("Deleted all chat links for link {}", linkId);
        return Mono.empty();
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public boolean removeTracking(Long chatId, Long linkId) {
        log.info("Removing tracking for chat {} and link {}", chatId, linkId);
        return chatLinkRepository.delete(chatId, linkId);
    }
}
