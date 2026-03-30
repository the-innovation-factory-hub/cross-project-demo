# Analysis: `notification-client` -- DEMO-002

## Metadata

| Field | Value |
|---|---|
| **Story** | DEMO-002 |
| **Component** | `notification-client` |
| **Iteration** | 1 |
| **Analyst** | @analyst subagent |
| **Date** | 2026-03-30 |
| **Status** | draft |

## Story context

NovaCRM notifications must support a priority level with two values: **HIGH** and **LOW**. This priority must be propagated from notification creation through the REST API, the client library, and the worker. A notification without an explicit priority defaults to **LOW**. The notification-client library must be updated so that consumers (notably notification-worker) can specify a priority when creating notifications, and so that the `Notification` model returned from the API includes the priority field.

## Impact assessment

### Changes required

- **New enum**: `Priority` model enum with values `HIGH` and `LOW`.
- **Modified record**: `Notification` -- add a `priority` field of type `Priority`.
- **Modified record**: `CreateNotificationRequest` -- add an optional `priority` field of type `Priority`.
- **No change to `NotificationClient` class itself** -- the `createNotification(CreateNotificationRequest)` method signature remains the same; the request record carries the new field automatically via Jackson serialization.

### No change needed

- `NotificationClient.java` -- method signatures unchanged. `createNotification(CreateNotificationRequest)` already serializes the full record to JSON; adding a field to the record is sufficient.
- `NotificationPreferencesClient.java` -- preferences are about notification types, not priority.
- `NotificationClientConfig.java` -- configuration is unrelated.
- `NotificationPreferences.java` -- not impacted.
- `UpdatePreferencesRequest.java` -- not impacted.
- `NotificationType.java` -- not impacted (priority is a separate concern from notification type).

## Acceptance criteria (component-specific)

1. **(AC#1)** The client model includes a `Priority` enum with exactly two values: `HIGH` and `LOW`.
2. **(AC#2)** The `Notification` record includes a `priority` field of type `Priority`. When deserializing a JSON response from the API, the priority is correctly populated.
3. **(AC#3)** The `CreateNotificationRequest` record includes an optional `priority` field of type `Priority`. When `priority` is null, Jackson omits it from the serialized JSON (or includes it as null), allowing the API to apply its default (`LOW`).
4. **(AC#4)** Existing code that constructs `CreateNotificationRequest` without a priority continues to work (backward compatibility via an additional constructor or factory method).
5. **(AC#5)** The library builds successfully and can be published to mavenLocal.

## Contracts

### Produced contracts (this component owns)

*None* -- notification-client does not own any contract.

### Consumed contracts (this component depends on)

#### `rest-api-notifications` -- expected changes (owned by notification-api)

The notification-api analysis proposes the following contract changes (version 1.0.0 -> 1.1.0):

**New schema -- `Priority` enum:**

```yaml
Priority:
  type: string
  enum:
    - HIGH
    - LOW
```

**Modified schema -- `Notification`:** Add required `priority` field:

```yaml
priority:
  $ref: '#/components/schemas/Priority'
```

Added to `required` list: `[id, userId, type, title, message, read, createdAt, priority]`.

**Modified schema -- `CreateNotificationRequest`:** Add optional `priority` field:

```yaml
priority:
  $ref: '#/components/schemas/Priority'
  description: "Optional. Defaults to LOW if omitted."
```

`priority` is NOT added to the `required` list of `CreateNotificationRequest`.

**Impact on client:** The client model records must match these schemas. The `Notification` record must include `priority` (always present in responses). The `CreateNotificationRequest` must support an optional `priority` field.

## Technical context

### Existing code to build on

- **`Notification.java`** (`src/main/java/com/novacrm/notifications/client/model/Notification.java`) -- Java record with 7 fields: `id`, `userId`, `type`, `title`, `message`, `read`, `createdAt`. Annotated with `@JsonIgnoreProperties(ignoreUnknown = true)`, which means adding the `priority` field is backward-compatible: if the API returns a response without `priority` (e.g., during a rolling deployment), deserialization will not fail.
- **`CreateNotificationRequest.java`** (`src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java`) -- Java record with 4 fields: `userId`, `type`, `title`, `message`. No Jackson annotations.
- **`NotificationType.java`** (`src/main/java/com/novacrm/notifications/client/model/NotificationType.java`) -- Simple enum. The new `Priority` enum follows the same pattern.
- **`NotificationClient.java`** (`src/main/java/com/novacrm/notifications/client/NotificationClient.java`) -- Uses Jackson `ObjectMapper` for serialization/deserialization. The `createNotification()` method serializes the full `CreateNotificationRequest` to JSON via `objectMapper.writeValueAsString(createRequest)`. No changes needed here.
- **No test directory exists** (`src/test/` is empty/absent). Tests will be new additions.

### Patterns to follow

- Model classes are Java records in `com.novacrm.notifications.client.model`.
- Enums are simple Java enums with uppercase constant names (see `NotificationType`).
- Records that represent API responses use `@JsonIgnoreProperties(ignoreUnknown = true)` for forward compatibility.
- Request records have no Jackson annotations (default serialization).
- No test framework is currently configured in `build.gradle`. Tests will require adding JUnit 5 and possibly a Jackson test dependency.

### Constraints

- **Backward compatibility**: The `CreateNotificationRequest` record currently has a 4-arg canonical constructor. Since Java records generate the constructor from their components, adding a 5th component (`priority`) will break all existing callers (notably in notification-worker). Callers must be updated to pass a `Priority` (or null) as the 5th argument. This is a **coordinated change** with notification-worker.
- **Jackson null handling**: By default, Jackson serializes null record fields as `"priority": null` in JSON. The API should accept this and treat it as the default (LOW). Alternatively, `@JsonInclude(JsonInclude.Include.NON_NULL)` can be added to the request record to omit the field entirely when null.
- **build.gradle uses Java 17 compatibility** (despite CLAUDE.md mentioning Java 21). The analysis follows the actual build.gradle configuration.

## Implementation tasks

- [ ] **Task 1** (AC#1) -- Create `Priority.java` enum in `com.novacrm.notifications.client.model` with values `HIGH` and `LOW`. File: `src/main/java/com/novacrm/notifications/client/model/Priority.java`. Follow the same pattern as `NotificationType.java`.
- [ ] **Task 2** (AC#2) -- Add `Priority priority` as the 8th component of the `Notification` record, between `read` and `createdAt` (or at the end). Keep the `@JsonIgnoreProperties(ignoreUnknown = true)` annotation. File: `src/main/java/com/novacrm/notifications/client/model/Notification.java`.
- [ ] **Task 3** (AC#3, AC#4) -- Add `Priority priority` as a 5th component of the `CreateNotificationRequest` record. Optionally annotate with `@JsonInclude(JsonInclude.Include.NON_NULL)` so that null priority is omitted from the JSON payload. Optionally add a convenience static factory method or secondary constructor that omits priority (setting it to null) for backward compatibility. File: `src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java`.
- [ ] **Task 4** (AC#5) -- Verify the project builds with `./gradlew build` and publishes with `./gradlew publishToMavenLocal`.
- [ ] **Task 5** -- Write unit tests (see next section).

## Tests to write

- **Unit -- `Priority` enum**: Verify the enum has exactly two values (`HIGH`, `LOW`). Verify Jackson serialization/deserialization round-trips correctly (e.g., `"HIGH"` deserializes to `Priority.HIGH`).
- **Unit -- `Notification` deserialization**: Test that a JSON string containing a `priority` field deserializes to a `Notification` record with the correct priority value. Test that a JSON string without a `priority` field still deserializes successfully (thanks to `@JsonIgnoreProperties(ignoreUnknown = true)`) with priority as null.
- **Unit -- `CreateNotificationRequest` serialization**: Test that a request with `Priority.HIGH` serializes to JSON containing `"priority":"HIGH"`. Test that a request with null priority either omits the field or serializes it as null (depending on the `@JsonInclude` decision).
- **Note**: Adding tests will require adding a `testImplementation` dependency on JUnit 5 (e.g., `org.junit.jupiter:junit-jupiter:5.10.1`) and potentially a test runtime for Jackson. Update `build.gradle` accordingly.

## References

- [Source: stories/DEMO-002/story.md]
- [Source: stories/DEMO-002/architecture.md]
- [Source: stories/DEMO-002/analyses/notification-api.md]
- [Source: contracts/rest-api-notifications/README.md]
- [Source: contracts/rest-api-notifications/openapi.yaml]
- [Source: components/notification-client/description.md]
- [Source: components/notification-client/implementation.md]
- [Source: src/main/java/com/novacrm/notifications/client/model/Notification.java]
- [Source: src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java]
- [Source: src/main/java/com/novacrm/notifications/client/model/NotificationType.java]
- [Source: src/main/java/com/novacrm/notifications/client/NotificationClient.java]
- [Source: build.gradle]

## Questions for architect / developer

1. **Null vs. omit for optional priority in CreateNotificationRequest**: Should the client use `@JsonInclude(JsonInclude.Include.NON_NULL)` on `CreateNotificationRequest` to omit null fields from the JSON payload, or should it send `"priority": null` and let the API handle it? The notification-api analysis says the service defaults null to LOW, so either approach works. Recommend `@JsonInclude(NON_NULL)` for cleaner payloads.
2. **Backward compatibility helper for CreateNotificationRequest**: Since adding a 5th record component breaks the existing 4-arg constructor, should the client provide a convenience factory method like `CreateNotificationRequest.withoutPriority(userId, type, title, message)` that sets priority to null? Or should all callers (notification-worker) simply be updated to pass the 5th argument? The latter is simpler and this is a coordinated cross-project change.
3. **Field ordering in Notification record**: Should `priority` be placed after `createdAt` (at the end) or between `read` and `createdAt` (logically grouped with notification metadata)? This affects the canonical constructor parameter order. Recommend placing it at the end to minimize diff noise.
4. **Java version discrepancy**: `build.gradle` targets Java 17 (`sourceCompatibility = JavaVersion.VERSION_17`) while documentation states Java 21. Should `build.gradle` be updated to Java 21 as part of this story, or is that out of scope?
