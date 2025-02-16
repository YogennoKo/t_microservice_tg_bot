package backend.academy.scrapper.services;

import backend.academy.scrapper.clients.IClients;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.repositories.ILinkRepository;
import backend.academy.scrapper.repositories.InMemoryLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LinkMonitoringService {
    private final ILinkRepository linkRepository;
    private final LinkUpdateNotifier linkUpdateNotifier;
    private final List<IClients> updateCheckers;

    @Scheduled(fixedRate = 60 * 1000) // 1 minute
    public void checkForUpdates() {
        List<Link> links = linkRepository.getAllLinks();
        for (Link link : links) {
            getLastUpdated(link.getUrl())
                .filter(updatedAt -> updatedAt.isAfter(link.getLastChecked()))
                .doOnNext(updatedAt -> {
                    linkUpdateNotifier.notify(link.getUrl());
                    linkRepository.updateLastChecked(link.getUrl(), Instant.now());
                })
                .subscribe();
        }
    }

    private Mono<Instant> getLastUpdated(String url) {
        return updateCheckers.stream()
            .filter(checker -> checker.supports(url))
            .findFirst()
            .map(checker -> checker.getLastUpdated(url))
            .orElse(Mono.empty());
    }
}
