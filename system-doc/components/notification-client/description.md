# notification-client — Description

## Role

The notification client is a Java library used by other NovaCRM modules (pipeline, contacts, reporting) to interact with the notification service. It wraps the REST API into simple Java method calls, handling HTTP communication and JSON serialization transparently.

## Responsibilities

- Provide a type-safe Java API to create, list, and manage notifications
- Provide methods to read and update user notification preferences
- Handle HTTP communication with the notification-api backend
- Serialize/deserialize JSON using Jackson

## Interfaces

### Produced

| Interface | Type | Description |
|---|---|---|
| `NotificationClient` | Java class | Methods: `getNotifications(userId)`, `createNotification(request)`, `markAsRead(notificationId)` |
| `NotificationPreferencesClient` | Java class | Methods: `getPreferences(userId)`, `updatePreferences(userId, preferences)` |
| Model records | Java records/enums | `Notification`, `NotificationPreferences`, `NotificationType`, `Priority`, `CreateNotificationRequest`, `UpdatePreferencesRequest` |

### Consumed

| Contract | Type | Description |
|---|---|---|
| `rest-api-notifications` | REST (sync) | All HTTP calls target the notification-api backend |
