package com.novacrm.notifications.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Set;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NotificationPreferences(
        UUID id,
        UUID userId,
        Set<NotificationType> disabledTypes
) {}
