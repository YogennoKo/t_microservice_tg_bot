package backend.academy.scrapper.controllers;

import backend.academy.models.models.AddLinkRequest;
import backend.academy.models.models.Link;
import backend.academy.models.models.LinkResponse;
import backend.academy.models.models.ListLinksResponse;
import backend.academy.models.models.RemoveLinkRequest;
import backend.academy.scrapper.repositories.IChatLinkRepository;
import backend.academy.scrapper.repositories.IChatRepository;
import backend.academy.scrapper.repositories.ILinkRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@WebMvcTest(LinkControllerTest.class)
class LinkControllerTest {

    @Mock
    private IChatRepository chatRepository;

    @Mock
    private ILinkRepository linkRepository;

    @Mock
    private IChatLinkRepository chatLinkRepository;

    @InjectMocks
    private LinkController linkController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getTrackedLinksReturnsListOfLinks() {
        Long chatId = 1L;
        when(chatRepository.exists(chatId)).thenReturn(true);
        when(chatLinkRepository.getTrackedLinks(chatId)).thenReturn(List.of(1L, 2L));
        when(linkRepository.getLink(1L)).thenReturn(Optional.of(new Link(1L, "http://example.com/1", Instant.now())));
        when(linkRepository.getLink(2L)).thenReturn(Optional.of(new Link(2L, "http://example.com/2", Instant.now())));
        when(chatLinkRepository.getTags(chatId, 1L)).thenReturn(List.of("tag1"));
        when(chatLinkRepository.getTags(chatId, 2L)).thenReturn(List.of("tag2"));
        when(chatLinkRepository.getFilters(chatId, 1L)).thenReturn(List.of("filter1"));
        when(chatLinkRepository.getFilters(chatId, 2L)).thenReturn(List.of("filter2"));

        ResponseEntity<ListLinksResponse> response = linkController.getTrackedLinks(chatId);

        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void getTrackedLinksThrowsExceptionForUnregisteredChat() {
        Long chatId = 1L;
        when(chatRepository.exists(chatId)).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> linkController.getTrackedLinks(chatId));
    }

    @Test
    void addTrackingAddsLinkSuccessfully() {
        Long chatId = 1L;
        AddLinkRequest request = new AddLinkRequest("http://example.com", List.of("tag1"), List.of("filter1"));
        when(chatRepository.exists(chatId)).thenReturn(true);
        when(linkRepository.getLinkIdByUrl(request.getLink())).thenReturn(Optional.empty());
        when(linkRepository.addLink(request.getLink())).thenReturn(new Link(1L, request.getLink(), Instant.now()));

        ResponseEntity<LinkResponse> response = linkController.addTracking(chatId, request);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1L, response.getBody().getId());
        assertEquals("http://example.com", response.getBody().getUrl());
    }

    @Test
    void addTrackingThrowsExceptionForInvalidParameters() {
        Long chatId = 1L;
        AddLinkRequest request = new AddLinkRequest(null, List.of("tag1"), List.of("filter1"));
        when(chatRepository.exists(chatId)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> linkController.addTracking(chatId, request));
    }

    @Test
    void removeTrackingRemovesLinkSuccessfully() {
        Long chatId = 1L;
        RemoveLinkRequest request = new RemoveLinkRequest("http://example.com");
        when(chatRepository.exists(chatId)).thenReturn(true);
        when(linkRepository.getLinkIdByUrl(request.getLink())).thenReturn(Optional.of(1L));
        when(chatLinkRepository.removeTracking(chatId, 1L)).thenReturn(true);

        ResponseEntity<LinkResponse> response = linkController.removeTracking(chatId, request);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1L, response.getBody().getId());
        assertEquals("http://example.com", response.getBody().getUrl());
    }

    @Test
    void removeTrackingThrowsExceptionForInvalidParameters() {
        Long chatId = 1L;
        RemoveLinkRequest request = new RemoveLinkRequest(null);
        when(chatRepository.exists(chatId)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> linkController.removeTracking(chatId, request));
    }

    @Test
    void addTrackingThrowsExceptionForDuplicateLink() {
        Long chatId = 1L;
        AddLinkRequest request = new AddLinkRequest("http://example.com", List.of("tag1"), List.of("filter1"));
        when(chatRepository.exists(chatId)).thenReturn(true);
        when(linkRepository.getLinkIdByUrl(request.getLink())).thenReturn(Optional.of(1L));
        when(chatLinkRepository.getTrackedLinks(chatId)).thenReturn(List.of(1L));

        assertThrows(IllegalStateException.class, () -> linkController.addTracking(chatId, request));
    }
}
