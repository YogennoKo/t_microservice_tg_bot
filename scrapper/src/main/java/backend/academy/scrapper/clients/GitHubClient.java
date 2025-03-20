package backend.academy.scrapper.clients;

import backend.academy.scrapper.models.GitHubRepoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class GitHubClient implements IClients {

    private final WebClient webClient;
    private static final Pattern GITHUB_PATTERN = Pattern.compile("https://github.com/([^/]+)/([^/]+)");
    private static final Logger LOGGER = LoggerFactory.getLogger(GitHubClient.class);

    public GitHubClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://api.github.com").build();
    }

    @Override
    public Mono<Instant> getLastUpdate(String url) {
        Matcher matcher = GITHUB_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return Mono.empty();
        }
        String owner = matcher.group(1);
        String repo = matcher.group(2);

        LOGGER.info("Fetching data from GitHub API for {}/{}", owner, repo);

        return webClient
                .get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    LOGGER.error("GitHub repository not found: {}/{}", owner, repo);
                    return Mono.error(new RuntimeException("Repository not found"));
                })
                .bodyToMono(String.class)
                .doOnNext(json -> LOGGER.info("GitHub API response: {}", json))
                .flatMap(json -> {
                    try {
                        GitHubRepoResponse response = new ObjectMapper().readValue(json, GitHubRepoResponse.class);
                        if (response.getUpdated_at() == null) {
                            LOGGER.error("GitHub API response has null updated_at for {}/{}", owner, repo);
                            return Mono.empty();
                        }
                        return Mono.just(Instant.from(DateTimeFormatter.ISO_INSTANT.parse(response.getUpdated_at())));
                    } catch (Exception e) {
                        LOGGER.error("Error parsing GitHub API response: {}", json, e);
                        return Mono.empty();
                    }
                });
    }

    @Override
    public boolean supports(String url) {
        return GITHUB_PATTERN.matcher(url).matches();
    }
}
