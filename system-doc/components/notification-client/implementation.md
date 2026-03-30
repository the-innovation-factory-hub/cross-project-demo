# notification-client — Implementation

## Tech stack

| Concern | Technology |
|---|---|
| Language | Java 21 |
| HTTP client | `java.net.http.HttpClient` (standard library) |
| JSON | Jackson 2.16 (`jackson-databind`, `jackson-datatype-jsr310`) |
| Logging | SLF4J API |
| Build | Gradle 8.5 with `java-library` + `maven-publish` plugins |

## Maven coordinates

```
group: com.novacrm
artifact: notification-client
version: 1.0.0
```

Published to `mavenLocal()` via `./gradlew publishToMavenLocal`. Consumers add:

```groovy
repositories { mavenLocal() }
dependencies { implementation 'com.novacrm:notification-client:1.0.0' }
```

## Package structure

```
com.novacrm.notifications.client
├── NotificationClient              (HTTP calls for notifications)
├── NotificationPreferencesClient   (HTTP calls for preferences)
├── NotificationClientConfig        (baseUrl configuration)
└── model
    ├── Notification                (record)
    ├── NotificationPreferences     (record)
    ├── NotificationType            (enum)
    └── CreateNotificationRequest   (record)
```

## Design notes

- No Spring dependency — this is a plain Java library usable in any context.
- `HttpClient` is created once and reused across calls.
- Jackson `ObjectMapper` is configured with `JavaTimeModule` for `Instant` support.
- All methods throw `RuntimeException` subclasses on HTTP errors (non-2xx responses).
