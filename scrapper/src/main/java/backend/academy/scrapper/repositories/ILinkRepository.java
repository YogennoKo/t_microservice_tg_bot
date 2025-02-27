package backend.academy.scrapper.repositories;

import backend.academy.models.models.Link;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ILinkRepository {

    Link addLink(String url);

    List<Link> getAllLinks();

    Optional<Link> getLink(Long id);

    Optional<Long> getLinkIdByUrl(String url);

    void updateLastChecked(Long id, Instant now);

    void removeLink(Long id);

    void cascadeRemoveLink(Long id);

}
