package backend.academy.scrapper;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = "app.message-transport")
class ScrapperApplicationTests {
    @Test
    void contextLoads() {}
}
