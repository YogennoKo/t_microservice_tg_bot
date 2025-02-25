package backend.academy.scrapper.clients;

import backend.academy.scrapper.models.StackOverflowResponse;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class StackOverflowClient implements IClients {

    private final WebClient webClient;
    private static final Pattern STACK_OVERFLOW_PATTERN = Pattern.compile("https://stackoverflow.com/questions/(\\d+)");
    private static final Logger LOGGER = LoggerFactory.getLogger(StackOverflowClient.class);

    public StackOverflowClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://api.stackexchange.com/2.3").build();
    }

    @Override
    public Mono<Instant> getLastUpdated(String url) {
        Matcher matcher = STACK_OVERFLOW_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return Mono.empty();
        }
        long questionId = Long.parseLong(matcher.group(1));

        LOGGER.info("Fetching data from StackOverflow API for question {}", questionId);

        return webClient.get()
            .uri(uriBuilder -> uriBuilder.path("/questions/{id}")
                .queryParam("site", "stackoverflow")
                .build(questionId))
            .retrieve()
            .bodyToMono(StackOverflowResponse.class)
            .filter(response -> !response.getQuestions().isEmpty())
            .map(response -> Instant.ofEpochSecond(response.getQuestions().getFirst().getLast_activity_date()));
    }

    @Override
    public boolean supports(String url) {
        return STACK_OVERFLOW_PATTERN.matcher(url).matches();
    }
}
