package backend.academy.scrapper.services;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "monitoring")
@Getter
@Setter
public class MonitoringConfig {
    private int batchSize;
    private long updateCheckDelayMillis;
    private int threadCount;
}

