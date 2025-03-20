package backend.academy.scrapper.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.models.models.Link;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

@ExtendWith(MockitoExtension.class)
@WebMvcTest(InMemoryLinkRepositoryTest.class)
class InMemoryLinkRepositoryTest {

    @Mock
    private IChatLinkRepository chatLinkRepository;

    private InMemoryLinkRepository linkRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        linkRepository = new InMemoryLinkRepository(chatLinkRepository);
    }

    @Test
    void addLink_ShouldAddNewLink() {
        String url = "https://example.com";
        Link link = linkRepository.addLink(url);

        assertNotNull(link);
        assertEquals(url, link.getUrl());
        assertTrue(linkRepository.getLink(link.getId()).isPresent());
    }

    @Test
    void addLink_ShouldReturnExistingLink_WhenUrlAlreadyExists() {
        String url = "https://example.com";
        Link firstLink = linkRepository.addLink(url);
        Link secondLink = linkRepository.addLink(url);

        assertEquals(firstLink.getId(), secondLink.getId());
    }

    @Test
    void getAllLinks_ShouldReturnAllLinks() {
        linkRepository.addLink("https://example1.com");
        linkRepository.addLink("https://example2.com");

        List<Link> links = linkRepository.getAllLinks();

        assertEquals(2, links.size());
    }

    @Test
    void getLink_ShouldReturnLink_WhenIdExists() {
        Link link = linkRepository.addLink("https://example.com");

        Optional<Link> retrievedLink = linkRepository.getLink(link.getId());

        assertTrue(retrievedLink.isPresent());
        assertEquals(link.getId(), retrievedLink.get().getId());
    }

    @Test
    void getLink_ShouldReturnEmpty_WhenIdDoesNotExist() {
        Optional<Link> retrievedLink = linkRepository.getLink(999L);

        assertFalse(retrievedLink.isPresent());
    }

    @Test
    void getLinkIdByUrl_ShouldReturnId_WhenUrlExists() {
        String url = "https://example.com";
        Link link = linkRepository.addLink(url);

        Optional<Long> linkId = linkRepository.getLinkIdByUrl(url);

        assertTrue(linkId.isPresent());
        assertEquals(link.getId(), linkId.get());
    }

    @Test
    void getLinkIdByUrl_ShouldReturnEmpty_WhenUrlDoesNotExist() {
        Optional<Long> linkId = linkRepository.getLinkIdByUrl("https://nonexistent.com");

        assertFalse(linkId.isPresent());
    }

    @Test
    void updateLastChecked_ShouldUpdateTimestamp() {
        Link link = linkRepository.addLink("https://example.com");
        Instant now = Instant.now();

        linkRepository.updateLastChecked(link.getId(), now);

        assertEquals(now, linkRepository.getLink(link.getId()).get().getLastChecked());
    }

    @Test
    void removeLink_ShouldRemoveLink() {
        Link link = linkRepository.addLink("https://example.com");

        linkRepository.removeLink(link.getId());

        assertFalse(linkRepository.getLink(link.getId()).isPresent());
    }

    @Test
    void cascadeRemoveLink_ShouldRemoveLinkAndTracking() {
        Link link = linkRepository.addLink("https://example.com");
        Long chatId = 123L;
        when(chatLinkRepository.getChatIdsByLinkId(link.getId())).thenReturn(List.of(chatId));

        linkRepository.cascadeRemoveLink(link.getId());

        assertFalse(linkRepository.getLink(link.getId()).isPresent());
        verify(chatLinkRepository).removeTracking(chatId, link.getId());
    }
}
