package backend.academy.bot.services;

import backend.academy.bot.config.BotConfig;
import backend.academy.models.models.AddLinkRequest;
import backend.academy.models.models.ApiErrorResponse;
import backend.academy.models.models.ListLinksResponse;
import backend.academy.models.models.RemoveLinkRequest;
import backend.academy.models.models.TagsDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class BotService implements IService {

    private final RestClient restClient;
    private static final Logger LOGGER = LoggerFactory.getLogger(BotService.class);

    @Autowired
    public BotService(RestClient.Builder restClientBuilder, BotConfig botConfig) {
        this.restClient = restClientBuilder.baseUrl(botConfig.scrapperUrl()).build();
    }

    @Override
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
                LOGGER.error(
                        "Ошибка при добавлении ссылки: {}",
                        errorResponse != null ? errorResponse.getDescription() : "Неизвестная ошибка");
                return errorResponse != null ? errorResponse.getDescription() : "Ошибка при добавлении ссылки";
            }
            throw e;
        } catch (Exception e) {
            LOGGER.error("Не удалось отследить ссылку: {}", e.getMessage());
            return e.getMessage();
        }
    }

    @Override
    public String untrackLink(Long chatId, RemoveLinkRequest request) {
        try {
            LOGGER.info("Untracking link {} for chat {}", request.getLink(), chatId);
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
                LOGGER.error(
                        "Ошибка при удалении ссылки: {}",
                        errorResponse != null ? errorResponse.getDescription() : "Неизвестная ошибка");
                return errorResponse != null ? errorResponse.getDescription() : "Ошибка при удалении ссылки";
            }
            throw e;
        } catch (Exception e) {
            LOGGER.error("Не удалось удалить ссылку: {}", e.getMessage());
            return e.getMessage();
        }
    }

    @Override
    public ListLinksResponse getTrackedLinks(Long chatId) {
        LOGGER.info("Getting tracked links for chat {}", chatId);
        return restClient
                .get()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(ListLinksResponse.class);
    }

    @Override
    public TagsDTO getAllTags(Long chatId) {
        LOGGER.info("Getting all tags for chat {}", chatId);
        TagsDTO tags = restClient
                .get()
                .uri("/links/tags")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(TagsDTO.class);
        if (tags == null || tags.getTags() == null) {
            LOGGER.error("Failed to retrieve tags for chat {}", chatId);
            return new TagsDTO(List.of());
        }
        return tags;
    }

    @Override
    public ListLinksResponse getLinksByTags(Long chatId, List<String> tags) {
        LOGGER.info("Getting links by tags for chat {}", chatId);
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
    public void addChat(Long chatId) {
        LOGGER.info("Adding chat {}", chatId);
        restClient
                .post()
                .uri("/tg-chat/{id}", chatId)
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void removeChat(Long chatId) {
        LOGGER.info("Removing chat {}", chatId);
        restClient
                .delete()
                .uri("/tg-chat/{id}", chatId)
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity();
    }
}
