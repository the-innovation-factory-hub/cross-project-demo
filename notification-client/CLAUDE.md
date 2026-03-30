# CLAUDE.md — notification-client

## What is this project?

Java HTTP client library for the NovaCRM notification API. Used by other NovaCRM modules (pipeline, contacts, worker) to interact with the notification service without dealing with HTTP/JSON directly.

## Tech stack

Java 21, java.net.http.HttpClient, Jackson 2.16, SLF4J, Gradle

## Build & publish

```bash
./gradlew build                  # compile
./gradlew publishToMavenLocal    # publish to ~/.m2/repository
```

Consumers add:
```groovy
repositories { mavenLocal() }
dependencies { implementation 'com.novacrm:notification-client:1.0.0' }
```

## Public API

- `NotificationClient` — getNotifications, createNotification, markAsRead
- `NotificationPreferencesClient` — getPreferences, updatePreferences
- `NotificationClientConfig` — baseUrl configuration
- Model records in `model/` — Notification, NotificationPreferences, NotificationType, CreateNotificationRequest

## Cross-project context

This project is part of the NovaCRM notification subsystem. Use `claude --add-dir /path/to/system-doc` to access shared documentation, contracts, and the cross-project workflow plugin.
