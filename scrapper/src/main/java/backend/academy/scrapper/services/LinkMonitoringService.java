package backend.academy.scrapper.services;

import backend.academy.models.models.Link;
import backend.academy.scrapper.clients.IClients;
import backend.academy.scrapper.repositories.IChatLinkRepository;
import backend.academy.scrapper.repositories.IChatRepository;
import backend.academy.scrapper.repositories.ILinkRepository;
import backend.academy.scrapper.repositories.InMemoryLinkRepository;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class LinkMonitoringService {

    private final static Logger LOGGER = LoggerFactory.getLogger(LinkMonitoringService.class);
    private final ILinkRepository linkRepository;
    private final LinkUpdateNotifier linkUpdateNotifier;
    private final List<IClients> updateCheckers;


    @Autowired
    public LinkMonitoringService(ILinkRepository linkRepository, LinkUpdateNotifier linkUpdateNotifier,
                                 List<IClients> updateCheckers) {
        this.linkRepository = linkRepository;
        this.linkUpdateNotifier = linkUpdateNotifier;
        this.updateCheckers = updateCheckers;
    }

    @Scheduled(fixedRate = 60 * 1000)
    public void checkForUpdates() {
        LOGGER.info("Checking for updates");
        List<Link> links = linkRepository.getAllLinks();
        for (Link link : links) {
            getLastUpdated(link.getUrl())
                .filter(updatedAt -> updatedAt.isAfter(link.getLastChecked()))
                .doOnNext(updatedAt -> {
                    linkUpdateNotifier.notify(link.getId());
                    linkRepository.updateLastChecked(link.getId(), Instant.now());
                })
                .onErrorResume(e -> {
                    LOGGER.warn("Removing invalid link: {}", link.getUrl());
                    linkUpdateNotifier.notifyBrokenLink(link.getId());
                    linkRepository.cascadeRemoveLink(link.getId());
                    return Mono.empty();
                })
                .subscribe();
        }
    }

    private Mono<Instant> getLastUpdated(String url) {
        LOGGER.info("Checking for updates for {}", url);
        return updateCheckers.stream()
            .filter(checker -> checker.supports(url))
            .findFirst()
            .map(checker -> checker.getLastUpdate(url))
            .orElse(Mono.empty());
    }
}
