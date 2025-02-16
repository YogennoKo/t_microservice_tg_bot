package backend.academy.scrapper.clients;

import backend.academy.scrapper.models.GitHubRepoResponse;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class GitHubClient implements IClients {
    private final WebClient webClient = WebClient.create("https://api.github.com");
    private static final Pattern GITHUB_PATTERN = Pattern.compile("https://github.com/([^/]+)/([^/]+)");

    @Override
    public Mono<Instant> getLastUpdated(String url) {
        Matcher matcher = GITHUB_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return Mono.empty();
        }
        String owner = matcher.group(1);
        String repo = matcher.group(2);

        return webClient.get()
            .uri("/repos/{owner}/{repo}", owner, repo)
            .retrieve()
            .bodyToMono(GitHubRepoResponse.class)
            .map(response -> Instant.from(DateTimeFormatter.ISO_INSTANT.parse(response.getPublished_at())));
    }

    @Override
    public boolean supports(String url) {
        return GITHUB_PATTERN.matcher(url).matches();
    }
}
