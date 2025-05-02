package backend.academy.bot.services;

import backend.academy.bot.config.BotConfig;
import backend.academy.models.models.AddLinkRequest;
import backend.academy.models.models.ApiErrorResponse;
import backend.academy.models.models.ListLinksResponse;
import backend.academy.models.models.RemoveLinkRequest;
import backend.academy.models.models.TagsDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
@Retry(name = "defaultRetry")
@CircuitBreaker(name = "defaultCircuitBreaker")
public class BotService implements IService {

    private final RestClient restClient;

    @Autowired
    public BotService(RestClient.Builder restClientBuilder, BotConfig botConfig) {
        this.restClient = restClientBuilder.baseUrl(botConfig.scrapperUrl()).build();
    }

    @Override
    @CacheEvict(value = "trackedLinks", key = "#chatId")
    public String trackLink(Long chatId, AddLinkRequest request) {
        try {
            restClient
                    .post()
                    .uri("/links")
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            return "";
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().is4xxClientError()) {
                ApiErrorResponse errorResponse = e.getResponseBodyAs(ApiErrorResponse.class);
                log.error(
                        "Ошибка при добавлении ссылки: {}",
                        errorResponse != null ? errorResponse.getDescription() : "Неизвестная ошибка");
                return errorResponse != null ? errorResponse.getDescription() : "Ошибка при добавлении ссылки";
            }
            throw e;
        } catch (Exception e) {
            log.error("Не удалось отследить ссылку: {}", e.getMessage());
            return e.getMessage();
        }
    }

    @Override
    @CacheEvict(value = "trackedLinks", key = "#chatId")
    public String untrackLink(Long chatId, RemoveLinkRequest request) {
        try {
            log.info("Untracking link {} for chat {}", request.getLink(), chatId);
            restClient
                    .method(HttpMethod.DELETE)
                    .uri("/links")
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            return "";
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().is4xxClientError()) {
                ApiErrorResponse errorResponse = e.getResponseBodyAs(ApiErrorResponse.class);
                log.error(
                        "Ошибка при удалении ссылки: {}",
                        errorResponse != null ? errorResponse.getDescription() : "Неизвестная ошибка");
                return errorResponse != null ? errorResponse.getDescription() : "Ошибка при удалении ссылки";
            }
            throw e;
        } catch (Exception e) {
            log.error("Не удалось удалить ссылку: {}", e.getMessage());
            return e.getMessage();
        }
    }

    @Override
    @Cacheable(value = "trackedLinks", key = "#chatId")
    public ListLinksResponse getTrackedLinks(Long chatId) {
        log.info("Cache miss: Getting tracked links for chat {}", chatId);
        return restClient
                .get()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(ListLinksResponse.class);
    }

    @Override
    @Cacheable(value = "allTags", key = "#chatId")
    public TagsDTO getAllTags(Long chatId) {
        log.info("Cache miss: Getting all tags for chat {}", chatId);
        TagsDTO tags = restClient
                .get()
                .uri("/links/tags")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(TagsDTO.class);
        if (tags == null || tags.getTags() == null) {
            log.error("Failed to retrieve tags for chat {}", chatId);
            return new TagsDTO(List.of());
        }
        return tags;
    }

    @Override
    @Cacheable(value = "linksByTags", key = "#chatId + '-' + #tags.toString()")
    public ListLinksResponse getLinksByTags(Long chatId, List<String> tags) {
        log.info("Cache miss: Getting links by tags for chat {}", chatId);
        return restClient
                .put()
                .uri("/links/tags/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(tags)
                .retrieve()
                .body(ListLinksResponse.class);
    }

    @Override
    @CacheEvict(
            value = {"trackedLinks", "allTags", "linksByTags"},
            key = "#chatId")
    public void addChat(Long chatId) {
        log.info("Adding chat {}", chatId);
        restClient
                .post()
                .uri("/tg-chat/{id}", chatId)
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    @CacheEvict(
            value = {"trackedLinks", "allTags", "linksByTags"},
            key = "#chatId",
            allEntries = true)
    public void removeChat(Long chatId) {
        log.info("Removing chat {}", chatId);
        restClient
                .delete()
                .uri("/tg-chat/{id}", chatId)
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity();
    }
}
