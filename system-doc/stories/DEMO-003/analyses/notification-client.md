# Analysis: `notification-client` -- DEMO-003

## Metadata

| Field | Value |
|---|---|
| **Story** | DEMO-003 |
| **Component** | `notification-client` |
| **Iteration** | 1 |
| **Analyst** | @analyst subagent |
| **Date** | 2026-03-31 |
| **Status** | draft |

## Story context

DEMO-003 adds a mandatory textual `content` field to notifications. The content is a String, required on creation, and limited to 255 characters. This is a new field alongside the existing `title` and `message` fields. As a consumer of the `rest-api-notifications` contract, the notification-client library must update its model records to include this new field so that callers (e.g., notification-worker) can create notifications with content and receive it in responses.

## Impact assessment

### Changes required

- **`Notification` record**: Add a `content` field (String) to match the updated API response schema.
- **`CreateNotificationRequest` record**: Add a `content` field (String, required) to match the updated request schema.
- **Existing tests**: Update `NotificationTest` and `CreateNotificationRequestTest` to include the `content` field in test data.
- **New tests**: Add tests verifying serialization/deserialization of the `content` field.

### No change needed

- **`NotificationClient`**: No method signature changes needed. `createNotification(CreateNotificationRequest)` already accepts the request record; the record itself changes but the client method does not.
- **`NotificationPreferencesClient`**: Not impacted -- preferences are unrelated to notification content.
- **`NotificationClientConfig`**: Not impacted.
- **`NotificationType` enum**: Not impacted.
- **`Priority` enum**: Not impacted.
- **`UpdatePreferencesRequest`**: Not impacted.
- **`NotificationPreferences`**: Not impacted.

## Acceptance criteria (component-specific)

1. **(AC#1)** The `Notification` record includes a `content` field of type `String` that is correctly deserialized from the API JSON response.
2. **(AC#2)** The `CreateNotificationRequest` record includes a `content` field of type `String` that is serialized into the JSON request body.
3. **(AC#3)** The `content` field in `CreateNotificationRequest` is always serialized (it is required by the API), even when other optional fields like `priority` are omitted.
4. **(AC#4)** Existing deserialization of `Notification` remains backward-compatible: JSON responses without a `content` field do not cause deserialization failures (thanks to `@JsonIgnoreProperties(ignoreUnknown = true)`, but also the record should handle a missing `content` gracefully by defaulting to `null`).
5. **(AC#5)** Unit tests verify serialization of `content` in `CreateNotificationRequest` and deserialization of `content` in `Notification`.

## Contracts

### Produced contracts (this component owns)

*None* -- `notification-client` does not produce any contract.

### Consumed contracts (this component depends on)

#### `rest-api-notifications` -- changes relevant to this component

**Current contract version**: 1.1.0 (to be bumped to 1.2.0 by `notification-api`)

The `notification-api` analysis (iteration 1) proposes the following contract changes that impact this component:

1. **`Notification` schema** -- new required field:
   ```yaml
   content:
     type: string
     maxLength: 255
   ```
   Added to `required`: `[id, userId, type, title, message, content, priority, read, createdAt]`

2. **`CreateNotificationRequest` schema** -- new required field:
   ```yaml
   content:
     type: string
     maxLength: 255
   ```
   Added to `required`: `[userId, type, title, message, content]`

3. **No changes to**: `NotificationPreferences`, `NotificationType`, `Priority`, `UpdatePreferencesRequest`, `ProblemDetail` schemas. No changes to endpoint paths or HTTP methods.

**Note on `priority`**: The `priority` field in `CreateNotificationRequest` remains optional in the contract (not in `required` list). The existing `@JsonInclude(NON_NULL)` annotation handles this correctly.

## Technical context

### Existing code to build on

- **`Notification.java`** (`src/main/java/com/novacrm/notifications/client/model/Notification.java`): Java record with components `(UUID id, UUID userId, NotificationType type, String title, String message, boolean read, Instant createdAt, Priority priority)`. Uses `@JsonIgnoreProperties(ignoreUnknown = true)` which provides forward compatibility. Add `String content` as a new record component.

- **`CreateNotificationRequest.java`** (`src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java`): Java record with components `(UUID userId, NotificationType type, String title, String message, Priority priority)`. Uses `@JsonInclude(JsonInclude.Include.NON_NULL)` to omit null fields (used for optional `priority`). Add `String content` as a new record component. Since `content` is required, it should never be null in practice, but the `NON_NULL` annotation will not cause issues (non-null values are always included).

- **`NotificationClient.java`** (`src/main/java/com/novacrm/notifications/client/NotificationClient.java`): The `createNotification(CreateNotificationRequest)` method serializes the request to JSON and sends it. No changes needed to this class -- the record change is transparent to Jackson serialization.

### Patterns to follow

- **Record component ordering**: Existing records place fields in the order they appear in the API schema. The `content` field should be placed after `message` (matching the logical grouping in the OpenAPI schema: `userId, type, title, message, content, priority`).
- **Test patterns**: Tests use JUnit 5 with `ObjectMapper` to verify JSON serialization/deserialization. Use `assertTrue(json.contains(...))` for serialization checks and `assertEquals(...)` for deserialization checks. Text blocks (triple-quoted strings) are used for JSON literals.
- **No client-side validation**: The client library does not validate field values (no null checks, no length checks on `content`). Validation is the server's responsibility. The client simply serializes and sends.

### Constraints

- Java source compatibility is set to 17 in `build.gradle`.
- No Spring dependency -- plain Java library.
- Jackson 2.16 for JSON handling.
- **Breaking change for callers**: Adding `content` as a record component changes the canonical constructor signature. All callers (notably `notification-worker`) that construct `CreateNotificationRequest` will need to be updated to pass a `content` argument. This is expected and aligned with the notification-api analysis (see Question #1).

## Implementation tasks

- [ ] **Task 1** (AC#1, AC#4) -- Add `content` field to `Notification` record. Insert `String content` after the `message` component. The updated record signature becomes: `(UUID id, UUID userId, NotificationType type, String title, String message, String content, boolean read, Instant createdAt, Priority priority)`.
  - File: `src/main/java/com/novacrm/notifications/client/model/Notification.java`

- [ ] **Task 2** (AC#2, AC#3) -- Add `content` field to `CreateNotificationRequest` record. Insert `String content` after the `message` component. The updated record signature becomes: `(UUID userId, NotificationType type, String title, String message, String content, Priority priority)`.
  - File: `src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java`

- [ ] **Task 3** (AC#5) -- Update `NotificationTest`: add `content` field to both JSON test fixtures and add a dedicated test `shouldDeserializeContentField` verifying the `content` value is correctly read.
  - File: `src/test/java/com/novacrm/notifications/client/model/NotificationTest.java`

- [ ] **Task 4** (AC#5) -- Update `CreateNotificationRequestTest`: update existing test constructor calls to include `content`, add a test `shouldSerializeContentField` verifying `content` appears in the serialized JSON.
  - File: `src/test/java/com/novacrm/notifications/client/model/CreateNotificationRequestTest.java`

## Tests to write

- **Unit (`NotificationTest.java`)**:
  - `shouldDeserializeWithContent` -- JSON with `content` field deserializes correctly into the record.
  - `shouldDeserializeWithoutContentField` -- JSON without `content` field still deserializes (backward compatibility via `@JsonIgnoreProperties`), with `content` being `null`.
  - Update existing tests to include `content` in JSON fixtures.

- **Unit (`CreateNotificationRequestTest.java`)**:
  - `shouldSerializeWithContent` -- verify `"content":"..."` appears in serialized JSON.
  - `shouldSerializeContentEvenWhenPriorityIsNull` -- verify content is present and priority is absent when priority is null.
  - Update existing test constructor calls to pass a `content` argument.

## References

- [Source: stories/DEMO-003/story.md]
- [Source: stories/DEMO-003/architecture.md]
- [Source: stories/DEMO-003/analyses/notification-api.md]
- [Source: contracts/rest-api-notifications/openapi.yaml]
- [Source: components/notification-client/description.md]
- [Source: components/notification-client/implementation.md]
- [Source: system/overview.md]
- [Source: system/dependencies.md]
- [Source: notification-client/src/main/java/com/novacrm/notifications/client/model/Notification.java]
- [Source: notification-client/src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java]
- [Source: notification-client/src/main/java/com/novacrm/notifications/client/NotificationClient.java]
- [Source: notification-client/src/test/java/com/novacrm/notifications/client/model/NotificationTest.java]
- [Source: notification-client/src/test/java/com/novacrm/notifications/client/model/CreateNotificationRequestTest.java]

## Questions for architect / developer

1. **Record component ordering and caller breakage**: Adding `content` to the `CreateNotificationRequest` record changes its canonical constructor. The `notification-worker` component (and any other caller) must be updated simultaneously. Should the implementation coordinate a version bump of the client library (e.g., 1.0.0 to 1.1.0) to signal this breaking change?
YES
2. **Placement of `content` in `Notification` record**: This analysis proposes placing `content` after `message` for logical grouping. However, the exact position in a record affects the canonical constructor parameter order. Should we match the OpenAPI schema field ordering exactly, or is the proposed order acceptable?
two records
3. **Backward compatibility during rollout**: If the client library is updated before the API is deployed, `content` will be `null` in deserialized `Notification` responses (since the old API does not return it). The `@JsonIgnoreProperties(ignoreUnknown = true)` annotation handles unknown fields from the API, but a missing expected field in the JSON will result in `null` in the record. Is this acceptable for the transition period, or should the rollout be coordinated (API first, then client)?
No need backward