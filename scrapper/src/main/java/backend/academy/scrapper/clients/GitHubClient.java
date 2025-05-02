package backend.academy.scrapper.clients;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.models.GitHubRepoResponse;
import backend.academy.scrapper.models.GitHubUpdateInfo;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.netty.resolver.DefaultAddressResolverGroup;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

@Service
@Slf4j
public class GitHubClient implements IClients<GitHubUpdateInfo> {

    private static final Pattern GITHUB_PATTERN =
            Pattern.compile("https://github.com/([^/]+)/([^/]+)/(pull|issues)/(\\d+)");
    private final WebClient webClient;

    public GitHubClient(WebClient.Builder webClientBuilder, ScrapperConfig scrapperConfig) {
        String GITHUB_TOKEN = scrapperConfig.githubToken();
        HttpClient httpClient = HttpClient.create()
                .resolver(DefaultAddressResolverGroup.INSTANCE)
                .responseTimeout(Duration.ofSeconds(5));
        this.webClient = webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + GITHUB_TOKEN)
                .build();
    }

    @Override
    @Retry(name = "defaultRetry")
    @CircuitBreaker(name = "defaultCircuitBreaker")
    public Mono<GitHubUpdateInfo> getLastUpdate(String url) {
        Matcher matcher = GITHUB_PATTERN.matcher(url);
        if (!matcher.matches()) {
            log.error("Invalid GitHub URL: {}", url);
            return Mono.empty();
        }
        String owner = matcher.group(1);
        String repo = matcher.group(2);
        String type = matcher.group(3);
        String id = matcher.group(4);

        log.info("Fetching latest update from GitHub API for {}/{}/{}/{}", owner, repo, type, id);

        String endpoint = String.format("/repos/%s/%s/%s/%s", owner, repo, type, id);
        return webClient
                .get()
                .uri(endpoint)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    log.error("GitHub repository not found: {}/{}/{}/{}", owner, repo, type, id);
                    return Mono.error(new RuntimeException("Repository not found"));
                })
                .bodyToMono(GitHubRepoResponse.class)
                .doOnNext(response -> log.info(
                        "GitHub API response: \n Link: {}\n Body: {}, \n Updated at: {}",
                        url,
                        response.getBody(),
                        response.getUpdated_at()))
                .map(response -> new GitHubUpdateInfo(
                        Instant.from(DateTimeFormatter.ISO_INSTANT.parse(response.getUpdated_at())),
                        response.getTitle(),
                        response.getUser().getLogin(),
                        Instant.from(DateTimeFormatter.ISO_INSTANT.parse(response.getCreatedAt())),
                        response.getPreview()));
    }

    @Override
    public boolean supports(String url) {
        log.info("Checking if GitHub client supports URL: {}", url);
        return GITHUB_PATTERN.matcher(url).matches();
    }
}
