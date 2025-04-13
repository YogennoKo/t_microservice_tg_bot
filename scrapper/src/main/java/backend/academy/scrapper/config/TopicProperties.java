package backend.academy.scrapper.config;

import lombok.Getter;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaAdmin;

@Getter
@Configuration
public class TopicProperties {

    private final String topic;
    private final int partitions;
    private final short replicas;

    public TopicProperties(ScrapperConfig config) {
        this.topic = config.events().topic();
        this.partitions = config.events().partitions();
        this.replicas = config.events().replicas();
    }

    public KafkaAdmin.NewTopics toNewTopics() {
        return new KafkaAdmin.NewTopics(
                new NewTopic(topic, partitions, replicas), new NewTopic(topic + "-dlt", partitions, replicas));
    }
}
