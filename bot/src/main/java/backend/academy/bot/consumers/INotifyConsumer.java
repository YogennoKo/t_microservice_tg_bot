package backend.academy.bot.consumers;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.support.Acknowledgment;

public interface INotifyConsumer {

    void consume(ConsumerRecord<String, Object> record, Acknowledgment acknowledgment);
}
