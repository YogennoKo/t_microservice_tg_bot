package backend.academy.scrapper.repositories;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import backend.academy.models.models.Link;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkRepository implements ILinkRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(InMemoryLinkRepository.class);
    private final IChatLinkRepository chatLinkRepository;
    private final Map<Long, Link> links = new HashMap<>();
    private final Map<String, Long> urlToId = new HashMap<>();
    private long nextId = 1;

    public InMemoryLinkRepository(IChatLinkRepository chatLinkRepository) {
        this.chatLinkRepository = chatLinkRepository;
    }

    @Override
    public Link addLink(String url) {
        if (urlToId.containsKey(url)) {
            return links.get(urlToId.get(url));
        }
        Link link = new Link(nextId++, url, Instant.now());
        links.put(link.getId(), link);
        urlToId.put(url, link.getId());
        LOGGER.info("Added link {}", link.getUrl());
        return link;
    }

    @Override
    public List<Link> getAllLinks() {
        LOGGER.info("Getting all links");
        return List.copyOf(links.values());
    }

    @Override
    public Optional<Link> getLink(Long id) {
        LOGGER.info("Getting link by id {}", id);
        return Optional.ofNullable(links.get(id));
    }

    @Override
    public Optional<Long> getLinkIdByUrl(String url) {
        LOGGER.info("Getting link id by url {}", url);
        return Optional.ofNullable(urlToId.get(url));
    }

    @Override
    public void updateLastChecked(Long id, Instant now) {
        LOGGER.info("Updating last checked for link {}", id);
        links.get(id).setLastChecked(now);
    }

    @Override
    public void removeLink(Long id) {
        LOGGER.info("Removing link {}", id);
        Link link = links.remove(id);
        urlToId.remove(link.getUrl());
    }

    @Override
    public void cascadeRemoveLink(Long id) {
        LOGGER.info("Cascade removing link {}", id);
        Link link = links.remove(id);
        urlToId.remove(link.getUrl());
        chatLinkRepository.getChatIdsByLinkId(id).forEach(chatId -> chatLinkRepository.removeTracking(chatId, id));
    }
}
