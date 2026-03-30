package com.novacrm.notifications.api.domain.service;

import com.novacrm.notifications.api.domain.model.Notification;
import com.novacrm.notifications.api.domain.model.NotificationType;
import com.novacrm.notifications.api.domain.port.NotificationRepository;
import com.novacrm.notifications.api.domain.port.PreferencesRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final PreferencesRepository preferencesRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               PreferencesRepository preferencesRepository) {
        this.notificationRepository = notificationRepository;
        this.preferencesRepository = preferencesRepository;
    }

    public Notification create(UUID userId, NotificationType type, String title, String message) {
        var preferences = preferencesRepository.findByUserId(userId);
        if (preferences.isPresent() && preferences.get().isTypeDisabled(type)) {
            log.info("Notification type {} is disabled for user {}, rejecting creation", type, userId);
            throw new NotificationTypeDisabledException(userId, type);
        }

        var notification = new Notification(userId, type, title, message);
        var saved = notificationRepository.save(notification);
        log.info("Created notification {} of type {} for user {}", saved.getId(), type, userId);
        return saved;
    }

    public List<Notification> getByUserId(UUID userId) {
        return notificationRepository.findByUserId(userId);
    }

    public Notification markAsRead(UUID notificationId) {
        var notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));
        notification.markAsRead();
        return notificationRepository.save(notification);
    }

    public static class NotificationNotFoundException extends RuntimeException {
        public NotificationNotFoundException(UUID id) {
            super("Notification with id " + id + " not found");
        }
    }

    public static class NotificationTypeDisabledException extends RuntimeException {
        public NotificationTypeDisabledException(UUID userId, NotificationType type) {
            super("Notification type " + type + " is disabled for user " + userId);
        }
    }
}
