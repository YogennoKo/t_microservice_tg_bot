package backend.academy.scrapper.db_services;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.scrapper.TestConfigForDB;
import backend.academy.scrapper.services.INotifier;
import backend.academy.scrapper.services.LinkMonitoringService;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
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
@TestPropertySource(properties = "app.access-type=SQL")
class JdbcChatLinkServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private JdbcChatLinkService jdbcChatLinkService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
    void addTracking_ShouldInsertTracking() {
        // Arrange
        Long chatId = 1L;
        Long linkId = 1L;
        List<String> tags = List.of("tag1", "tag2");
        List<String> filters = List.of("filter1", "filter2");

        // Insert chat and link records
        jdbcTemplate.update("INSERT INTO chats (chat_id, active) VALUES (?, ?)", chatId, true);
        jdbcTemplate.update("INSERT INTO links (link_id, url) VALUES (?, ?)", linkId, "http://example.com");

        // Act
        jdbcChatLinkService.addTracking(chatId, linkId, tags, filters);

        // Assert
        String sql = "SELECT COUNT(*) FROM chat_links WHERE chat_id = ? AND link_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, chatId, linkId);
        assertThat(count).isNotNull();
        assertThat(count).isEqualTo(1);
    }

    @Test
    @Rollback
    @Transactional
    void getTrackedLinks_ShouldReturnLinks() {
        // Arrange
        Long chatId = 1L;
        Long linkId = 1L;

        // Insert chat and link records
        jdbcTemplate.update("INSERT INTO chats (chat_id, active) VALUES (?, ?)", chatId, true);
        jdbcTemplate.update("INSERT INTO links (link_id, url) VALUES (?, ?)", linkId, "http://example.com");

        jdbcChatLinkService.addTracking(chatId, linkId, List.of(), List.of());

        // Act
        List<Long> trackedLinks = jdbcChatLinkService.getTrackedLinks(chatId);

        // Assert
        assertThat(trackedLinks).contains(linkId);
    }

    @Test
    @Rollback
    @Transactional
    void removeTracking_ShouldDeleteTracking() {
        // Arrange
        Long chatId = 1L;
        Long linkId = 1L;

        // Insert chat and link records
        jdbcTemplate.update("INSERT INTO chats (chat_id, active) VALUES (?, ?)", chatId, true);
        jdbcTemplate.update("INSERT INTO links (link_id, url) VALUES (?, ?)", linkId, "http://example.com");

        jdbcChatLinkService.addTracking(chatId, linkId, List.of(), List.of());

        // Act
        boolean removed = jdbcChatLinkService.removeTracking(chatId, linkId);

        // Assert
        assertThat(removed).isTrue();
        String sql = "SELECT COUNT(*) FROM chat_links WHERE chat_id = ? AND link_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, chatId, linkId);
        assertThat(count).isNotNull();
        assertThat(count).isEqualTo(0);
    }
}
