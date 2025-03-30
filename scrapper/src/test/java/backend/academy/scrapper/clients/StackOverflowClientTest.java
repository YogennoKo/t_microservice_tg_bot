package backend.academy.scrapper.clients;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import backend.academy.scrapper.models.StackOverflowQuestion;
import backend.academy.scrapper.models.StackOverflowResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class StackOverflowClientTest {
    private StackOverflowClient stackOverflowClient;
    private WebClient webClientMock;
    private WebClient.RequestHeadersUriSpec requestMock;
    private WebClient.RequestHeadersSpec headersMock;
    private WebClient.ResponseSpec responseMock;
    private ObjectMapper objectMapper = new ObjectMapper();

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
        when(requestMock.uri(anyString(), any(Object[].class))).thenReturn(headersMock);
        when(headersMock.retrieve()).thenReturn(responseMock);
        when(responseMock.onStatus(any(), any())).thenReturn(responseMock);

        stackOverflowClient = new StackOverflowClient(webClientBuilderMock);
    }

//    @Test
//    void shouldReturnLastUpdateWhenQuestionExists() throws Exception {
//        StackOverflowResponse response = new StackOverflowResponse(List.of(new StackOverflowQuestion(1700000000L)));
//        String jsonResponse = objectMapper.writeValueAsString(response);
//        when(responseMock.bodyToMono(String.class)).thenReturn(Mono.just(jsonResponse));
//
//        StepVerifier.create(stackOverflowClient.getLastUpdate("https://stackoverflow.com/questions/123456/title"))
//                .expectNext(Instant.ofEpochSecond(1700000000L))
//                .verifyComplete();
//    }

    @Test
    void shouldReturnErrorWhenQuestionNotFound() {
        when(responseMock.bodyToMono(String.class)).thenReturn(Mono.just("{\"items\":[]}"));

        StepVerifier.create(stackOverflowClient.getLastUpdate("https://stackoverflow.com/questions/123456/title"))
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void shouldReturnEmptyOnInvalidUrl() {
        StepVerifier.create(stackOverflowClient.getLastUpdate("invalid-url")).verifyComplete();
    }
}
