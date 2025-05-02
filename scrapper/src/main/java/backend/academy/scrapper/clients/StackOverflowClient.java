package backend.academy.scrapper.clients;

import backend.academy.scrapper.models.StackOverflowQuestion;
import backend.academy.scrapper.models.StackOverflowResponse;
import backend.academy.scrapper.models.StackOverflowUpdateInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.netty.resolver.DefaultAddressResolverGroup;
import java.time.Duration;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

@Slf4j
@Service
public class StackOverflowClient implements IClients<StackOverflowUpdateInfo> {

    private final WebClient webClient;
    private static final Pattern STACK_OVERFLOW_PATTERN =
            Pattern.compile("https://stackoverflow.com/questions/(\\d+)(/.*)?");
    private final ObjectMapper objectMapper = new ObjectMapper();

    public StackOverflowClient(WebClient.Builder webClientBuilder) {
        HttpClient httpClient = HttpClient.create()
                .resolver(DefaultAddressResolverGroup.INSTANCE)
                .responseTimeout(Duration.ofSeconds(5));
        this.webClient = webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .baseUrl("https://api.stackexchange.com/2.3")
                .build();
    }

    @Override
    @Retry(name = "defaultRetry")
    @CircuitBreaker(name = "defaultCircuitBreaker")
    public Mono<StackOverflowUpdateInfo> getLastUpdate(String url) {
        Matcher matcher = STACK_OVERFLOW_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return Mono.empty();
        }
        long questionId = Long.parseLong(matcher.group(1));

        log.info("Fetching data from StackOverflow API for question {}", questionId);

        return webClient
                .get()
                .uri("/questions/{id}?site=stackoverflow&filter=withbody", questionId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    log.error("StackOverflow question not found: {}", questionId);
                    return Mono.error(new RuntimeException("Question not found"));
                })
                .bodyToMono(String.class)
                .doOnNext(json -> log.info("StackOverflow API response: {}", json))
                .flatMap(json -> {
                    try {
                        StackOverflowResponse response = objectMapper.readValue(json, StackOverflowResponse.class);
                        if (response.getQuestions().isEmpty()) {
                            log.error("StackOverflow API response has no items for question ID {}", questionId);
                            return Mono.error(new RuntimeException("Question does not exist"));
                        }
                        StackOverflowUpdateInfo updateInfo = getStackOverflowUpdateInfo(response);
                        return Mono.just(updateInfo);
                    } catch (Exception e) {
                        log.error("Error parsing StackOverflow API response: {}", json, e);
                        return Mono.empty();
                    }
                });
    }

    private static @NotNull StackOverflowUpdateInfo getStackOverflowUpdateInfo(StackOverflowResponse response) {
        StackOverflowQuestion question = response.getQuestions().getFirst();
        return new StackOverflowUpdateInfo(
                Instant.ofEpochSecond(question.getLastActivityDate()),
                question.getTitle(),
                question.getOwner().getDisplayName(),
                Instant.ofEpochSecond(question.getCreationDate()),
                question.getPreview());
    }

    @Override
    public boolean supports(String url) {
        log.info("Checking if StackOverflow client supports URL: {}", url);
        return STACK_OVERFLOW_PATTERN.matcher(url).matches();
    }
}
