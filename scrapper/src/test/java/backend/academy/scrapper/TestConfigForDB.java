package backend.academy.scrapper;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;

@TestConfiguration
@ComponentScan(
        basePackages = {
            "backend.academy.scrapper.db_services",
            "backend.academy.scrapper.repositories",
            "backend.academy.scrapper.models",
        })
public class TestConfigForDB {}
