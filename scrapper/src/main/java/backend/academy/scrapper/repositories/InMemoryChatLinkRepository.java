package backend.academy.scrapper.repositories;

import backend.academy.models.models.ChatLink;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryChatLinkRepository implements IChatLinkRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(InMemoryChatLinkRepository.class);
    private final Map<Long, Set<ChatLink>> chatLinks = new HashMap<>();

    @Override
    public void addTracking(Long chatId, Long linkId, List<String> tags, List<String> filters) {
        chatLinks.putIfAbsent(chatId, new HashSet<>());
        chatLinks.get(chatId).add(new ChatLink(chatId, linkId, tags, filters));
        LOGGER.info("Chat {} is now tracking link {}", chatId, linkId);
    }

    @Override
    public List<Long> getTrackedLinks(Long chatId) {
        LOGGER.info("Getting tracked links for chat {}", chatId);
        return chatLinks.getOrDefault(chatId, Collections.emptySet()).stream()
                .map(ChatLink::getLinkId)
                .toList();
    }

    @Override
    public List<String> getTags(Long chatId, Long linkId) {
        LOGGER.info("Getting tags for chat {} and link {}", chatId, linkId);
        return chatLinks.getOrDefault(chatId, Collections.emptySet()).stream()
                .filter(link -> link.getLinkId().equals(linkId))
                .findFirst()
                .map(ChatLink::getTags)
                .orElse(List.of());
    }

    @Override
    public List<String> getFilters(Long chatId, Long linkId) {
        LOGGER.info("Getting filters for chat {} and link {}", chatId, linkId);
        return chatLinks.getOrDefault(chatId, Collections.emptySet()).stream()
                .filter(link -> link.getLinkId().equals(linkId))
                .findFirst()
                .map(ChatLink::getFilters)
                .orElse(List.of());
    }

    @Override
    public boolean removeTracking(Long chatId, Long linkId) {
        LOGGER.info("Removing tracking for chat {} and link {}", chatId, linkId);
        return chatLinks.containsKey(chatId)
                && chatLinks.get(chatId).removeIf(link -> link.getLinkId().equals(linkId));
    }

    @Override
    public List<Long> getChatIdsByLinkId(Long linkId) {
        LOGGER.info("Getting chat ids by link id {}", linkId);
        return chatLinks.entrySet().stream()
                .filter(entry -> entry.getValue().stream()
                        .anyMatch(link -> link.getLinkId().equals(linkId)))
                .map(Map.Entry::getKey)
                .toList();
    }
}
