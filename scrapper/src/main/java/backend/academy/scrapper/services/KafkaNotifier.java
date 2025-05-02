package backend.academy.scrapper.services;

import static backend.academy.scrapper.config.KafkaProducerConfig.JSON_KAFKA_TEMPLATE;

import backend.academy.models.models.LinkUpdate;
import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.db_services.IChatLinkService;
import backend.academy.scrapper.db_services.ILinkService;
import backend.academy.scrapper.models.Link;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.message-transport", havingValue = "Kafka")
public class KafkaNotifier implements INotifier {

    private static final String UPDATE_TEMPLATE =
            "Тема: %s%n" + "Пользователь: %s%n" + "Создано в: %s%n" + "Обновлено в: %s%n" + "Тело обновления: %s";

    private final String topicName;

    @Qualifier(JSON_KAFKA_TEMPLATE)
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final ILinkService linkService;
    private final IChatLinkService chatLinkRepository;
    private final HttpNotifier httpNotifier;

    public KafkaNotifier(
            ScrapperConfig scrapperConfig,
            KafkaTemplate<String, Object> kafkaTemplate,
            ILinkService linkService,
            IChatLinkService chatLinkRepository,
            @Lazy HttpNotifier httpNotifier) {
        this.topicName = scrapperConfig.events().topic();
        this.kafkaTemplate = kafkaTemplate;
        this.linkService = linkService;
        this.chatLinkRepository = chatLinkRepository;
        this.httpNotifier = httpNotifier;
    }

    @Override
    @Retry(name = "defaultRetry")
    @CircuitBreaker(name = "defaultCircuitBreaker", fallbackMethod = "fallback")
    public void notify(Long id, Object data, Boolean isBroken) {
        LinkUpdate linkUpdate = createLinkUpdate(id, data, isBroken);
        log.info("Sending {} message using Kafka for link {}", isBroken ? "broken link" : "update", id);

        kafkaTemplate.send(topicName, id.toString(), linkUpdate);
    }

    @Override
    public void fallback(Long id, Object data, Boolean isBroken, Throwable throwable) {
        log.warn("Kafka transport failed, falling back to HTTP for link {}", id, throwable);
        httpNotifier.notify(id, data, isBroken);
    }

    private LinkUpdate createLinkUpdate(Long id, Object data, Boolean isBroken) {
        String description = isBroken ? "Сломанная ссылка" : getDescription(data, UPDATE_TEMPLATE);
        return new LinkUpdate(
                id,
                linkService.getLink(id).map(Link::getUrl).orElse(""),
                description,
                chatLinkRepository.getChatIdsByLinkId(id));
    }
}
