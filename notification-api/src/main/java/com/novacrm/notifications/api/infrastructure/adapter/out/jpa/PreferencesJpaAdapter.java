package com.novacrm.notifications.api.infrastructure.adapter.out.jpa;

import com.novacrm.notifications.api.domain.model.NotificationPreferences;
import com.novacrm.notifications.api.domain.port.PreferencesRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PreferencesJpaAdapter implements PreferencesRepository {

    private final PreferencesJpaRepository jpaRepository;

    public PreferencesJpaAdapter(PreferencesJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public NotificationPreferences save(NotificationPreferences preferences) {
        return jpaRepository.save(preferences);
    }

    @Override
    public Optional<NotificationPreferences> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId);
    }
}
