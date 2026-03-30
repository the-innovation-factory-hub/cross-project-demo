# CLAUDE.md — notification-api

## What is this project?

Backend REST API for the NovaCRM notification subsystem. Manages notifications and user notification preferences.

## Architecture

**Hexagonal architecture** (ports & adapters):

- `domain/model/` — Entities: Notification, NotificationPreferences, NotificationType
- `domain/port/` — Interfaces: NotificationRepository, PreferencesRepository
- `domain/service/` — Business logic: NotificationService, PreferencesService
- `infrastructure/adapter/in/rest/` — REST controllers (inbound adapters)
- `infrastructure/adapter/out/jpa/` — JPA repositories (outbound adapters)
- `infrastructure/config/` — Spring bean configuration

**Rule**: Domain layer has no dependency on infrastructure. Services depend only on port interfaces.

## Tech stack

Java 21, Spring Boot 3.2, JPA/Hibernate, H2 embedded, SLF4J/Logback, Gradle

## Build & run

```bash
./gradlew build      # compile
./gradlew bootRun    # start on port 8080
```

H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:novacrm`)

## API endpoints

- `GET /api/v1/notifications?userId={uuid}`
- `POST /api/v1/notifications`
- `PUT /api/v1/notifications/{id}/read`
- `GET /api/v1/users/{userId}/preferences`
- `PUT /api/v1/users/{userId}/preferences`

## Cross-project context

This project is part of the NovaCRM notification subsystem. Use `claude --add-dir /path/to/system-doc` to access shared documentation, contracts, and the cross-project workflow plugin.
