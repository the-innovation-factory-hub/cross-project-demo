package com.novacrm.notifications.api.domain.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID userId;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "disabled_notification_types", joinColumns = @JoinColumn(name = "preferences_id"))
    @Column(name = "notification_type")
    private Set<NotificationType> disabledTypes = new HashSet<>();

    protected NotificationPreferences() {}

    public NotificationPreferences(UUID userId) {
        this.userId = userId;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public Set<NotificationType> getDisabledTypes() { return disabledTypes; }

    public void setDisabledTypes(Set<NotificationType> disabledTypes) {
        this.disabledTypes = new HashSet<>(disabledTypes);
    }

    public boolean isTypeDisabled(NotificationType type) {
        return disabledTypes.contains(type);
    }
}
