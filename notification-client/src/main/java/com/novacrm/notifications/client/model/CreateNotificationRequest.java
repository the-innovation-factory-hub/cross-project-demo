package com.novacrm.notifications.client.model;

import java.util.UUID;

public record CreateNotificationRequest(
        UUID userId,
        NotificationType type,
        String title,
        String message
) {}
