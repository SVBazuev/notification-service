package edu.example.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import edu.example.dto.NotificationOperation;
import edu.example.dto.NotificationRequest;

@Slf4j
@Service
public class LoggingEmailSender implements EmailSender {
    @Override
    public void send(NotificationRequest request) {
        String subject = request.operation() == NotificationOperation.CREATE
            ? "Аккаунт создан" : "Аккаунт удалён";
        String text = request.operation() == NotificationOperation.CREATE
            ? "Здравствуйте! Ваш аккаунт на сайте был успешно создан."
            : "Здравствуйте! Ваш аккаунт был удалён.";
        log.info("Отправка email на {}: {} - {}", request.email(), subject, text);
    }
}
