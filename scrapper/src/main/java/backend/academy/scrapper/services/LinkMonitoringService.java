package backend.academy.scrapper.services;

import backend.academy.scrapper.clients.IClients;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.models.PortalInfo;
import backend.academy.scrapper.db_services.IChatLinkService;
import backend.academy.scrapper.db_services.ILinkService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class LinkMonitoringService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LinkMonitoringService.class);
    private final ILinkService linkService;
    private final IChatLinkService chatLinkService;
    private final LinkUpdateNotifier linkUpdateNotifier;
    private final List<IClients> updateCheckers;
    private final MonitoringConfig monitoringConfig;

    @Autowired
    public LinkMonitoringService(ILinkService linkService, IChatLinkService chatLinkService,
                                 LinkUpdateNotifier linkUpdateNotifier,
                                 List<IClients> updateCheckers, MonitoringConfig monitoringConfig) {
        this.linkService = linkService;
        this.chatLinkService = chatLinkService;
        this.linkUpdateNotifier = linkUpdateNotifier;
        this.updateCheckers = updateCheckers;
        this.monitoringConfig = monitoringConfig;
    }

    @Scheduled(fixedRateString = "${monitoring.update-check-delay-millis}")
    public void checkForUpdates() {
        LOGGER.info("Starting update check for links in batches of {}", monitoringConfig.getBatchSize());

        int offset = 0;
        while (true) {
            List<Link> linksBatch = linkService.getLinksBatch(offset, monitoringConfig.getBatchSize());
            LOGGER.info("Batch size: {}", linksBatch.size());
            if (linksBatch.isEmpty()) {
                break;
            }

            LOGGER.info("Processing batch from offset {} with size {}", offset, linksBatch.size());

            List<List<Link>> partitions = partition(linksBatch,
                monitoringConfig.getBatchSize() / monitoringConfig.getThreadCount());

            List<CompletableFuture<Void>> futures = partitions.stream()
                .map(batch -> CompletableFuture.runAsync(() -> processBatch(batch)))
                .toList();

            // Ждем завершения всех потоков
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            offset += monitoringConfig.getBatchSize();
        }
    }


    private void processBatch(List<Link> links) {
        Flux.fromIterable(links)
            .parallel(monitoringConfig.getThreadCount())
            .runOn(Schedulers.parallel())
            .flatMap(link -> getLastUpdated(link.getUrl())
                .filter(updateInfo -> updateInfo.getUpdated_at().isAfter(link.getLastChecked()))
                .flatMap(updateInfo -> {
                    linkUpdateNotifier.notify(link.getLinkId(), updateInfo);
                    return linkService.updateLastChecked(link.getLinkId(), Instant.now());
                })
                .onErrorResume(e -> handleInvalidLink(link, e))
            )
            .sequential()
            .subscribe();
    }

    private Mono<Void> handleInvalidLink(Link link, Throwable e) {
        LOGGER.error("Error checking link {}: {}", link.getUrl(), e.getMessage());
        LOGGER.warn("Removing invalid link: {}", link.getUrl());
        linkUpdateNotifier.notifyBrokenLink(link.getLinkId());
        return chatLinkService.deleteAllByLink(link.getLinkId());
    }

    private Mono<PortalInfo> getLastUpdated(String url) {
        return updateCheckers.stream()
            .filter(checker -> checker.supports(url))
            .findFirst()
            .map(checker -> checker.getLastUpdate(url))
            .orElse(Mono.empty());
    }

    private static <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            partitions.add(list.subList(i, Math.min(i + size, list.size())));
        }
        return partitions;
    }
}
