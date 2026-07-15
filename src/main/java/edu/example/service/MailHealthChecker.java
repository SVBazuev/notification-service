package edu.example.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.Socket;

@Component
@Slf4j
public class MailHealthChecker {

    @Value("${spring.mail.port}")
    private int mailPort;

    public boolean isMailServerAvailable() {
        try (Socket socket = new Socket("localhost", mailPort)) {
            return true;
        } catch (Exception e) {
            log.debug("Mailpit not available: {}", e.getMessage());
            return false;
        }
    }
}
