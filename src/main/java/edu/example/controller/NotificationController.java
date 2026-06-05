package edu.example.controller;

import edu.example.dto.NotificationRequest;
import edu.example.service.EmailSender;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final EmailSender emailSender;

    @PostMapping("/email")
    @ResponseStatus(HttpStatus.OK)
    public void sendEmail(@Valid @RequestBody NotificationRequest request) {
        log.info("REST запрос на отправку email: {}", request);
        emailSender.send(request);
    }
}
