# notification-api — Description

## Role

The notification API is the central backend of the NovaCRM notification subsystem. It provides a REST API that allows other modules to create, query, and manage notifications for sales reps, as well as manage per-user notification preferences.

## Responsibilities

- Store and retrieve notifications per user
- Mark notifications as read
- Manage user notification preferences (which notification types are enabled/disabled)
- Enforce business rules (e.g., reject notification creation if the type is disabled for the user)

## Interfaces

### Produced

| Contract | Type | Description |
|---|---|---|
| `rest-api-notifications` | REST (sync) | CRUD operations on notifications and user preferences. Prefix: `/api/v1/` |

### Consumed

*None* — the notification-api is a leaf service with no external dependencies.
