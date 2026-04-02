package com.novacrm.notifications.client.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateNotificationRequest(
        UUID userId,
        NotificationType type,
        String title,
        String message,
        Priority priority
) {}
