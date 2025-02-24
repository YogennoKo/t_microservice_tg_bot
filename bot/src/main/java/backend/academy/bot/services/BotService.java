package backend.academy.bot.services;

    import backend.academy.bot.models.AddLinkRequest;
    import backend.academy.bot.models.LinkResponse;
    import backend.academy.bot.models.RemoveLinkRequest;
    import java.util.List;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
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
        private static final Logger LOGGER = LoggerFactory.getLogger(BotService.class);

        @Autowired
        public BotService(WebClient.Builder webClientBuilder) {
            this.webClient = webClientBuilder.baseUrl("http://localhost:8081").build();
        }

        @Override
        public void trackLink(Long chatId, AddLinkRequest request) {
            LOGGER.info("Tracking link {} for chat {}", request.getLink(), chatId);
            webClient.post()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .subscribe();
        }


        @Override
        public void untrackLink(Long chatId, RemoveLinkRequest request) {
            LOGGER.info("Untracking link {} for chat {}", request.getLink(), chatId);
            webClient.method(HttpMethod.DELETE)
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(request))
                .retrieve()
                .toBodilessEntity()
                .subscribe();
        }

        @Override
        public Mono<List<LinkResponse>> getTrackedLinks(Long chatId) {
            LOGGER.info("Getting tracked links for chat {}", chatId);
            return webClient.get()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToFlux(LinkResponse.class)
                .collectList();
        }

        @Override
        public void addChat(Long chatId) {
            LOGGER.info("Adding chat {}", chatId);
            webClient.post()
                .uri("/tg-chat/{id}", chatId)
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity()
                .subscribe();
        }

        @Override
        public void removeChat(Long chatId) {
            LOGGER.info("Removing chat {}", chatId);
            webClient.delete()
                .uri("/tg-chat/{id}", chatId)
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity()
                .subscribe();
        }
    }
