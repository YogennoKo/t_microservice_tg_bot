package backend.academy.scrapper.services;

import backend.academy.models.models.Link;
import backend.academy.models.models.LinkUpdate;
import backend.academy.scrapper.ScrapperConfig;
import backend.academy.scrapper.repositories.InMemoryChatLinkRepository;
import backend.academy.scrapper.repositories.InMemoryLinkRepository;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class LinkUpdateNotifier implements INotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(LinkUpdateNotifier.class);
    private final RestClient restClient;
    private final InMemoryLinkRepository linkRepository;
    private final InMemoryChatLinkRepository chatLinkRepository;

    public LinkUpdateNotifier(
            RestClient.Builder restClientBuilder,
            InMemoryLinkRepository linkRepository,
            InMemoryChatLinkRepository chatLinkRepository,
            ScrapperConfig scrapperConfig) {
        this.restClient = restClientBuilder.baseUrl(scrapperConfig.botUrl()).build();
        this.linkRepository = linkRepository;
        this.chatLinkRepository = chatLinkRepository;
    }

    @Override
    public void notify(Long id) {
        LinkUpdate linkUpdate = new LinkUpdate(
                id,
                linkRepository.getLink(id).map(Link::getUrl).orElse(""),
                "Обновление ссылки",
                chatLinkRepository.getChatIdsByLinkId(id));

        LOGGER.info("Sending update for link {}", id);

        CompletableFuture.runAsync(() -> {
            try {
                restClient
                        .post()
                        .uri("/updates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .body(linkUpdate)
                        .retrieve()
                        .toBodilessEntity();
                LOGGER.info("Successfully sent update for link {}", id);
            } catch (Exception e) {
                LOGGER.error("Error sending update for link {}", id, e);
            }
        });
    }

    @Override
    public void notifyBrokenLink(Long id) {
        LinkUpdate linkUpdate = new LinkUpdate(
                id,
                linkRepository.getLink(id).map(Link::getUrl).orElse(""),
                "Сломанная ссылка",
                chatLinkRepository.getChatIdsByLinkId(id));

        LOGGER.info("Sending broken link message for link {}", id);

        CompletableFuture.runAsync(() -> {
            try {
                restClient
                        .post()
                        .uri("/broken_links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .body(linkUpdate)
                        .retrieve()
                        .toBodilessEntity();
                LOGGER.info("Successfully sent broken link message for link {}", id);
            } catch (Exception e) {
                LOGGER.error("Error sending broken link message for link {}", id, e);
            }
        });
    }
}
