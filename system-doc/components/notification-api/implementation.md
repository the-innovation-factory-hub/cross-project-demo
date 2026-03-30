# notification-api — Implementation

## Tech stack

| Concern | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2 |
| Persistence | JPA / Hibernate, H2 embedded (demo) |
| Logging | SLF4J / Logback |
| Build | Gradle 8.5 |
| Architecture | Hexagonal (ports & adapters) |

## Hexagonal architecture

The backend follows a strict hexagonal architecture where the domain layer has no dependency on infrastructure.

### Domain layer (`domain/`)

- **`model/`** — Entities and value objects: `Notification`, `NotificationPreferences`, `NotificationType` enum, `Priority` enum (`HIGH`, `LOW`). JPA annotations are placed on domain entities as a pragmatic compromise for this demo.
- **`port/`** — Interfaces defining how the domain interacts with the outside world:
  - `NotificationRepository` — persistence port for notifications
  - `PreferencesRepository` — persistence port for preferences
- **`service/`** — Domain services containing business logic:
  - `NotificationService` — create, list, mark as read. Checks preferences before creating.
  - `PreferencesService` — get and update user preferences.

### Infrastructure layer (`infrastructure/`)

- **`adapter/in/rest/`** — Inbound adapters (REST controllers):
  - `NotificationController` — endpoints for `/api/v1/notifications`
  - `PreferencesController` — endpoints for `/api/v1/users/{userId}/preferences`
  - `dto/` — Request DTOs (`CreateNotificationRequest`, `UpdatePreferencesRequest`)
- **`adapter/out/jpa/`** — Outbound adapters (JPA persistence):
  - `NotificationJpaRepository` — Spring Data JPA interface
  - `NotificationJpaAdapter` — implements domain `NotificationRepository` port
  - `PreferencesJpaRepository` — Spring Data JPA interface
  - `PreferencesJpaAdapter` — implements domain `PreferencesRepository` port
- **`config/`** — Spring configuration:
  - `BeanConfig` — wires domain services with infrastructure adapters

## Package structure

```
com.novacrm.notifications.api
├── NotificationApiApplication
├── domain
│   ├── model     (Notification, NotificationPreferences, NotificationType, Priority)
│   ├── port      (NotificationRepository, PreferencesRepository)
│   └── service   (NotificationService, PreferencesService)
└── infrastructure
    ├── adapter
    │   ├── in.rest       (controllers, DTOs)
    │   └── out.jpa       (JPA repos, adapters)
    └── config            (BeanConfig)
```

## Configuration

- H2 in-memory database (`jdbc:h2:mem:novacrm`), console enabled at `/h2-console`
- JPA: `ddl-auto: create-drop` (schema recreated on each restart)
- Server port: 8080
