package backend.academy.scrapper.services;

import backend.academy.models.models.Link;
import backend.academy.scrapper.clients.IClients;
import backend.academy.scrapper.repositories.ILinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkMonitoringServiceTest {

    @Mock private ILinkRepository linkRepository;
    @Mock private LinkUpdateNotifier linkUpdateNotifier;
    @Mock private IClients client;
    @Mock private List<IClients> updateCheckers;

    @InjectMocks
    private LinkMonitoringService linkMonitoringService;

    private final Instant lastChecked = Instant.parse("2024-01-01T10:00:00Z");
    private final Instant lastUpdated = Instant.parse("2024-01-01T11:00:00Z");

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Убедимся, что updateCheckers не пуст
        when(updateCheckers.stream()).thenAnswer(invocation -> List.of(client).stream());

        // Гибкие моки, чтобы избежать UnnecessaryStubbingException
        lenient().when(client.supports(anyString())).thenReturn(true);
        lenient().when(client.getLastUpdate(anyString())).thenReturn(Mono.just(lastUpdated));
    }

    @Test
    void shouldNotifyUsersWhenUpdateIsDetected() {
        // Arrange
        Link link = new Link(1L, "https://example.com", lastChecked);
        when(linkRepository.getAllLinks()).thenReturn(List.of(link));

        // Act
        linkMonitoringService.checkForUpdates();

        // Assert
        verify(linkUpdateNotifier, times(1)).notify(link.getId());
        verify(linkRepository, times(1)).updateLastChecked(eq(link.getId()), any());
    }

    @Test
    void shouldNotNotifyIfNoUpdateIsDetected() {
        // Arrange
        Link link = new Link(1L, "https://example.com", lastUpdated);
        when(linkRepository.getAllLinks()).thenReturn(List.of(link));

        // Act
        linkMonitoringService.checkForUpdates();

        // Assert
        verify(linkUpdateNotifier, never()).notify(link.getId());
        verify(linkRepository, never()).updateLastChecked(anyLong(), any());
    }

    @Test
    void shouldRemoveBrokenLinks() {
        // Arrange
        Link link = new Link(1L, "https://example.com", lastChecked);
        when(linkRepository.getAllLinks()).thenReturn(List.of(link));
        when(client.getLastUpdate("https://example.com")).thenReturn(Mono.error(new RuntimeException("404 Not Found")));

        // Act
        linkMonitoringService.checkForUpdates();

        // Assert
        verify(linkUpdateNotifier, times(1)).notifyBrokenLink(link.getId());
        verify(linkRepository, times(1)).cascadeRemoveLink(link.getId());
    }
}
