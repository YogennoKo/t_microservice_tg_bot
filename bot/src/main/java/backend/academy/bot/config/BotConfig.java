package backend.academy.bot.config;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record BotConfig(@NotEmpty String telegramToken, @NotEmpty String scrapperUrl, Events events) {
    public record Events(@NotEmpty String topic, @NotEmpty boolean failOnProcessing, @NotEmpty int concurrency) {}
}
