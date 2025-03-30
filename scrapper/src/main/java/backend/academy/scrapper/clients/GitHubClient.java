package backend.academy.scrapper.clients;

import backend.academy.scrapper.models.GitHubRepoResponse;
import backend.academy.scrapper.models.GitHubUpdateInfo;
import io.netty.resolver.DefaultAddressResolverGroup;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

@Service
public class GitHubClient implements IClients<GitHubUpdateInfo> {

    private final WebClient webClient;
    private static final Pattern GITHUB_PATTERN = Pattern.compile("https://github.com/([^/]+)/([^/]+)");
    private static final Logger LOGGER = LoggerFactory.getLogger(GitHubClient.class);

    public GitHubClient(WebClient.Builder webClientBuilder) {
        HttpClient httpClient = HttpClient.create()
            .resolver(DefaultAddressResolverGroup.INSTANCE);
        this.webClient = webClientBuilder.clientConnector(new ReactorClientHttpConnector(httpClient)).baseUrl("https://api.github.com").build();
    }

    @Override
    public Mono<GitHubUpdateInfo> getLastUpdate(String url) {
        Matcher matcher = GITHUB_PATTERN.matcher(url);
        if (!matcher.matches()) {
            LOGGER.error("Invalid GitHub URL: {}", url);
            return Mono.empty();
        }
        String owner = matcher.group(1);
        String repo = matcher.group(2);

        LOGGER.info("Fetching latest issue/PR from GitHub API for {}/{}", owner, repo);

        return webClient
            .get()
            .uri("/repos/{owner}/{repo}/issues?state=open&sort=created&direction=desc&per_page=1", owner, repo)
            .retrieve()
            .onStatus(HttpStatusCode::isError, response -> {
                LOGGER.error("GitHub repository not found: {}/{}", owner, repo);
                return Mono.error(new RuntimeException("Repository not found"));
            })
            .bodyToFlux(GitHubRepoResponse.class)
            .next()
            .doOnNext(response -> LOGGER.info("GitHub API response: {}", response))
            .map(response -> new GitHubUpdateInfo(
                Instant.from(DateTimeFormatter.ISO_INSTANT.parse(response.getUpdated_at())),
                response.getTitle(),
                response.getUser().getLogin(),
                Instant.from(DateTimeFormatter.ISO_INSTANT.parse(response.getCreatedAt())),
                response.getPreview()
            ));
    }

    @Override
    public boolean supports(String url) {
        LOGGER.info("Checking if GitHub client supports URL: {}", url);
        return GITHUB_PATTERN.matcher(url).matches();
    }
}
