package edu.example.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import edu.example.dto.NotificationRequest;
import edu.example.service.EmailSender;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventConsumer {

    private final EmailSender emailSender;

    @KafkaListener(
        topics = "${app.kafka.topic.user-events}",
        groupId = "${spring.kafka.consumer.group-id}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(NotificationRequest request) {
        log.info("Получено сообщение из Kafka: {}", request);
        emailSender.send(request);
    }
}
