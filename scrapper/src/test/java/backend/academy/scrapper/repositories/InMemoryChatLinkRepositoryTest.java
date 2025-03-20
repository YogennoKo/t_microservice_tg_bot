package backend.academy.scrapper.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryChatLinkRepositoryTest {

    private InMemoryChatLinkRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryChatLinkRepository();
    }

    @Test
    void addTrackingAddsChatLink() {
        repository.addTracking(1L, 100L, List.of("tag1"), List.of("filter1"));
        List<Long> trackedLinks = repository.getTrackedLinks(1L);
        assertEquals(1, trackedLinks.size());
        assertEquals(100L, trackedLinks.get(0));
    }

    @Test
    void getTrackedLinksReturnsEmptyListForUnknownChatId() {
        List<Long> trackedLinks = repository.getTrackedLinks(999L);
        assertTrue(trackedLinks.isEmpty());
    }

    @Test
    void getTagsReturnsTagsForChatAndLink() {
        repository.addTracking(1L, 100L, List.of("tag1", "tag2"), List.of("filter1"));
        List<String> tags = repository.getTags(1L, 100L);
        assertEquals(List.of("tag1", "tag2"), tags);
    }

    @Test
    void getTagsReturnsEmptyListForUnknownLinkId() {
        repository.addTracking(1L, 100L, List.of("tag1"), List.of("filter1"));
        List<String> tags = repository.getTags(1L, 999L);
        assertTrue(tags.isEmpty());
    }

    @Test
    void getFiltersReturnsFiltersForChatAndLink() {
        repository.addTracking(1L, 100L, List.of("tag1"), List.of("filter1", "filter2"));
        List<String> filters = repository.getFilters(1L, 100L);
        assertEquals(List.of("filter1", "filter2"), filters);
    }

    @Test
    void getFiltersReturnsEmptyListForUnknownLinkId() {
        repository.addTracking(1L, 100L, List.of("tag1"), List.of("filter1"));
        List<String> filters = repository.getFilters(1L, 999L);
        assertTrue(filters.isEmpty());
    }

    @Test
    void removeTrackingRemovesChatLink() {
        repository.addTracking(1L, 100L, List.of("tag1"), List.of("filter1"));
        boolean removed = repository.removeTracking(1L, 100L);
        assertTrue(removed);
        List<Long> trackedLinks = repository.getTrackedLinks(1L);
        assertTrue(trackedLinks.isEmpty());
    }

    @Test
    void removeTrackingReturnsFalseForUnknownLinkId() {
        repository.addTracking(1L, 100L, List.of("tag1"), List.of("filter1"));
        boolean removed = repository.removeTracking(1L, 999L);
        assertFalse(removed);
    }

    @Test
    void getChatIdsByLinkIdReturnsChatIdsTrackingLink() {
        repository.addTracking(1L, 100L, List.of("tag1"), List.of("filter1"));
        repository.addTracking(2L, 100L, List.of("tag2"), List.of("filter2"));
        List<Long> chatIds = repository.getChatIdsByLinkId(100L);
        assertEquals(2, chatIds.size());
        assertTrue(chatIds.contains(1L));
        assertTrue(chatIds.contains(2L));
    }

    @Test
    void getChatIdsByLinkIdReturnsEmptyListForUnknownLinkId() {
        List<Long> chatIds = repository.getChatIdsByLinkId(999L);
        assertTrue(chatIds.isEmpty());
    }
}
