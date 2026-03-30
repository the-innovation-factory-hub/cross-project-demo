package com.novacrm.notifications.api.infrastructure.adapter.in.rest.dto;

import com.novacrm.notifications.api.domain.model.NotificationType;

import java.util.Set;

public record UpdatePreferencesRequest(
        Set<NotificationType> disabledTypes
) {}
