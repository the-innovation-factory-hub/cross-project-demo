# Analysis: `notification-api` -- DEMO-002

## Metadata

| Field | Value |
|---|---|
| **Story** | DEMO-002 |
| **Component** | `notification-api` |
| **Iteration** | 1 |
| **Analyst** | @analyst subagent |
| **Date** | 2026-03-30 |
| **Status** | draft |

## Story context

NovaCRM notifications must support a priority level. Two values are possible: **HIGH** and **LOW**. This priority must be propagated from notification creation through the REST API, the client library, and the worker. A notification without an explicit priority defaults to **LOW**. This story does not include priority-based sorting or additional priority values beyond HIGH/LOW.

## Impact assessment

### Changes required

- **New enum**: `Priority` domain model with values `HIGH` and `LOW`.
- **Modified entity**: `Notification` -- add a `priority` field (JPA column, constructor parameter, getter).
- **Modified DTO**: `CreateNotificationRequest` -- add optional `priority` field.
- **Modified service**: `NotificationService.create()` -- accept and propagate priority, default to `LOW` when absent.
- **Modified controller**: `NotificationController.createNotification()` -- pass priority from request to service.
- **Modified contract**: `rest-api-notifications` OpenAPI spec -- add `priority` to `Notification` schema, `CreateNotificationRequest` schema, and new `Priority` enum schema.

### No change needed

- `NotificationPreferences` / `PreferencesService` / `PreferencesController` -- preferences are about notification types, not priority.
- `NotificationRepository` / `PreferencesRepository` ports -- no new query methods needed.
- `NotificationJpaAdapter` / `PreferencesJpaAdapter` -- no adapter logic changes (JPA handles the new column automatically).
- `BeanConfig` -- no new beans or changed constructor signatures for wiring.

## Acceptance criteria (component-specific)

1. **(AC#1)** The domain model includes a `Priority` enum with exactly two values: `HIGH` and `LOW`.
2. **(AC#2)** The `Notification` entity has a `priority` field persisted as a `STRING` enum column, non-nullable.
3. **(AC#3)** `POST /api/v1/notifications` accepts an optional `priority` field in the request body. When omitted or null, the notification is created with priority `LOW`.
4. **(AC#4)** `GET /api/v1/notifications?userId={id}` returns notifications with the `priority` field included in the JSON response.
5. **(AC#5)** `PUT /api/v1/notifications/{id}/read` returns the notification with the `priority` field included in the JSON response.
6. **(AC#6)** The OpenAPI contract (`rest-api-notifications`) is updated to include the `Priority` enum schema and the `priority` field on both `Notification` and `CreateNotificationRequest`.

## Contracts

### Produced contracts (this component owns)

#### `rest-api-notifications` -- proposed changes

**New schema -- `Priority` enum:**

```yaml
Priority:
  type: string
  enum:
    - HIGH
    - LOW
```

**Modified schema -- `Notification`:** Add `priority` field (required):

```yaml
priority:
  $ref: '#/components/schemas/Priority'
```

Add `priority` to the `required` list: `[id, userId, type, title, message, read, createdAt, priority]`.

**Modified schema -- `CreateNotificationRequest`:** Add optional `priority` field:

```yaml
priority:
  $ref: '#/components/schemas/Priority'
  description: "Optional. Defaults to LOW if omitted."
```

Do NOT add `priority` to the `required` list of `CreateNotificationRequest` (it is optional, defaulting to LOW).

**Version bump:** 1.0.0 -> 1.1.0 (backward-compatible addition).

### Consumed contracts (this component depends on)

*None* -- `notification-api` is a leaf service with no external dependencies.

## Technical context

### Existing code to build on

- **`Notification.java`** (`domain/model/Notification.java`) -- Entity with JPA annotations. Has a 4-arg constructor `(UUID userId, NotificationType type, String title, String message)`. The new `priority` field follows the same pattern as `type` (an `@Enumerated(EnumType.STRING)` column). The constructor will gain a `Priority` parameter.
- **`NotificationType.java`** (`domain/model/NotificationType.java`) -- Simple enum. `Priority` will follow the same pattern in the same package.
- **`CreateNotificationRequest.java`** (`infrastructure/adapter/in/rest/dto/CreateNotificationRequest.java`) -- Java record with 4 fields. Add `Priority priority` as a 5th field.
- **`NotificationService.java`** (`domain/service/NotificationService.java`) -- `create(UUID, NotificationType, String, String)` method. Signature changes to include `Priority`.
- **`NotificationController.java`** (`infrastructure/adapter/in/rest/NotificationController.java`) -- `createNotification()` extracts fields from the DTO and delegates to service. Must pass `priority` (with null-defaulting logic).

### Patterns to follow

- Hexagonal architecture: domain model has no infrastructure dependency (except pragmatic JPA annotations on entities).
- Enums are stored as `EnumType.STRING` in JPA.
- DTOs are Java records in `infrastructure/adapter/in/rest/dto/`.
- Service methods are the only place for business logic (defaulting priority to LOW belongs here or in the controller mapping layer).
- No existing test directory was found -- tests will be new additions.

### Constraints

- JPA `ddl-auto: create-drop` means schema changes are automatic (no migration scripts needed for this demo).
- The `Notification` entity is serialized directly as JSON response (no separate response DTO). Adding a field to the entity automatically adds it to the JSON response.
- The `priority` column must be non-nullable in the database. The default-to-LOW logic must happen before persistence, not via a database default.

## Implementation tasks

- [ ] **Task 1** (AC#1) -- Create `Priority.java` enum in `com.novacrm.notifications.api.domain.model` with values `HIGH` and `LOW`. File: `src/main/java/com/novacrm/notifications/api/domain/model/Priority.java`.
- [ ] **Task 2** (AC#2) -- Add `priority` field to `Notification.java`: annotated with `@Enumerated(EnumType.STRING)` and `@Column(nullable = false)`. Add a getter `getPriority()`. Modify the constructor to accept a `Priority` parameter.
- [ ] **Task 3** (AC#3) -- Add `Priority priority` field to `CreateNotificationRequest` record.
- [ ] **Task 4** (AC#3) -- Update `NotificationService.create()` signature to accept a `Priority priority` parameter. Apply default: if priority is null, use `Priority.LOW`. Pass priority to the `Notification` constructor.
- [ ] **Task 5** (AC#3, AC#4, AC#5) -- Update `NotificationController.createNotification()` to extract `priority` from the request DTO and pass it to `notificationService.create()`.
- [ ] **Task 6** (AC#6) -- Update `contracts/rest-api-notifications/openapi.yaml` in system-doc: add `Priority` schema, add `priority` to `Notification` (required) and `CreateNotificationRequest` (optional), bump version to 1.1.0.
- [ ] **Task 7** -- Write unit and integration tests (see next section).

## Tests to write

- **Unit -- `NotificationService`**: Test that `create()` with `priority=null` produces a notification with `Priority.LOW`. Test that `create()` with `priority=HIGH` produces a notification with `Priority.HIGH`.
- **Unit -- `Notification` entity**: Test that constructing a `Notification` with a given priority stores it correctly.
- **Integration -- `NotificationController`**: Test `POST /api/v1/notifications` with explicit priority and without priority field. Verify the response body includes `priority`. Test `GET /api/v1/notifications?userId=...` returns notifications with `priority` field.
- **Contract**: Validate that the implemented API matches the updated OpenAPI spec (response schema includes `priority`).

## References

- [Source: stories/DEMO-002/story.md]
- [Source: stories/DEMO-002/architecture.md]
- [Source: contracts/rest-api-notifications/README.md]
- [Source: contracts/rest-api-notifications/openapi.yaml]
- [Source: components/notification-api/description.md]
- [Source: components/notification-api/implementation.md]
- [Source: src/main/java/com/novacrm/notifications/api/domain/model/Notification.java]
- [Source: src/main/java/com/novacrm/notifications/api/domain/model/NotificationType.java]
- [Source: src/main/java/com/novacrm/notifications/api/domain/service/NotificationService.java]
- [Source: src/main/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/NotificationController.java]
- [Source: src/main/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/dto/CreateNotificationRequest.java]
- [Source: src/main/java/com/novacrm/notifications/api/infrastructure/config/BeanConfig.java]

## Questions for architect / developer

1. **Default-to-LOW location**: Should the null-to-LOW defaulting happen in the controller (before calling the service) or in the service layer? The analysis assumes the service layer, as it is business logic. Confirm.
2. **Backward compatibility of Notification constructor**: Adding a 5th parameter to `Notification(UUID, NotificationType, String, String)` will break any existing callers. Since `notification-api` is the only direct user of this constructor, the impact is limited to `NotificationService.create()`. Confirm no other in-project callers exist.
3. **Contract update ownership**: Since `notification-api` owns the `rest-api-notifications` contract, the OpenAPI spec update should be done as part of this component's implementation. Should it be committed in the same PR or via a separate `/sync-docs` step?
