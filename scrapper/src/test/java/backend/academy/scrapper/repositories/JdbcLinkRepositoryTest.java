package backend.academy.scrapper.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.scrapper.TestConfigForDB;
import backend.academy.scrapper.models.Link;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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
@Testcontainers
@TestPropertySource(properties = "app.access-type=SQL")
class JdbcLinkRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private JdbcLinkRepository jdbcLinkRepository;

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
    void save_ShouldInsertLink() {
        // Arrange
        Link link = new Link();
        link.setUrl("http://example.com");
        link.setLastChecked(Instant.now());

        // Act
        Link savedLink = jdbcLinkRepository.save(link);

        // Assert
        String sql = "SELECT COUNT(*) FROM links WHERE link_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, savedLink.getLinkId());
        assertThat(count).isNotNull();
        assertThat(count).isEqualTo(1);
    }

    @Test
    @Rollback
    @Transactional
    void getByUrl_ShouldReturnLink() {
        // Arrange
        String url = "http://example.com";
        Link link = new Link();
        link.setUrl(url);
        link.setLastChecked(Instant.now());
        jdbcLinkRepository.save(link);

        // Act
        Optional<Link> retrievedLink = jdbcLinkRepository.getByUrl(url);

        // Assert
        assertThat(retrievedLink).isPresent();
        assertThat(retrievedLink.get().getUrl()).isEqualTo(url);
    }

    @Test
    @Rollback
    @Transactional
    void deleteById_ShouldRemoveLink() {
        // Arrange
        Link link = new Link();
        link.setUrl("http://example.com");
        link.setLastChecked(Instant.now());
        Link savedLink = jdbcLinkRepository.save(link);

        // Act
        jdbcLinkRepository.deleteById(savedLink.getLinkId());

        // Assert
        Optional<Link> retrievedLink = jdbcLinkRepository.findById(savedLink.getLinkId());
        assertThat(retrievedLink).isNotPresent();
    }
}
