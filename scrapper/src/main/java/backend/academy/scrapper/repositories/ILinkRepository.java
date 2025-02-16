package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Link;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public interface ILinkRepository {

    void addLink(Long chatId, Link link);

    void removeLink(Long chatId, String url);

    List<Link> getLinks(Long chatId);

    List<Link> getAllLinks();

    void updateLastChecked(String url, Instant lastChecked);

}
