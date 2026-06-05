package edu.example.service;

import edu.example.dto.NotificationRequest;

public interface EmailSender {
    void send(NotificationRequest request);
}
