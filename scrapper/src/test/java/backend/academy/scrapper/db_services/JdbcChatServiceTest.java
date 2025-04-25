package backend.academy.scrapper.db_services;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.scrapper.TestConfigForDB;
import backend.academy.scrapper.services.INotifier;
import backend.academy.scrapper.services.LinkMonitoringService;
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
class JdbcChatServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private JdbcChatService jdbcChatService;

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
    void addChat_ShouldInsertChat() {
        // Arrange
        Long chatId = 1L;

        // Act
        jdbcChatService.addChat(chatId);

        // Assert
        String sql = "SELECT COUNT(*) FROM chats WHERE chat_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, chatId);
        assertThat(count).isNotNull();
        assertThat(count).isEqualTo(1);
    }

    @Test
    @Rollback
    @Transactional
    void exists_ShouldReturnTrueIfChatExists() {
        // Arrange
        Long chatId = 1L;
        jdbcChatService.addChat(chatId);

        // Act
        boolean exists = jdbcChatService.exists(chatId);

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    @Rollback
    @Transactional
    void removeChat_ShouldDeleteChat() {
        // Arrange
        Long chatId = 1L;
        jdbcChatService.addChat(chatId);

        // Act
        jdbcChatService.removeChat(chatId);

        // Assert
        String sql = "SELECT COUNT(*) FROM chats WHERE chat_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, chatId);
        assertThat(count).isNotNull();
        assertThat(count).isEqualTo(0);
    }
}
