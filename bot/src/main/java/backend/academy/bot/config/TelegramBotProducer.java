package backend.academy.bot.config;

import com.pengrad.telegrambot.TelegramBot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramBotProducer {
    private static final Logger LOGGER = LoggerFactory.getLogger(TelegramBotProducer.class);

    @Bean
    public TelegramBot telegramBot(BotConfig botConfig) {
        LOGGER.info("Creating Telegram bot");
        return new TelegramBot(botConfig.telegramToken());
    }
}
