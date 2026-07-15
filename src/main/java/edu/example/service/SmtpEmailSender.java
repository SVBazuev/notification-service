package edu.example.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import edu.example.dto.NotificationOperation;
import edu.example.dto.NotificationRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmtpEmailSender implements EmailSender {

    private final JavaMailSender mailSender;

    @Override
    public void send(NotificationRequest request) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                message, false, "UTF-8"
            );
            helper.setFrom("noreply@localhost");
            helper.setTo(request.email());
            helper.setSubject(subject(request.operation()));
            helper.setText(body(request.operation()), false);
            mailSender.send(message);
            log.info(
                "Email sent to {}: {}",
                request.email(),
                subject(request.operation())
            );
        } catch (Exception e) {
            log.error("Failed to send email to {}", request.email(), e);
            throw new RuntimeException("Email sending failed", e);
        }
    }

    private String subject(NotificationOperation op) {
        return op == NotificationOperation.CREATE
            ? "Аккаунт создан"
            : "Аккаунт удалён";
    }

    private String body(NotificationOperation op) {
        return op == NotificationOperation.CREATE
            ? "Здравствуйте! Ваш аккаунт был успешно создан."
            : "Здравствуйте! Ваш аккаунт был удалён.";
    }
}
