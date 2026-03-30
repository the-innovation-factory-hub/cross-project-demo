package com.novacrm.notifications.api.domain.port;

import com.novacrm.notifications.api.domain.model.NotificationPreferences;

import java.util.Optional;
import java.util.UUID;

public interface PreferencesRepository {

    NotificationPreferences save(NotificationPreferences preferences);

    Optional<NotificationPreferences> findByUserId(UUID userId);
}
