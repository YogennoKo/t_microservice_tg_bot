package backend.academy.scrapper.db_services;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.scrapper.TestConfigForDB;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.repositories.OrmLinkRepository;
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
class OrmLinkServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private OrmLinkService ormLinkService;

    @Autowired
    private OrmLinkRepository ormLinkRepository;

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
        Link link = ormLinkService.addLink(url);

        // Assert
        assertThat(link).isNotNull();
        assertThat(link.getUrl()).isEqualTo(url);
        assertThat(ormLinkRepository.existsById(link.getLinkId())).isTrue();
    }

    @Test
    @Rollback
    @Transactional
    void getLink_ShouldReturnLinkIfExists() {
        // Arrange
        String url = "http://example.com";
        Link link = ormLinkService.addLink(url);
        Long linkId = link.getLinkId();

        // Act
        Optional<Link> retrievedLink = ormLinkService.getLink(linkId);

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
        Link link = ormLinkService.addLink(url);
        Long linkId = link.getLinkId();

        // Act
        ormLinkService.removeLink(linkId);

        // Assert
        assertThat(ormLinkRepository.existsById(linkId)).isFalse();
    }
}
