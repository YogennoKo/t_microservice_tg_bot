package backend.academy.bot.services;

import backend.academy.bot.models.AddLinkRequest;
import backend.academy.bot.models.LinkResponse;
import backend.academy.bot.models.RemoveLinkRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class BotService implements IService {

    private final WebClient webClient;

    @Autowired
    public BotService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8081").build();
    }

    @Override
    public void trackLink(Long chatId, AddLinkRequest request) {
        webClient.post()
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .retrieve()
            .toBodilessEntity()
            .subscribe();
    }

    @Override
    public void untrackLink(Long chatId, RemoveLinkRequest request) {
        webClient.method(HttpMethod.DELETE)
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .contentType(MediaType.APPLICATION_JSON)
            .body(BodyInserters.fromValue(request))
            .retrieve()
            .toBodilessEntity()
            .subscribe();
    }

    @Override
    public Mono<List<LinkResponse>> getTrackedLinks(Long chatId) {
        return webClient.get()
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .retrieve()
            .bodyToFlux(LinkResponse.class)
            .collectList();
    }

    @Override
    public void addChat(Long chatId) {
        webClient.post()
            .uri("/tg-chat/{id}", chatId)
            .retrieve()
            .toBodilessEntity()
            .subscribe();
    }

    @Override
    public void removeChat(Long chatId) {
        webClient.delete()
            .uri("/tg-chat/{id}", chatId)
            .retrieve()
            .toBodilessEntity()
            .subscribe();
    }
}
