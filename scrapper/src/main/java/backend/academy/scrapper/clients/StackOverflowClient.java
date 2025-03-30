package backend.academy.scrapper.clients;

import backend.academy.scrapper.models.StackOverflowQuestion;
import backend.academy.scrapper.models.StackOverflowResponse;
import backend.academy.scrapper.models.StackOverflowUpdateInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class StackOverflowClient implements IClients<StackOverflowUpdateInfo> {

    private final WebClient webClient;
    private static final Pattern STACK_OVERFLOW_PATTERN =
            Pattern.compile("https://stackoverflow.com/questions/(\\d+)(/.*)?");
    private static final Logger LOGGER = LoggerFactory.getLogger(StackOverflowClient.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public StackOverflowClient(WebClient.Builder webClientBuilder) {
        this.webClient =
                webClientBuilder.baseUrl("https://api.stackexchange.com/2.3").build();
    }

    @Override
    public Mono<StackOverflowUpdateInfo> getLastUpdate(String url) {
        Matcher matcher = STACK_OVERFLOW_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return Mono.empty();
        }
        long questionId = Long.parseLong(matcher.group(1));

        LOGGER.info("Fetching data from StackOverflow API for question {}", questionId);

        return webClient
                .get()
                .uri("/questions/{id}?site=stackoverflow&filter=withbody", questionId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    LOGGER.error("StackOverflow question not found: {}", questionId);
                    return Mono.error(new RuntimeException("Question not found"));
                })
                .bodyToMono(String.class)
                .doOnNext(json -> LOGGER.info("StackOverflow API response: {}", json))
                .flatMap(json -> {
                    try {
                        StackOverflowResponse response = objectMapper.readValue(json, StackOverflowResponse.class);
                        if (response.getQuestions().isEmpty()) {
                            LOGGER.error("StackOverflow API response has no items for question ID {}", questionId);
                            return Mono.error(new RuntimeException("Question does not exist"));
                        }
                        StackOverflowQuestion question = response.getQuestions().getFirst();
                        StackOverflowUpdateInfo updateInfo = new StackOverflowUpdateInfo(
                                Instant.ofEpochSecond(question.getLastActivityDate()),
                                question.getTitle(),
                                question.getOwner().getDisplayName(),
                                Instant.ofEpochSecond(question.getCreationDate()),
                                question.getPreview());
                        return Mono.just(updateInfo);
                    } catch (Exception e) {
                        LOGGER.error("Error parsing StackOverflow API response: {}", json, e);
                        return Mono.empty();
                    }
                });
    }

    @Override
    public boolean supports(String url) {
        LOGGER.info("Checking if StackOverflow client supports URL: {}", url);
        return STACK_OVERFLOW_PATTERN.matcher(url).matches();
    }
}
