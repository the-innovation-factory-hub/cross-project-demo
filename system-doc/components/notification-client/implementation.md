# notification-client — Implementation

## Tech stack

| Concern | Technology |
|---|---|
| Language | Java 17 |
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
│   └── NotificationClientException (inner RuntimeException subclass)
├── NotificationPreferencesClient   (HTTP calls for preferences)
├── NotificationClientConfig        (baseUrl configuration record)
└── model
    ├── Notification                (record — includes priority field)
    ├── NotificationPreferences     (record)
    ├── NotificationType            (enum: NEW_LEAD, DEAL_UPDATE, TASK_REMINDER, SYSTEM)
    ├── Priority                    (enum: HIGH, LOW)
    ├── CreateNotificationRequest   (record — priority is optional, omitted when null)
    └── UpdatePreferencesRequest    (record)
```

## Design notes

- No Spring dependency — this is a plain Java library usable in any context.
- `HttpClient` is created once and reused across calls.
- Jackson `ObjectMapper` is configured with `JavaTimeModule` for `Instant` support.
- All methods throw `NotificationClient.NotificationClientException` (a `RuntimeException` subclass) on HTTP errors (non-2xx responses) and I/O failures.
- `@JsonIgnoreProperties(ignoreUnknown = true)` on response records allows forward compatibility with new API fields.
- `@JsonInclude(NON_NULL)` on `CreateNotificationRequest` omits null fields (e.g., optional `priority`).

## Test coverage

Unit tests exist for model serialization/deserialization:

- `PriorityTest` — enum value count, JSON round-trip
- `NotificationTest` — deserialization with and without the `priority` field
- `CreateNotificationRequestTest` — serialization with priority, omission of null priority
