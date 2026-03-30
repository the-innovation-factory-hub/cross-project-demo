package com.novacrm.notifications.worker.handler;

import com.novacrm.notifications.client.NotificationClient;
import com.novacrm.notifications.client.NotificationPreferencesClient;
import com.novacrm.notifications.client.model.CreateNotificationRequest;
import com.novacrm.notifications.client.model.NotificationType;
import com.novacrm.notifications.worker.event.CrmEvent;
import com.novacrm.notifications.worker.event.DealStageChanged;
import com.novacrm.notifications.worker.event.LeadAssigned;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificationHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationHandler.class);

    private final NotificationClient notificationClient;
    private final NotificationPreferencesClient preferencesClient;

    public NotificationHandler(NotificationClient notificationClient,
                               NotificationPreferencesClient preferencesClient) {
        this.notificationClient = notificationClient;
        this.preferencesClient = preferencesClient;
    }

    public void handle(CrmEvent event) {
        var type = mapToNotificationType(event);
        var userId = event.userId();

        try {
            var preferences = preferencesClient.getPreferences(userId);
            if (preferences.disabledTypes() != null && preferences.disabledTypes().contains(type)) {
                log.info("Notification type {} is disabled for user {}, skipping event {}", type, userId, event.getClass().getSimpleName());
                return;
            }
        } catch (Exception e) {
            log.warn("Failed to check preferences for user {}, proceeding with notification creation: {}", userId, e.getMessage());
        }

        var title = buildTitle(event);
        var message = buildMessage(event);

        try {
            var notification = notificationClient.createNotification(
                    new CreateNotificationRequest(userId, type, title, message));
            log.info("Created notification {} for user {} from event {}", notification.id(), userId, event.getClass().getSimpleName());
        } catch (Exception e) {
            log.error("Failed to create notification for user {} from event {}: {}", userId, event.getClass().getSimpleName(), e.getMessage());
        }
    }

    private NotificationType mapToNotificationType(CrmEvent event) {
        if (event instanceof LeadAssigned) {
            return NotificationType.NEW_LEAD;
        } else if (event instanceof DealStageChanged) {
            return NotificationType.DEAL_UPDATE;
        }
        throw new IllegalArgumentException("Unknown event type: " + event.getClass());
    }

    private String buildTitle(CrmEvent event) {
        if (event instanceof LeadAssigned e) {
            return "New lead assigned: " + e.leadName();
        } else if (event instanceof DealStageChanged e) {
            return "Deal update: " + e.dealName();
        }
        throw new IllegalArgumentException("Unknown event type: " + event.getClass());
    }

    private String buildMessage(CrmEvent event) {
        if (event instanceof LeadAssigned e) {
            return "A new lead '" + e.leadName() + "' from " + e.source() + " has been assigned to you.";
        } else if (event instanceof DealStageChanged e) {
            return "Deal '" + e.dealName() + "' moved from " + e.fromStage() + " to " + e.toStage() + " (amount: " + e.amount() + ").";
        }
        throw new IllegalArgumentException("Unknown event type: " + event.getClass());
    }
}
