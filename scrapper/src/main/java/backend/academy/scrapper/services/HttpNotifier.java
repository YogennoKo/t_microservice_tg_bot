package backend.academy.scrapper.services;

import backend.academy.models.models.LinkUpdate;
import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.db_services.IChatLinkService;
import backend.academy.scrapper.db_services.ILinkService;
import backend.academy.scrapper.models.Link;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.concurrent.CompletableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.message-transport", havingValue = "HTTP")
public class HttpNotifier implements INotifier {

    private static final String UPDATE_TEMPLATE =
            "Тема: %s%n" + "Пользователь: %s%n" + "Создано в: %s%n" + "Обновлено в: %s%n" + "Тело обновления: %s";

    private final RestClient restClient;
    private final ILinkService linkService;
    private final IChatLinkService chatLinkRepository;
    private final KafkaNotifier kafkaNotifier;

    @Autowired
    public HttpNotifier(
            RestClient.Builder restClientBuilder,
            ILinkService linkService,
            IChatLinkService chatLinkRepository,
            ScrapperConfig scrapperConfig,
            @Lazy KafkaNotifier kafkaNotifier) {
        this.kafkaNotifier = kafkaNotifier;
        this.restClient = restClientBuilder.baseUrl(scrapperConfig.botUrl()).build();
        this.linkService = linkService;
        this.chatLinkRepository = chatLinkRepository;
    }

    @Override
    @Retry(name = "defaultRetry")
    @CircuitBreaker(name = "defaultCircuitBreaker", fallbackMethod = "fallback")
    public void notify(Long id, Object data, Boolean isBroken) {

        LinkUpdate linkUpdate = createLinkUpdate(id, data, isBroken);
        log.info("Sending {} message using rest client for link {}", isBroken ? "broken link" : "update", id);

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
                log.info("Successfully sent update for link {}", id);
            } catch (Exception e) {
                log.error("Error sending update for link {}", id, e);
            }
        });
    }

    @Override
    public void fallback(Long id, Object data, Boolean isBroken, Throwable throwable) {
        log.warn("HTTP transport failed, falling back to Kafka for link {}", id, throwable);
        kafkaNotifier.notify(id, data, isBroken);
    }

    private LinkUpdate createLinkUpdate(Long id, Object data, Boolean isBroken) {
        String description = isBroken ? "Сломанная ссылка" : getDescription(data, UPDATE_TEMPLATE);
        return new LinkUpdate(
                id,
                linkService.getLink(id).map(Link::getUrl).orElse(""),
                description,
                chatLinkRepository.getChatIdsByLinkId(id));
    }
}
