package backend.academy.scrapper.clients;

import backend.academy.scrapper.models.GitHubRepoResponse;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import reactor.core.publisher.Mono;

@Service
public class GitHubClient implements IClients {

    private final RestClient restClient;
    private static final Pattern GITHUB_PATTERN = Pattern.compile("https://github.com/([^/]+)/([^/]+)");
    private static final Logger LOGGER = LoggerFactory.getLogger(GitHubClient.class);

    public GitHubClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("https://api.github.com").build();
    }

    @Override
    public Mono<Instant> getLastUpdated(String url) {
        Matcher matcher = GITHUB_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return Mono.empty();
        }
        String owner = matcher.group(1);
        String repo = matcher.group(2);

        LOGGER.info("Fetching data from GitHub API for {}/{}", owner, repo);

        return Mono.fromCallable(() ->
                restClient.get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .body(GitHubRepoResponse.class)
            )
            .doOnNext(response -> LOGGER.info("GitHub API response received for {}/{}", owner, repo))
            .filter(response -> response.getUpdated_at() != null)
            .map(response -> Instant.from(DateTimeFormatter.ISO_INSTANT.parse(response.getUpdated_at())))
            .onErrorResume(e -> {
                LOGGER.error("Error fetching GitHub data for {}/{}", owner, repo, e);
                return Mono.empty();
            });
    }

    @Override
    public boolean supports(String url) {
        return GITHUB_PATTERN.matcher(url).matches();
    }
}
