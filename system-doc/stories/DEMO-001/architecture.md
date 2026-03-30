# DEMO-001 — Architecture

## Status

**draft**

## Contracts impacted

| Contract | Impact | Description |
|---|---|---|
| `rest-api-notifications` | Implementation change | POST `/api/v1/notifications` must check preferences and return 422 if type is disabled. No contract schema change needed — the 422 response is already defined in the OpenAPI spec. |
| `events-crm` | No change | Events remain unchanged. The worker's handling logic changes, not the event contract. |

## Proposed design

### notification-api

`NotificationService.create()` must:
1. Look up `NotificationPreferences` for the target `userId`
2. If preferences exist and `disabledTypes` contains the notification's `type`, throw a domain exception
3. The controller catches this exception and returns HTTP 422 with a ProblemDetail body

### notification-client

`NotificationPreferencesClient` exposes:
- `getPreferences(UUID userId)` → `NotificationPreferences`
- `updatePreferences(UUID userId, UpdatePreferencesRequest request)` → `NotificationPreferences`

These methods are HTTP wrappers around the existing preference endpoints.

### notification-worker

`NotificationHandler.handle(CrmEvent)` must:
1. Determine the `NotificationType` from the event type
2. Call `preferencesClient.getPreferences(event.userId())`
3. If the type is in `disabledTypes`, log info and skip
4. Otherwise, call `notificationClient.createNotification(...)`

## Decision log

*(empty — no decisions taken yet)*

## Open issues

- Should the worker rely on the backend's 422 rejection as the sole check, or do a pre-check via getPreferences? → **Recommendation**: pre-check to avoid unnecessary network round-trips and log clearly at the worker level.
