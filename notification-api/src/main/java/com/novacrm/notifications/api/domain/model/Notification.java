package com.novacrm.notifications.api.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false, length = 255)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Column(nullable = false)
    private boolean read;

    @Column(nullable = false)
    private Instant createdAt;

    protected Notification() {}

    public Notification(UUID userId, NotificationType type, String title, String message, String content, Priority priority) {
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.content = content;
        this.priority = priority;
        this.read = false;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public NotificationType getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getContent() { return content; }
    public Priority getPriority() { return priority; }
    public boolean isRead() { return read; }
    public Instant getCreatedAt() { return createdAt; }

    public void markAsRead() {
        this.read = true;
    }
}
