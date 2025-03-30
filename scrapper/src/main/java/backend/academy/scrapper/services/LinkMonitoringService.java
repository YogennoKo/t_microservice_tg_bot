package backend.academy.scrapper.services;

import backend.academy.scrapper.clients.IClients;
import backend.academy.scrapper.db_services.IChatLinkService;
import backend.academy.scrapper.db_services.ILinkService;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.models.PortalInfo;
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
    private int batchSize;

    @Autowired
    public LinkMonitoringService(
            ILinkService linkService,
            IChatLinkService chatLinkService,
            LinkUpdateNotifier linkUpdateNotifier,
            List<IClients> updateCheckers,
            MonitoringConfig monitoringConfig1,
            MonitoringConfig monitoringConfig) {
        this.linkService = linkService;
        this.chatLinkService = chatLinkService;
        this.linkUpdateNotifier = linkUpdateNotifier;
        this.updateCheckers = updateCheckers;
        this.monitoringConfig = monitoringConfig1;
        this.batchSize = monitoringConfig.getBatchSize();
    }

    @Scheduled(fixedRateString = "${monitoring.update-check-delay-millis}")
    public void checkForUpdates() {
        LOGGER.info("Starting update check for links in batches of {}", batchSize);

        int offset = 0;
        batchSize = monitoringConfig.getBatchSize();
        while (true) {
            List<Link> linksBatch = linkService.getLinksBatch(offset, batchSize);
            LOGGER.info("Batch size: {}", linksBatch.size());
            if (linksBatch.isEmpty()) {
                break;
            } else if (linksBatch.size() < batchSize) {
                LOGGER.info("Last batch size: {}", linksBatch.size());
                batchSize = linksBatch.size();
            }

            LOGGER.info("Processing batch from offset {} with size {}", offset, linksBatch.size());
            int threadCount = Math.max(1, monitoringConfig.getThreadCount());
            int partitionSize = Math.max(1, batchSize / threadCount);

            List<List<Link>> partitions = partition(linksBatch, partitionSize);

            List<CompletableFuture<Void>> futures = partitions.stream()
                    .map(batch -> CompletableFuture.runAsync(() -> processBatch(batch)))
                    .toList();

            // Ждем завершения всех потоков
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            offset += batchSize;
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
                        .onErrorResume(e -> handleInvalidLink(link, e)))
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

    private <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            partitions.add(new ArrayList<>(list.subList(i, Math.min(i + size, list.size()))));
        }
        return partitions;
    }
}
