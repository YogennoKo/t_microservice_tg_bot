package backend.academy.scrapper.db_services;

import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.repositories.OrmLinkRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
public class OrmLinkService implements ILinkService {

    private final OrmLinkRepository ormLinkRepository;

    @Autowired
    public OrmLinkService(OrmLinkRepository ormLinkRepository) {
        this.ormLinkRepository = ormLinkRepository;
    }

    @Override
    @Modifying
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public Link addLink(String url) {
        log.info("Adding link {}", url);
        Link link = ormLinkRepository.getByUrl(url);
        if (link != null) {
            log.warn("Link already exists {}", url);
            return link;
        }

        link = new Link();
        link.setUrl(url);
        link.setLastChecked(Instant.now());
        return ormLinkRepository.save(link);
    }

    @Override
    public Optional<Link> getLink(Long id) {
        log.info("Getting link by id {}", id);
        return ormLinkRepository.findById(id);
    }

    @Override
    public Optional<Long> getLinkIdByUrl(String url) {
        log.info("Getting link id by url {}", url);
        Link link = ormLinkRepository.getByUrl(url);
        return link != null ? Optional.of(link.getLinkId()) : Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Link> getLinksBatch(int offset, int limit) {
        log.info("Getting links batch from offset {} with limit {}", offset, limit);
        return ormLinkRepository.findNextBatch(offset, limit, Instant.now().minus(2, ChronoUnit.MINUTES));
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public Mono<Void> updateLastChecked(Long id, Instant now) {
        log.info("Updating last checked for link {}", id);
        return Mono.fromRunnable(() -> {
            Link link = ormLinkRepository.findById(id).orElseThrow();
            link.setLastChecked(now);
            ormLinkRepository.save(link);
        });
    }

    @Override
    @Modifying
    @Transactional
    public void removeLink(Long id) {
        ormLinkRepository.deleteById(id);
        log.info("Removed link {}", id);
    }
}
