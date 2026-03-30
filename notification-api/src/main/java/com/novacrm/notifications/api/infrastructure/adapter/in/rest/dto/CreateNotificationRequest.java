package com.novacrm.notifications.api.infrastructure.adapter.in.rest.dto;

import com.novacrm.notifications.api.domain.model.NotificationType;

import java.util.UUID;

public record CreateNotificationRequest(
        UUID userId,
        NotificationType type,
        String title,
        String message
) {}
