package backend.academy.scrapper.clients;

import backend.academy.scrapper.models.StackOverflowResponse;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class StackOverflowClient implements IClients {
    private final WebClient webClient = WebClient.create("https://api.stackexchange.com/2.3");
    private static final Pattern STACK_OVERFLOW_PATTERN = Pattern.compile(
        "https://stackoverflow.com/questions/(\\d+)");

    @Override
    public Mono<Instant> getLastUpdated(String url) {
        Matcher matcher = STACK_OVERFLOW_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return Mono.empty();
        }
        long questionId = Long.parseLong(matcher.group(1));

        return webClient.get()
            .uri(uriBuilder -> uriBuilder.path("/questions/{id}")
                .queryParam("site", "stackoverflow")
                .build(questionId))
            .retrieve()
            .bodyToMono(StackOverflowResponse.class)
            .map(response -> response.getQuestions().isEmpty() ? Instant.EPOCH : Instant.ofEpochSecond(
                response.getQuestions().getFirst().getLast_activity_date()));
    }

    @Override
    public boolean supports(String url) {
        return STACK_OVERFLOW_PATTERN.matcher(url).matches();
    }
}
