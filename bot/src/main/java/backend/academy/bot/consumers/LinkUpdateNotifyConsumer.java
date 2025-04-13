package backend.academy.bot.consumers;

import backend.academy.bot.utility.services.IMessageService;
import backend.academy.models.models.LinkUpdate;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class LinkUpdateNotifyConsumer implements INotifyConsumer {

    private final IMessageService messageService;

    @Override
    @SneakyThrows
    @KafkaListener(containerFactory = "kafkaListenerContainerFactory", topics = "${app.events.topic}")
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment acknowledgment) {
        try {
            log.info("Message received: key = {}, value = {}", record.key(), record.value());
            LinkUpdate update = (LinkUpdate) record.value();
            for (Long chatId : update.getTgChatIds()) {
                messageService.sendMessage(chatId, update.toString());
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing message: {}", e.getMessage());
        }
    }
}
