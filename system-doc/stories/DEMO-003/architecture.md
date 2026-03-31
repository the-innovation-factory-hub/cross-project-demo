# Architecture: DEMO-003

## Status

| Field | Value |
|---|---|
| **Current iteration** | 1 |
| **Status** | coherent |
| **Analyses processed** | 2 (notification-api, notification-client) |
| **Validated by** | <!-- Name or role --> |
| **Validated on** | <!-- Date --> |

## Contracts impacted

| Contract | Current version | Proposed version | Proposed changes |
|---|---|---|---|
| `rest-api-notifications` | 1.1.0 | 1.2.0 | Add required `content` field (string, maxLength 255) to `Notification` and `CreateNotificationRequest` schemas |
| `events-crm` | -- | -- | No changes required |

## Proposed design

### Overview

DEMO-003 adds a mandatory textual `content` field to the Notification entity across the notification subsystem. The change is straightforward and purely additive to the data model -- no new endpoints, no changes to existing endpoint paths or methods, and no changes to authentication or communication patterns.

The `notification-api` (contract producer) adds the `content` field to its domain model, REST DTOs, validation logic, and OpenAPI contract. The `notification-client` (contract consumer) mirrors the change in its model records so that callers can provide and receive the `content` field through the client library.

Both components agree on the contract change: a new required `content` field of type `string` with `maxLength: 255`, added to both the `Notification` response schema and the `CreateNotificationRequest` request schema. The contract version bumps from 1.1.0 to 1.2.0.

Key decisions from developer hints on the analyses:
- `content` is a **separate field** alongside the existing `message` field (not a replacement).
- Validation uses **domain-level validation** in the service layer, complemented by Jakarta Bean Validation on the DTO.
- No backward compatibility concerns -- both components deploy together.

### Sequence diagram

```mermaid
sequenceDiagram
    participant Caller as Caller (e.g. notification-worker)
    participant Client as notification-client
    participant API as notification-api

    Note over Caller,API: Create notification with content

    Caller->>Client: createNotification(CreateNotificationRequest{..., content})
    Client->>API: POST /api/v1/notifications<br/>{"userId", "type", "title", "message", "content", "priority"}
    API->>API: Validate content (non-null, non-blank, max 255 chars)
    alt Validation fails
        API-->>Client: 400 Bad Request (ProblemDetail)
        Client-->>Caller: Exception
    else Validation passes
        API->>API: Check user preferences, persist notification
        API-->>Client: 201 Created (Notification{..., content})
        Client-->>Caller: Notification record with content
    end

    Note over Caller,API: List notifications

    Caller->>Client: getNotifications(userId)
    Client->>API: GET /api/v1/notifications?userId={id}
    API-->>Client: 200 OK (Notification[]{..., content})
    Client-->>Caller: List<Notification> with content field
```

### Contract changes (detailed)

#### `rest-api-notifications` (version 1.1.0 -> 1.2.0)

**1. `Notification` schema -- add `content` property:**

```yaml
# Add to properties (after 'message'):
content:
  type: string
  maxLength: 255

# Update required list:
required:
  - id
  - userId
  - type
  - title
  - message
  - content
  - priority
  - read
  - createdAt
```

**2. `CreateNotificationRequest` schema -- add `content` property:**

```yaml
# Add to properties (after 'message'):
content:
  type: string
  maxLength: 255

# Update required list:
required:
  - userId
  - type
  - title
  - message
  - content
```

**3. Version bump:**

```yaml
info:
  version: 1.2.0
```

**No changes to:** endpoint paths, HTTP methods, `NotificationPreferences`, `NotificationType`, `Priority`, `UpdatePreferencesRequest`, `ProblemDetail` schemas.

## Decision log

| # | Decision | Rationale | Decided by | Iteration |
|---|---|---|---|---|
| 1 | `content` is a new field alongside `message`, not a replacement | Developer confirmed on notification-api analysis Q#2. Different semantic purpose. | Developer (hint) | 1 |
| 2 | Domain-level validation in service layer + Jakarta Bean Validation on DTO | Consistent with hexagonal architecture pattern; defense in depth. Developer confirmed on notification-api analysis Q#3. | Developer (hint) | 1 |
| 3 | No backward compatibility handling needed | Developer confirmed on notification-client analysis Q#3 that both components deploy together. | Developer (hint) | 1 |
| 4 | `events-crm` contract is not impacted | The story only adds a field to the notification data model. Event schemas are unrelated. | Architect | 1 |
| 5 | Client library version bump to signal breaking change | Developer confirmed on notification-client analysis Q#1. Adding `content` to records changes canonical constructor signatures. | Developer (hint) | 1 |

## Hints from developers

Hints recorded from analysis question responses:

- **notification-api Q#1**: "Only text" -- confirmed `content` is a text body field, not a content-type enum.
- **notification-api Q#2**: "Separate field, other purpose" -- `content` is distinct from `message`.
- **notification-api Q#3**: "Yes" -- use both domain validation and bean validation.
- **notification-api Q#4**: "OK" -- cross-component impact acknowledged.
- **notification-client Q#1**: "YES" -- coordinate a version bump of the client library.
- **notification-client Q#2**: "two records" -- place `content` appropriately in both records.
- **notification-client Q#3**: "No need backward" -- no backward compatibility handling needed.

## Open issues

| # | Issue | Components | Impact | Recommendation |
|---|---|---|---|---|
| 1 | `notification-worker` was not analyzed for DEMO-003 | notification-worker | The worker constructs `CreateNotificationRequest` and will break when `content` becomes required. It must be updated to provide a `content` value when creating notifications. | Either (a) run `/analyze DEMO-003` for notification-worker to produce a formal analysis, or (b) acknowledge the change is trivial (add a content parameter to worker's notification creation calls) and handle it during implementation without a formal analysis. |
