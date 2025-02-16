package backend.academy.scrapper.services;

import backend.academy.scrapper.models.LinkUpdate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class LinkUpdateNotifier implements INotifier {

    private final WebClient webClient;

    public LinkUpdateNotifier(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8080").build();
    }

    @Override
    public void notify(String url) {
        LinkUpdate linkUpdate = new LinkUpdate(null, url, "Обновление ссылки", null);

        webClient.post()
            .uri("/updates")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(linkUpdate)
            .retrieve()
            .toBodilessEntity()
            .subscribe();
    }
}
