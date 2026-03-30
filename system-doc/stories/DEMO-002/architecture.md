# Architecture: DEMO-002

## Status

| Field | Value |
|---|---|
| **Current iteration** | 1 |
| **Status** | coherent |
| **Validated by** | <!-- Name or role --> |
| **Validated on** | <!-- Date --> |

## Contracts impacted

| Contract | Current version | Proposed changes |
|---|---|---|
| `rest-api-notifications` | 1.0.0 | Add `Priority` enum schema (HIGH, LOW). Add `priority` field to `Notification` (required) and `CreateNotificationRequest` (optional, defaults to LOW). Bump to 1.1.0. |
| `events-crm` | 1.0.0 | No changes. Priority is determined by the worker, not carried by events. |

## Proposed design

### Overview

This story adds a `priority` field (enum: `HIGH` / `LOW`) to the notification model across all three components of the notification subsystem. The change flows through the system as follows:

1. **notification-api** (contract owner): Adds a `Priority` enum to the domain model and a `priority` field to the `Notification` entity. The `POST /api/v1/notifications` endpoint accepts an optional `priority` in the request body; when omitted, the service layer defaults it to `LOW`. All response payloads (`GET`, `POST`, `PUT`) include the `priority` field. The OpenAPI contract is updated to version 1.1.0.

2. **notification-client** (library): Adds a matching `Priority` enum and updates the `Notification` response record and `CreateNotificationRequest` record to include the `priority` field. The `CreateNotificationRequest` record gains a 5th component (`Priority priority`), which is a breaking change to its constructor. The `NotificationClient` class itself requires no changes since it already serializes the full request record.

3. **notification-worker** (consumer): Updates its dependency on `notification-client` to the new version. Adds a `mapToPriority(CrmEvent)` method to `NotificationHandler` that maps event types to priority levels. Passes the determined priority as the 5th argument to `CreateNotificationRequest`.

The `events-crm` contract is unchanged. Priority originates as a business rule in the worker, not from the event producers. This is the correct design since priority is a notification-level concern, not an event-level one.

**Implementation order**: notification-api first (accepts the new field), then notification-client (publishes updated library to mavenLocal), then notification-worker (consumes the updated library).

### Sequence diagram

```mermaid
sequenceDiagram
    participant Sim as EventSimulator
    participant Handler as NotificationHandler<br/>(worker)
    participant Client as NotificationClient<br/>(client library)
    participant API as NotificationController<br/>(API)
    participant Service as NotificationService<br/>(API)
    participant DB as H2 Database

    Sim->>Handler: CrmEvent (LeadAssigned / DealStageChanged)
    Handler->>Handler: mapToPriority(event) -> HIGH or LOW
    Handler->>Handler: mapToNotificationType(event)
    Handler->>Handler: buildTitle(event), buildMessage(event)
    Handler->>Client: createNotification(CreateNotificationRequest<br/>{userId, type, title, message, priority})
    Client->>API: POST /api/v1/notifications<br/>{"userId":..., "type":..., "title":...,<br/>"message":..., "priority":"HIGH"}
    API->>Service: create(userId, type, title, message, priority)
    Service->>Service: if priority == null then priority = LOW
    Service->>DB: persist Notification(userId, type, title, message, priority)
    DB-->>Service: saved entity
    Service-->>API: Notification
    API-->>Client: 201 {"id":..., "priority":"HIGH", ...}
    Client-->>Handler: Notification object
    Handler->>Handler: log("Created notification {id} (priority={priority})")
```

### Contract changes (detailed)

#### `rest-api-notifications` (v1.0.0 -> v1.1.0)

**Owner**: notification-api

**1. New schema -- `Priority` enum**

```yaml
Priority:
  type: string
  enum:
    - HIGH
    - LOW
```

**2. Modified schema -- `Notification`**

Add `priority` field:

```yaml
priority:
  $ref: '#/components/schemas/Priority'
```

Add `priority` to the `required` list: `[id, userId, type, title, message, read, createdAt, priority]`.

**3. Modified schema -- `CreateNotificationRequest`**

Add optional `priority` field (NOT added to `required`):

```yaml
priority:
  $ref: '#/components/schemas/Priority'
  description: "Optional. Defaults to LOW if omitted."
```

**4. Version bump**: `info.version` from `1.0.0` to `1.1.0`.

This is a backward-compatible change (additive field on responses, optional field on requests).

#### `events-crm` (v1.0.0 -- no changes)

No modifications. Priority is not an event-level concern.

#### `notification-client` library (v1.0.0 -> v1.1.0)

Not a formal contract, but a library dependency. Changes:

- New `Priority` enum in `com.novacrm.notifications.client.model`
- `Notification` record: add `Priority priority` component
- `CreateNotificationRequest` record: add `Priority priority` component (5th, breaking constructor change)
- Version bump in `build.gradle`: `1.0.0` -> `1.1.0`

## Decision log

| Decision | Rationale | Decided by | Iteration |
|---|---|---|---|
| Priority defaults to LOW in the API service layer, not in the controller or database | This is business logic; the service layer is the canonical location per the hexagonal architecture pattern. All three analyses agree. | @architect | 1 |
| events-crm contract unchanged; worker determines priority | Priority is a notification-level concern. Events represent business facts, not notification metadata. The story AC#4 ("worker receives and processes priority") means the worker applies priority, not that events carry it. | @architect | 1 |
| notification-client version bumped to 1.1.0 | The library has a breaking constructor change (CreateNotificationRequest gains a 5th component). Semver would suggest 2.0.0 for a breaking change, but since the only consumer (notification-worker) is updated in the same story, 1.1.0 is acceptable for this coordinated change. | @architect | 1 |
| Null priority in JSON request is acceptable (no need for @JsonInclude) | The API service layer handles null -> LOW defaulting. Sending `"priority": null` or omitting the field both work. The simpler approach (no extra annotation) is preferred; the worker always sends an explicit priority anyway. | @architect | 1 |
| No backward-compatibility helper on CreateNotificationRequest | Since this is a coordinated cross-project change and notification-worker is the only caller, all callers will be updated simultaneously. A factory method adds complexity for no benefit. | @architect | 1 |

## Hints from developers

<!-- Hints provided between iterations to guide re-analysis. -->

## Open issues

### 1. Priority mapping for event types (requires developer confirmation)

**What**: The notification-worker analysis proposes `LeadAssigned -> HIGH` and `DealStageChanged -> LOW` as the priority mapping. This is a business rule not specified in the story acceptance criteria.

**Who**: notification-worker

**Options**:
- (A) Accept the proposed mapping (LeadAssigned=HIGH, DealStageChanged=LOW) -- intuitive since new leads require immediate attention.
- (B) Default both event types to LOW -- conservative, matches the story's default behavior.
- (C) Make the mapping configurable via application.yml -- more flexible but adds scope.

**Recommendation**: Option (A). It provides a meaningful demonstration of the priority feature and is the simplest to implement. The mapping can always be changed later.

### 2. Deployment ordering

**What**: The worker cannot compile until the updated notification-client (v1.1.0) is published to mavenLocal. The API should be deployed before the worker so that the `priority` field is accepted when the worker starts sending it.

**Who**: All three components.

**Resolution**: This is not a conflict but an implementation sequencing constraint. The recommended order is: (1) notification-api, (2) notification-client (build + publishToMavenLocal), (3) notification-worker. This is noted here for developer awareness. No action needed.

### 3. Java version discrepancy (minor, out of scope)

**What**: The notification-client analysis notes that `build.gradle` targets Java 17 while documentation mentions Java 21.

**Who**: notification-client, notification-worker.

**Resolution**: Out of scope for this story. Both components use Java 17 in practice. No action needed for DEMO-002.
