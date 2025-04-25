package backend.academy.bot.consumers;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import backend.academy.bot.KafkaTestProducerConfig;
import backend.academy.bot.utility.services.IMessageService;
import backend.academy.models.models.LinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;

@Slf4j
@SpringBootTest
@Testcontainers
@Import(KafkaTestProducerConfig.class)
class LinkUpdateKafkaConsumerIntegrationTest {

    private static final String TOPIC = "update-topic";
    private static final String DLQ_TOPIC = TOPIC + "-dlt";

    @Container
    protected static final ConfluentKafkaContainer kafkaContainer =
            new ConfluentKafkaContainer("confluentinc/cp-kafka:7.4.0");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
        registry.add("app.events.topic", () -> TOPIC);
        registry.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");
        registry.add("spring.kafka.listener.missing-topics-fatal", () -> "false");

        registry.add("spring.kafka.listener.default-topic.dlt-suffix", () -> "-dlt");
        registry.add("spring.kafka.consumer.properties.spring.deserializer.value.delegate.type", () -> "*");
        registry.add("spring.kafka.consumer.properties.spring.json.trusted.packages", () -> "*");
        registry.add("spring.kafka.listener.retry.enabled", () -> "false");
    }

    @Autowired
    @Qualifier("testKafkaTemplate")
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private LinkUpdateNotifyConsumer linkUpdateKafkaConsumer;

    @Autowired
    private ObjectMapper objectMapper;

    @Mock
    private IMessageService messageService;

    @Captor
    private ArgumentCaptor<String> messageCaptor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(linkUpdateKafkaConsumer, "messageService", messageService);
    }

    @Test
    void shouldConsumeValidMessageAndCallService() throws Exception {
        // given
        LinkUpdate update = new LinkUpdate(1L, "https://example.com", "Valid update", List.of(100L, 200L));

        // when
        kafkaTemplate.send(TOPIC, "key", update);
        kafkaTemplate.flush();

        // then
        Awaitility.await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            verify(messageService, times(2)).sendMessage(anyLong(), messageCaptor.capture());
        });

        List<String> capturedMessages = messageCaptor.getAllValues();
        assertTrue(capturedMessages.stream().allMatch(msg -> msg.contains("Valid update")));
    }

    @Test
    void shouldSendInvalidJsonToDLQ() throws Exception {
        // given
        String invalidJson = "{\"invalidField\":\"value\"}"; // Полностью невалидный JSON

        // when
        kafkaTemplate.send(TOPIC, "error-key", invalidJson).get();
        kafkaTemplate.flush();

        Thread.sleep(3000);

        // then
        Consumer<String, Object> consumer = createTestConsumer();
        int maxRetries = 10;
        boolean found = false;

        for (int i = 0; i < maxRetries && !found; i++) {
            ConsumerRecords<String, Object> records = consumer.poll(Duration.ofMillis(2000));
            if (!records.isEmpty()) {
                log.info("Найдены записи в DLQ: {}", records.count());
                found = true;
            } else {
                log.info("Попытка #{}: записи в DLQ не найдены", i + 1);
                Thread.sleep(1000);
            }
        }

        consumer.close();
        assertTrue(found, "Сообщение должно быть в DLQ");
    }

    @Test
    void shouldCorrectlyMapValidJsonToDto() throws Exception {
        // given
        String validJson =
                "{\"id\":2,\"url\":\"https://test.com\",\"description\":\"Test description\",\"tgChatIds\":[300,400]}";
        LinkUpdate update = objectMapper.readValue(validJson, LinkUpdate.class);
        log.info("Отправляем сообщение: {}", update);

        // when
        kafkaTemplate.send(TOPIC, "key", update).get();
        kafkaTemplate.flush();

        // then
        Awaitility.await()
                .atMost(20, TimeUnit.SECONDS)
                .pollInterval(Duration.ofSeconds(1))
                .untilAsserted(() -> {
                    verify(messageService, times(2)).sendMessage(anyLong(), contains("Test description"));
                    log.info("Проверка выполнена успешно");
                });
    }

    @Test
    void shouldSendInvalidFieldsToDLQ() throws Exception {
        // given
        LinkUpdate invalidUpdate = new LinkUpdate(null, "https://example.com", "Valid update", List.of());

        // when - отправляем строку JSON напрямую
        kafkaTemplate.send(TOPIC, "invalid-key", invalidUpdate).get();
        kafkaTemplate.flush();

        Thread.sleep(3000);

        // then
        Consumer<String, Object> consumer = createTestConsumer();
        int maxRetries = 10;
        boolean found = false;

        for (int i = 0; i < maxRetries && !found; i++) {
            ConsumerRecords<String, Object> records = consumer.poll(Duration.ofSeconds(2));
            if (!records.isEmpty()) {
                log.info("Найдены записи в DLQ: {}", records.count());
                found = true;
            } else {
                log.info("Попытка #{}: записи в DLQ не найдены", i + 1);
                Thread.sleep(1000);
            }
        }

        consumer.close();
        assertTrue(found, "DLQ должна содержать сообщение с невалидными полями");
    }

    private Consumer<String, Object> createTestConsumer() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaContainer.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-dlt-consumer");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");

        Consumer<String, Object> consumer = new KafkaConsumer<>(props);
        consumer.subscribe(List.of(LinkUpdateKafkaConsumerIntegrationTest.DLQ_TOPIC));
        return consumer;
    }
}
