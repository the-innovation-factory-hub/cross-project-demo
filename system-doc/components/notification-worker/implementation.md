# notification-worker — Implementation

## Tech stack

| Concern | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2 (for config and lifecycle) |
| Notification client | `com.novacrm:notification-client:1.0.0` via `mavenLocal()` |
| Logging | SLF4J / Logback |
| Build | Gradle 8.5 |

## Package structure

```
com.novacrm.notifications.worker
├── NotificationWorkerApplication   (Spring Boot main)
├── event
│   ├── CrmEvent                    (sealed interface)
│   ├── LeadAssigned                (record)
│   └── DealStageChanged            (record)
├── handler
│   └── NotificationHandler         (event → notification logic)
├── simulator
│   └── EventSimulator              (in-memory event generation for demo)
└── config
    └── WorkerConfig                (Spring beans for notification client)
```

## Event processing flow

1. `EventSimulator` generates sample CRM events on startup (in-memory queue)
2. Events are dispatched to `NotificationHandler`
3. Handler determines the `NotificationType` from the event type:
   - `LeadAssigned` → `NEW_LEAD`
   - `DealStageChanged` → `DEAL_UPDATE`
4. Handler calls `NotificationPreferencesClient.getPreferences(userId)` to check if the type is disabled
5. If enabled: creates notification via `NotificationClient.createNotification(...)`
6. If disabled: logs info message and skips

## Configuration

- `novacrm.notification-api.base-url`: URL of the notification-api backend (default: `http://localhost:8080`)
- Server port: 8081 (to avoid conflict with notification-api)
