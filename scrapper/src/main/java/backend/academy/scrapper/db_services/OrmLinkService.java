package backend.academy.scrapper.db_services;

import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.repositories.OrmLinkRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@ConditionalOnProperty(name = "access-type", havingValue = "ORM")
public class OrmLinkService implements ILinkService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrmLinkService.class);
    private final OrmLinkRepository ormLinkRepository;

    @Autowired
    public OrmLinkService(OrmLinkRepository ormLinkRepository) {
        this.ormLinkRepository = ormLinkRepository;
    }

    @Override
    @Modifying
    @Transactional
    public Link addLink(String url) {
        LOGGER.info("Adding link {}", url);
        Link link = ormLinkRepository.getByUrl(url);
        if (link != null) {
            LOGGER.info("Link already exists {}", url);
            return link;
        }

        link = new Link();
        link.setUrl(url);
        link.setLastChecked(Instant.now());
        return ormLinkRepository.save(link);
    }

    @Override
    public List<Link> getAllLinks() {
        LOGGER.info("Getting all links");
        return ormLinkRepository.findAll();
    }

    @Override
    public Optional<Link> getLink(Long id) {
        LOGGER.info("Getting link by id {}", id);
        return ormLinkRepository.findById(id);
    }

    @Override
    public Optional<Long> getLinkIdByUrl(String url) {
        LOGGER.info("Getting link id by url {}", url);
        Link link = ormLinkRepository.getByUrl(url);
        return link != null ? Optional.of(link.getLinkId()) : Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Link> getLinksBatch(int offset, int limit) {
        LOGGER.info("Getting links batch from offset {} with limit {}", offset, limit);
        return ormLinkRepository.findNextBatch(offset, limit,
            Instant.now().minus(2, ChronoUnit.MINUTES));
    }

    @Override
    @Transactional
    public Mono<Void> updateLastChecked(Long id, Instant now) {
        LOGGER.info("Updating last checked for link {}", id);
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
        LOGGER.info("Removed link {}", id);
    }
}
