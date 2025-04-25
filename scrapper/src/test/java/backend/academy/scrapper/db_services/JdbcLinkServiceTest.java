package backend.academy.scrapper.db_services;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.scrapper.TestConfigForDB;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.services.INotifier;
import backend.academy.scrapper.services.LinkMonitoringService;
import java.util.Optional;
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
class JdbcLinkServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private JdbcLinkService jdbcLinkService;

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
    void addLink_ShouldInsertLink() {
        // Arrange
        String url = "http://example.com";

        // Act
        Link savedLink = jdbcLinkService.addLink(url);

        // Assert
        String sql = "SELECT COUNT(*) FROM links WHERE link_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, savedLink.getLinkId());
        assertThat(count).isNotNull();
        assertThat(count).isEqualTo(1);
    }

    @Test
    @Rollback
    @Transactional
    void getLink_ShouldReturnLink() {
        // Arrange
        String url = "http://example.com";
        Link link = jdbcLinkService.addLink(url);

        // Act
        Optional<Link> retrievedLink = jdbcLinkService.getLink(link.getLinkId());

        // Assert
        assertThat(retrievedLink).isPresent();
        assertThat(retrievedLink.get().getUrl()).isEqualTo(url);
    }

    @Test
    @Rollback
    @Transactional
    void removeLink_ShouldDeleteLink() {
        // Arrange
        String url = "http://example.com";
        Link link = jdbcLinkService.addLink(url);

        // Act
        jdbcLinkService.removeLink(link.getLinkId());

        // Assert
        String sql = "SELECT COUNT(*) FROM links WHERE link_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, link.getLinkId());
        assertThat(count).isNotNull();
        assertThat(count).isEqualTo(0);
    }
}
