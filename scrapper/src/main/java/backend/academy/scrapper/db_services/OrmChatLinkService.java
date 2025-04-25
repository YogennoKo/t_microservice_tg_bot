package backend.academy.scrapper.db_services;

import backend.academy.scrapper.models.Chat;
import backend.academy.scrapper.models.ChatLink;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.repositories.OrmChatLinkRepository;
import backend.academy.scrapper.repositories.OrmChatRepository;
import backend.academy.scrapper.repositories.OrmLinkRepository;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
public class OrmChatLinkService implements IChatLinkService {

    private final OrmChatLinkRepository chatLinkRepository;
    private final OrmChatRepository chatRepository;
    private final OrmLinkRepository linkRepository;

    @Autowired
    public OrmChatLinkService(
            OrmChatLinkRepository chatLinkRepository,
            OrmChatRepository chatRepository,
            OrmLinkRepository linkRepository) {
        this.chatLinkRepository = chatLinkRepository;
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public void addTracking(Long chatId, Long linkId, List<String> tags, List<String> filters) {
        log.info("Adding tracking for chat {} and link {}", chatId, linkId);
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));
        Link link = linkRepository.findById(linkId).orElseThrow(() -> new RuntimeException("Link not found"));

        ChatLink chatLink = new ChatLink(chat, link, tags, filters);
        chatLinkRepository.save(chatLink);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#chatId")
    public List<Long> getTrackedLinks(Long chatId) {
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));
        log.info("Getting tracked links for chat {}", chatId);
        return chatLinkRepository.findByChat(chat).stream()
                .map(chatLink -> chatLink.getLink().getLinkId())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#linkId")
    public List<Long> getChatIdsByLinkId(Long linkId) {
        Link link = linkRepository.findById(linkId).orElseThrow(() -> new RuntimeException("Link not found"));
        log.info("Getting chat IDs for link {}", linkId);
        return chatLinkRepository.findByLink(link).stream()
                .map(chatLink -> chatLink.getChat().getChatId())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#chatId + #linkId")
    public List<String> getTags(Long chatId, Long linkId) {
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));
        Link link = linkRepository.findById(linkId).orElseThrow(() -> new RuntimeException("Link not found"));
        log.info("Getting tags for chat {} and link {}", chatId, linkId);
        return chatLinkRepository
                .findByChatAndLink(chat, link)
                .map(ChatLink::getTags)
                .orElseThrow(() -> new RuntimeException("ChatLink not found"));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#chatId + #linkId")
    public List<String> getFilters(Long chatId, Long linkId) {
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));
        Link link = linkRepository.findById(linkId).orElseThrow(() -> new RuntimeException("Link not found"));
        log.info("Getting filters for chat {} and link {}", chatId, linkId);
        return chatLinkRepository
                .findByChatAndLink(chat, link)
                .map(ChatLink::getFilters)
                .orElseThrow(() -> new RuntimeException("ChatLink not found"));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "chatLinks", key = "#chatId")
    public List<String> getAllTags(Long chatId) {
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));
        log.info("Getting all tags for chat {}", chatId);
        return chatLinkRepository.findByChat(chat).stream()
                .flatMap(chatLink -> chatLink.getTags().stream())
                .distinct()
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getAllLinksByTags(Long chatId, List<String> tags) {
        log.info("Getting all links by tags for chat {}", chatId);
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));
        return chatLinkRepository.findByChatAndTagsContainingAll(chat, tags, tags.size()).stream()
                .map(chatLink -> chatLink.getLink().getLinkId())
                .toList();
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public Mono<Void> deleteAllByLink(Long linkId) {
        Link link = linkRepository.findById(linkId).orElseThrow(() -> new RuntimeException("Link not found"));
        chatLinkRepository.deleteByLink(link);
        log.info("Deleted all chat links for link {}", linkId);
        return null;
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public boolean removeTracking(Long chatId, Long linkId) {
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));
        Link link = linkRepository.findById(linkId).orElseThrow(() -> new RuntimeException("Link not found"));
        log.info("Removing tracking for chat {} and link {}", chatId, linkId);
        return chatLinkRepository
                .findByChatAndLink(chat, link)
                .map(chatLink -> {
                    try {
                        chatLinkRepository.delete(chatLink);
                        return true;
                    } catch (ObjectOptimisticLockingFailureException e) {
                        log.warn(
                                "Optimistic locking failure while deleting ChatLink for chat {} and link {}",
                                chatId,
                                linkId);
                        return false;
                    }
                })
                .orElse(false);
    }
}
