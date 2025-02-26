package backend.academy.bot.services;

import backend.academy.bot.BotConfig;
import backend.academy.models.models.AddLinkRequest;
import backend.academy.models.models.ListLinksResponse;
import backend.academy.models.models.RemoveLinkRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import reactor.core.publisher.Mono;

@Service
public class BotService implements IService {

    private final RestClient restClient;
    private static final Logger LOGGER = LoggerFactory.getLogger(BotService.class);

    @Autowired
    public BotService(RestClient.Builder restClientBuilder, BotConfig botConfig) {
        this.restClient = restClientBuilder.baseUrl(botConfig.scrapperUrl()).build();
    }

    @Override
    public void trackLink(Long chatId, AddLinkRequest request) {
        LOGGER.info("Tracking link {} for chat {}", request.getLink(), chatId);
        restClient.post()
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .toBodilessEntity();
    }

    @Override
    public void untrackLink(Long chatId, RemoveLinkRequest request) {
        LOGGER.info("Untracking link {} for chat {}", request.getLink(), chatId);
        restClient.method(HttpMethod.DELETE)
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .toBodilessEntity();
    }

    @Override
    public Mono<ListLinksResponse> getTrackedLinks(Long chatId) {
        LOGGER.info("Getting tracked links for chat {}", chatId);
        return Mono.fromCallable(() ->
            restClient.get()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(ListLinksResponse.class)
        );
    }

    @Override
    public void addChat(Long chatId) {
        LOGGER.info("Adding chat {}", chatId);
        restClient.post()
            .uri("/tg-chat/{id}", chatId)
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .toBodilessEntity();
    }

    @Override
    public void removeChat(Long chatId) {
        LOGGER.info("Removing chat {}", chatId);
        restClient.delete()
            .uri("/tg-chat/{id}", chatId)
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .toBodilessEntity();
    }
}
