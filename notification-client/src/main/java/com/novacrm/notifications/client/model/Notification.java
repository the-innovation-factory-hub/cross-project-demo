package com.novacrm.notifications.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Notification(
        UUID id,
        UUID userId,
        NotificationType type,
        String title,
        String message,
        boolean read,
        Instant createdAt,
        Priority priority
) {}
