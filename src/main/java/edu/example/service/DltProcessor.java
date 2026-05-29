package edu.example.service;

import edu.example.dto.NotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DltProcessor {

    private final ConsumerFactory<String, NotificationRequest> consumerFactory;
    private final MailHealthChecker mailHealthChecker;
    private final EmailSender emailSender;

    @Value("${app.kafka.dlt-topic:user-events-DLT}")
    private String dltTopic;

    @Scheduled(fixedDelay = 60_000)
    public void processDltIfMailAvailable() {
        if (!mailHealthChecker.isMailServerAvailable()) {
            return;
        }

        log.info("Mailpit available, processing DLT topic: {}", dltTopic);

        try (KafkaConsumer<String, NotificationRequest> consumer =
                (KafkaConsumer<String, NotificationRequest>)
                consumerFactory.createConsumer()) {
            consumer.subscribe(List.of(dltTopic));
            consumer.poll(Duration.ofMillis(100));
            consumer.seekToBeginning(consumer.assignment());

            boolean processed = false;
            while (true) {
                ConsumerRecords<String, NotificationRequest> records =
                    consumer.poll(Duration.ofSeconds(5));
                if (records.isEmpty()) break;

                for (ConsumerRecord<String, NotificationRequest> record : records) {
                    try {
                        emailSender.send(record.value());
                        consumer.commitSync();
                        processed = true;
                        log.info("DLT message processed: {}", record.value());
                    } catch (Exception e) {
                        log.error("Failed to process DLT message, will retry later", e);
                        return;
                    }
                }
            }
            if (processed) log.info("DLT processing completed");
        } catch (Exception e) {
            log.error("Error during DLT processing", e);
        }
    }
}
