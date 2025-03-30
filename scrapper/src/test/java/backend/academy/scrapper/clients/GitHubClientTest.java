package backend.academy.scrapper.clients;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class GitHubClientTest {
    private GitHubClient gitHubClient;
    private WebClient webClientMock;
    private WebClient.RequestHeadersUriSpec requestMock;
    private WebClient.RequestHeadersSpec headersMock;
    private WebClient.ResponseSpec responseMock;

    @BeforeEach
    void setUp() {
        webClientMock = Mockito.mock(WebClient.class);
        WebClient.Builder webClientBuilderMock = Mockito.mock(WebClient.Builder.class);
        requestMock = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        headersMock = Mockito.mock(WebClient.RequestHeadersSpec.class);
        responseMock = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilderMock.baseUrl(anyString())).thenReturn(webClientBuilderMock);
        when(webClientBuilderMock.build()).thenReturn(webClientMock);
        when(webClientMock.get()).thenReturn(requestMock);
        when(requestMock.uri(any(), any(), any())).thenReturn(headersMock);
        when(headersMock.retrieve()).thenReturn(responseMock);
        when(responseMock.onStatus(any(), any())).thenReturn(responseMock);

        //        gitHubClient = new GitHubClient(webClientBuilderMock, new ScrapperConfig());
    }

    //    @Test
    //    void shouldReturnLastUpdateWhenRepoExists() {
    //        String jsonResponse = "{\"updated_at\": \"2024-02-22T15:30:00Z\"}";
    //        when(responseMock.bodyToMono(String.class)).thenReturn(Mono.just(jsonResponse));
    //
    //        StepVerifier.create(gitHubClient.getLastUpdate("https://github.com/user/repo"))
    //                .expectNext(Instant.parse("2024-02-22T15:30:00Z"))
    //                .verifyComplete();
    //    }

    @Test
    void shouldReturnEmptyWhenRepoNotFound() {
        when(responseMock.bodyToMono(String.class)).thenReturn(Mono.just("{}"));

        StepVerifier.create(gitHubClient.getLastUpdate("https://github.com/user/repo"))
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyOnInvalidUrl() {
        StepVerifier.create(gitHubClient.getLastUpdate("invalid-url")).verifyComplete();
    }

    @Test
    void shouldReturnEmptyOnApiError() {
        when(responseMock.bodyToMono(String.class))
                .thenReturn(Mono.error(
                        new WebClientResponseException(HttpStatus.NOT_FOUND.value(), "Not Found", null, null, null)));

        StepVerifier.create(gitHubClient.getLastUpdate("https://github.com/user/repo"))
                .expectError(WebClientResponseException.class)
                .verify();
    }
}
