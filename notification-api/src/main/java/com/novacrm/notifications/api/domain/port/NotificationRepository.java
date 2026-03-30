package com.novacrm.notifications.api.domain.port;

import com.novacrm.notifications.api.domain.model.Notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {

    Notification save(Notification notification);

    List<Notification> findByUserId(UUID userId);

    Optional<Notification> findById(UUID id);
}
