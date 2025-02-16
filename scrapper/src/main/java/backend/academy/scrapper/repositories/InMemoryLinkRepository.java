package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Link;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;
import static com.fasterxml.jackson.databind.type.LogicalType.Collection;

@Repository
public class InMemoryLinkRepository implements ILinkRepository {
    private final Map<Long, List<Link>> linksByChat = new ConcurrentHashMap<>();

    @Override
    public void addLink(Long chatId, Link link) {
        linksByChat.computeIfAbsent(chatId, k -> new ArrayList<>()).add(link);
    }

    @Override
    public void removeLink(Long chatId, String url) {
        linksByChat.computeIfPresent(chatId, (k, links) -> {
            links.removeIf(link -> link.getUrl().equals(url));
            return links.isEmpty() ? null : links;
        });
    }

    @Override
    public List<Link> getLinks(Long chatId) {
        return linksByChat.getOrDefault(chatId, Collections.emptyList());
    }

    @Override
    public List<Link> getAllLinks() {
        return linksByChat.values().stream().flatMap(List::stream).collect(Collectors.toList());
    }

    @Override
    public void updateLastChecked(String url, Instant lastChecked) {
        linksByChat.values().forEach(links -> links.stream()
                .filter(link -> link.getUrl().equals(url))
                .forEach(link -> link.setLastChecked(lastChecked)));
    }
}
