package backend.academy.scrapper.db_services;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.scrapper.TestConfigForDB;
import backend.academy.scrapper.repositories.OrmChatLinkRepository;
import backend.academy.scrapper.repositories.OrmChatRepository;
import backend.academy.scrapper.repositories.OrmLinkRepository;
import backend.academy.scrapper.services.INotifier;
import backend.academy.scrapper.services.LinkMonitoringService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@Import(TestConfigForDB.class)
@EnableAutoConfiguration(
        exclude = {
            INotifier.class,
            LinkMonitoringService.class,
        })
@Testcontainers
@TestPropertySource(properties = "app.access-type=ORM")
class OrmChatLinkServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private OrmChatLinkService ormChatLinkService;

    @Autowired
    private OrmChatService ormChatService;

    @Autowired
    private OrmLinkService ormLinkService;

    @Autowired
    private OrmChatRepository ormChatRepository;

    @Autowired
    private OrmChatLinkRepository ormChatLinkRepository;

    @Autowired
    private OrmLinkRepository ormLinkRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @DynamicPropertySource
    static void jdbcProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeAll
    static void setup() {
        postgres.start();
    }

    @AfterAll
    static void tearDown() {
        postgres.stop();
    }

    @Test
    @Rollback
    @Transactional
    void addTracking_ShouldInsertChatLink() {
        // Arrange
        String url = "http://example.com";
        Long chatId = 1L;
        List<String> tags = List.of("news", "tech");
        List<String> filters = List.of("filter1", "filter2");

        ormChatService.addChat(chatId);
        ormLinkService.addLink(url);
        entityManager.flush();
        Long linkId = ormLinkService.getLinkIdByUrl(url).orElseThrow(() -> new RuntimeException("Link not found"));
        // Act
        ormChatLinkService.addTracking(chatId, linkId, tags, filters);

        // Assert
        assertThat(ormChatLinkRepository.findByChatAndLink(
                        ormChatRepository.findById(chatId).orElseThrow(),
                        ormLinkRepository.findById(linkId).orElseThrow()))
                .isPresent();
    }

    @Test
    @Rollback
    @Transactional
    void getTrackedLinks_ShouldReturnLinkIds() {
        // Arrange
        Long chatId = 1L;
        String url = "http://example.com";
        ormChatService.addChat(chatId);
        ormLinkService.addLink(url);
        Long linkId = ormLinkService.getLinkIdByUrl(url).orElseThrow(() -> new RuntimeException("Link not found"));

        ormChatLinkService.addTracking(chatId, linkId, List.of("tag1"), List.of("filter1"));

        // Act
        List<Long> trackedLinks = ormChatLinkService.getTrackedLinks(chatId);

        // Assert
        assertThat(trackedLinks).containsExactly(linkId);
    }

    @Test
    @Rollback
    @Transactional
    void removeTracking_ShouldDeleteChatLink() {
        // Arrange
        Long chatId = 3L;
        String url = "http://example.com";
        ormChatService.addChat(chatId);
        ormLinkService.addLink(url);
        Long linkId = ormLinkService.getLinkIdByUrl(url).orElseThrow(() -> new RuntimeException("Link not found"));
        ormChatLinkService.addTracking(chatId, linkId, List.of("tagA"), List.of("filterA"));

        // Act
        boolean removed = ormChatLinkService.removeTracking(chatId, linkId);

        // Assert
        assertThat(removed).isTrue();
        assertThat(ormChatLinkRepository.findByChatAndLink(
                        ormChatRepository.findById(chatId).orElseThrow(),
                        ormLinkRepository.findById(linkId).orElseThrow()))
                .isNotPresent();
    }
}
