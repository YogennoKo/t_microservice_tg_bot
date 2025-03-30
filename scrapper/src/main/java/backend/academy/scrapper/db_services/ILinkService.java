package backend.academy.scrapper.db_services;

import backend.academy.scrapper.models.Link;
import reactor.core.publisher.Mono;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ILinkService {

    Link addLink(String url);

    List<Link> getAllLinks();

    Optional<Link> getLink(Long id);

    Optional<Long> getLinkIdByUrl(String url);

    Mono<Void> updateLastChecked(Long id, Instant now);

    void removeLink(Long id);

    List<Link> getLinksBatch(int limit, int offset);
}
