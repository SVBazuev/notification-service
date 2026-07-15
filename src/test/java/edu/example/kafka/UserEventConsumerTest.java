package edu.example.kafka;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;

import edu.example.dto.NotificationOperation;
import edu.example.dto.NotificationRequest;
import edu.example.service.EmailSender;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest
@EmbeddedKafka(topics = {"user-events"}, partitions = 1)
@ActiveProfiles("test")
class UserEventConsumerTest {

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @MockBean
    private EmailSender emailSender;

    private KafkaTemplate<String, NotificationRequest> kafkaTemplate;

    @BeforeEach
    void setUp() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Map<String, Object> producerProps = KafkaTestUtils
            .producerProps(embeddedKafkaBroker);
        producerProps.put(
            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
            StringSerializer.class
        );
        producerProps.put(
            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
            JsonSerializer.class
        );
        DefaultKafkaProducerFactory<String, NotificationRequest> pf =
                new DefaultKafkaProducerFactory<>(producerProps);
        kafkaTemplate = new KafkaTemplate<>(pf);
    }

    @Test
    void shouldCallEmailSenderOnKafkaMessage() throws Exception {
        NotificationRequest request = new NotificationRequest(
            NotificationOperation.CREATE, "test@example.ya"
        );

        kafkaTemplate.send("user-events", request)
            .get(10, TimeUnit.SECONDS);

        verify(emailSender, timeout(10000)).send(request);
    }
}
