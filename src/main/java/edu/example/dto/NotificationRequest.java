package edu.example.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationRequest(
    @NotNull(message = "Operation is required")
    NotificationOperation operation,

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    String email
) {}
