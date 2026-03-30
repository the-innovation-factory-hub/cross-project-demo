package com.novacrm.notifications.client.model;

import java.util.Set;

public record UpdatePreferencesRequest(
        Set<NotificationType> disabledTypes
) {}
