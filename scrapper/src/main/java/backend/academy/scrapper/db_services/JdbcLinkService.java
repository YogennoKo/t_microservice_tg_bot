package backend.academy.scrapper.db_services;

import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.repositories.JdbcLinkRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
public class JdbcLinkService implements ILinkService {

    private final JdbcLinkRepository jdbcLinkRepository;

    @Autowired
    public JdbcLinkService(JdbcLinkRepository jdbcLinkRepository) {
        this.jdbcLinkRepository = jdbcLinkRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public Link addLink(String url) {
        log.info("Adding link {}", url);
        return jdbcLinkRepository.getByUrl(url).orElseGet(() -> {
            Link newLink = new Link();
            newLink.setUrl(url);
            newLink.setLastChecked(Instant.now());
            return jdbcLinkRepository.save(newLink);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Link> getLink(Long id) {
        log.info("Getting link by id {}", id);
        return jdbcLinkRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> getLinkIdByUrl(String url) {
        log.info("Getting link id by url {}", url);
        return jdbcLinkRepository.getLinkIdByUrl(url);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Link> getLinksBatch(int offset, int limit) {
        log.info("Getting links batch from offset {} with limit {}", offset, limit);
        return jdbcLinkRepository.findNextBatch(offset, limit);
    }

    @Override
    @Transactional
    public Mono<Void> updateLastChecked(Long id, Instant now) {
        log.info("Updating last checked for link {}", id);
        return Mono.fromRunnable(() -> jdbcLinkRepository.updateLastChecked(id, now));
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public void removeLink(Long id) {
        jdbcLinkRepository.deleteById(id);
        log.info("Removed link {}", id);
    }
}
