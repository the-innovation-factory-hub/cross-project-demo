package com.novacrm.notifications.api.infrastructure.adapter.out.jpa;

import com.novacrm.notifications.api.domain.model.NotificationPreferences;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PreferencesJpaRepository extends JpaRepository<NotificationPreferences, UUID> {

    Optional<NotificationPreferences> findByUserId(UUID userId);
}
