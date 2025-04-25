package backend.academy.bot.consumers;

import backend.academy.bot.utility.services.IMessageService;
import backend.academy.models.models.LinkUpdate;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class LinkUpdateNotifyConsumer implements INotifyConsumer {

    private final IMessageService messageService;
    private final Validator validator;

    @Override
    @SneakyThrows
    @RetryableTopic(
            attempts = "2",
            backoff = @Backoff(delay = 1000, multiplier = 2),
            autoCreateTopics = "true",
            dltTopicSuffix = "-dlt",
            include = {ConstraintViolationException.class})
    @KafkaListener(containerFactory = "kafkaListenerContainerFactory", topics = "${app.events.topic}")
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment acknowledgment) {
        log.info("Message received: key = {}, value = {}", record.key(), record.value());
        LinkUpdate update = (LinkUpdate) record.value();

        var violations = validator.validate(update);
        if (!violations.isEmpty()) {
            log.warn("Validation failed: {}", violations);
            throw new ConstraintViolationException(violations);
        }
        for (Long chatId : update.getTgChatIds()) {
            messageService.sendMessage(chatId, update.toString());
        }

        acknowledgment.acknowledge();
    }
}
