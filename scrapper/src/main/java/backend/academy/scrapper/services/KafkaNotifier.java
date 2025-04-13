package backend.academy.scrapper.services;

import static backend.academy.scrapper.config.KafkaProducerConfig.JSON_KAFKA_TEMPLATE;

import backend.academy.models.models.LinkUpdate;
import backend.academy.scrapper.config.TopicProperties;
import backend.academy.scrapper.db_services.IChatLinkService;
import backend.academy.scrapper.db_services.ILinkService;
import backend.academy.scrapper.models.Link;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "message-transport", havingValue = "Kafka")
public class KafkaNotifier implements INotifier {

    private static final String UPDATE_TEMPLATE =
            "Тема: %s%n" + "Пользователь: %s%n" + "Создано в: %s%n" + "Обновлено в: %s%n" + "Тело обновления: %s";

    private final TopicProperties topicProperties;

    @Qualifier(JSON_KAFKA_TEMPLATE)
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final ILinkService linkService;
    private final IChatLinkService chatLinkRepository;

    public KafkaNotifier(
            TopicProperties topicProperties,
            KafkaTemplate<String, Object> kafkaTemplate,
            ILinkService linkService,
            IChatLinkService chatLinkRepository) {
        this.topicProperties = topicProperties;
        this.kafkaTemplate = kafkaTemplate;
        this.linkService = linkService;
        this.chatLinkRepository = chatLinkRepository;
    }

    @Override
    public void notify(Long id, Object data, Boolean isBroken) {
        LinkUpdate linkUpdate = createLinkUpdate(id, data, isBroken);
        log.info("Sending {} message using Kafka for link {}", isBroken ? "broken link" : "update", id);

        kafkaTemplate.send(topicProperties.getTopic(), id.toString(), linkUpdate);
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
