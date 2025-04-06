package backend.academy.scrapper.services;

import backend.academy.models.models.LinkUpdate;
import backend.academy.scrapper.ScrapperConfig;
import backend.academy.scrapper.db_services.IChatLinkService;
import backend.academy.scrapper.db_services.ILinkService;
import backend.academy.scrapper.models.GitHubUpdateInfo;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.models.StackOverflowUpdateInfo;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class LinkUpdateNotifier implements INotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(LinkUpdateNotifier.class);
    private static final String UPDATE_TEMPLATE =
            "Тема: %s%n" + "Пользователь: %s%n" + "Создано в: %s%n" + "Обновлено в: %s%n" + "Тело обновления: %s";

    private final RestClient restClient;
    private final ILinkService linkService;
    private final IChatLinkService chatLinkRepository;

    @Autowired
    public LinkUpdateNotifier(
            RestClient.Builder restClientBuilder,
            ILinkService linkService,
            IChatLinkService chatLinkRepository,
            ScrapperConfig scrapperConfig) {
        this.restClient = restClientBuilder.baseUrl(scrapperConfig.botUrl()).build();
        this.linkService = linkService;
        this.chatLinkRepository = chatLinkRepository;
    }

    @Override
    public void notify(Long id, Object data) {

        LinkUpdate linkUpdate = new LinkUpdate(
                id,
                linkService.getLink(id).map(Link::getUrl).orElse(""),
                getDescription(data),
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
                linkService.getLink(id).map(Link::getUrl).orElse(""),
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

    public String getDescription(Object data) {

        if (data instanceof GitHubUpdateInfo info) {
            return String.format(
                    UPDATE_TEMPLATE,
                    info.getTitle(),
                    info.getUser(),
                    info.getCreatedAt(),
                    info.getUpdated_at(),
                    info.getBody());
        } else if (data instanceof StackOverflowUpdateInfo info) {
            return String.format(
                    UPDATE_TEMPLATE,
                    info.getTheme(),
                    info.getUser(),
                    info.getCreatedAt(),
                    info.getUpdated_at(),
                    info.getBody());
        } else {
            LOGGER.error("Unknown data type: {}", data.getClass());
            return "";
        }
    }
}
