package com.novacrm.notifications.api.domain.service;

import com.novacrm.notifications.api.domain.model.NotificationPreferences;
import com.novacrm.notifications.api.domain.model.NotificationType;
import com.novacrm.notifications.api.domain.port.PreferencesRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.UUID;

public class PreferencesService {

    private static final Logger log = LoggerFactory.getLogger(PreferencesService.class);

    private final PreferencesRepository preferencesRepository;

    public PreferencesService(PreferencesRepository preferencesRepository) {
        this.preferencesRepository = preferencesRepository;
    }

    public NotificationPreferences getByUserId(UUID userId) {
        return preferencesRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("No preferences found for user {}, returning defaults", userId);
                    return new NotificationPreferences(userId);
                });
    }

    public NotificationPreferences update(UUID userId, Set<NotificationType> disabledTypes) {
        var preferences = preferencesRepository.findByUserId(userId)
                .orElseGet(() -> new NotificationPreferences(userId));
        preferences.setDisabledTypes(disabledTypes);
        var saved = preferencesRepository.save(preferences);
        log.info("Updated preferences for user {}: disabled types = {}", userId, disabledTypes);
        return saved;
    }
}
