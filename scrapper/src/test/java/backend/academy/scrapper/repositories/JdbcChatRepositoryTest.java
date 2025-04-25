package backend.academy.scrapper.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.scrapper.TestConfigForDB;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@Import(TestConfigForDB.class)
@Testcontainers
@TestPropertySource(properties = "app.access-type=SQL")
class JdbcChatRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private JdbcChatRepository jdbcChatRepository;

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
    void save_ShouldInsertChat() {
        // Arrange
        Long chatId = 1L;
        Boolean active = true;

        // Act
        jdbcChatRepository.save(chatId, active);

        // Assert
        String sql = "SELECT COUNT(*) FROM chats WHERE chat_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, chatId);
        assertThat(count).isNotNull();
        assertThat(count).isEqualTo(1);
    }

    @Test
    void exists_ShouldReturnTrueIfChatExists() {
        // Arrange
        Long chatId = 2L;
        jdbcChatRepository.save(chatId, true);

        // Act
        boolean exists = jdbcChatRepository.exists(chatId);

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    void delete_ShouldRemoveChat() {
        // Arrange
        Long chatId = 3L;
        jdbcChatRepository.save(chatId, true);

        // Act
        jdbcChatRepository.delete(chatId);

        // Assert
        boolean exists = jdbcChatRepository.exists(chatId);
        assertThat(exists).isFalse();
    }
}
