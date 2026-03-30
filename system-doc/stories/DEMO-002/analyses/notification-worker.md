# Analysis: `notification-worker` -- DEMO-002

## Metadata

| Field | Value |
|---|---|
| **Story** | DEMO-002 |
| **Component** | `notification-worker` |
| **Iteration** | 1 |
| **Analyst** | @analyst subagent |
| **Date** | 2026-03-30 |
| **Status** | draft |

## Story context

NovaCRM notifications must support a priority level with two values: **HIGH** and **LOW**. This priority must propagate from notification creation through the REST API, the client library, and the worker. The notification-worker must determine the appropriate priority for each CRM event it processes and pass it to the notification-client when creating notifications. A notification without an explicit priority defaults to **LOW**.

## Impact assessment

### Changes required

- **Modified handler**: `NotificationHandler` -- determine priority based on event type and pass it to `CreateNotificationRequest` when calling `notificationClient.createNotification()`.
- **Modified simulator** (optional): `EventSimulator` -- no structural change needed, but may want to simulate events that produce different priorities for demo purposes.
- **Dependency update**: `build.gradle` -- update `notification-client` version from `1.0.0` to the new version that includes the `Priority` enum and the updated `CreateNotificationRequest` record.

### No change needed

- `CrmEvent.java` -- the sealed interface does not need a priority field. Priority is determined by the worker's business logic, not carried by the event.
- `LeadAssigned.java` -- event record unchanged.
- `DealStageChanged.java` -- event record unchanged.
- `WorkerConfig.java` -- Spring bean configuration is unchanged.
- `NotificationWorkerApplication.java` -- main class unchanged.

## Acceptance criteria (component-specific)

1. **(AC#1)** The `NotificationHandler` determines a priority for each CRM event type: `LeadAssigned` maps to `HIGH` priority, `DealStageChanged` maps to `LOW` priority.
2. **(AC#2)** The `NotificationHandler` passes the determined priority to `CreateNotificationRequest` when calling `notificationClient.createNotification()`.
3. **(AC#3)** The worker compiles and runs successfully against the updated `notification-client` library that includes the `Priority` enum and the updated `CreateNotificationRequest` (5-arg constructor).
4. **(AC#4)** Log messages include the priority level for traceability.

## Contracts

### Produced contracts (this component owns)

*None* -- the notification-worker does not own any contract.

### Consumed contracts (this component depends on)

#### `events-crm` -- no changes needed

The CRM events contract remains unchanged. Events do not carry priority information. The priority is a business rule applied by the worker when mapping events to notifications.

Current event schemas (from `contracts/events-crm/schema.json`):

- **LeadAssigned**: fields `eventType`, `leadId`, `userId`, `leadName`, `source`
- **DealStageChanged**: fields `eventType`, `dealId`, `userId`, `dealName`, `fromStage`, `toStage`, `amount`

#### `notification-client` library -- breaking change to `CreateNotificationRequest`

The notification-client analysis (iteration 1) proposes adding `Priority priority` as a 5th component to the `CreateNotificationRequest` record. This is a **breaking change** to the constructor:

**Before:**
```java
new CreateNotificationRequest(userId, type, title, message)
```

**After:**
```java
import com.novacrm.notifications.client.model.Priority;
new CreateNotificationRequest(userId, type, title, message, priority)
```

The `Priority` enum is defined in `com.novacrm.notifications.client.model.Priority` with values `HIGH` and `LOW`.

The `Notification` response record will also include a `priority` field, so `notification.id()` and other accessors remain valid. No impact on how the worker uses the response.

## Technical context

### Existing code to build on

- **`NotificationHandler.java`** (`src/main/java/com/novacrm/notifications/worker/handler/NotificationHandler.java`) -- This is the primary file to modify. The `handle(CrmEvent)` method currently constructs a `CreateNotificationRequest` with 4 arguments (line 47). A new `mapToPriority(CrmEvent)` method must be added, following the same pattern as the existing `mapToNotificationType(CrmEvent)` method (lines 54-60).

  Current notification creation call (line 46-47):
  ```java
  var notification = notificationClient.createNotification(
          new CreateNotificationRequest(userId, type, title, message));
  ```

- **`EventSimulator.java`** (`src/main/java/com/novacrm/notifications/worker/simulator/EventSimulator.java`) -- Generates demo events. No changes strictly needed, but the simulator's output will now include notifications with different priorities depending on the event type.

- **`build.gradle`** -- Currently depends on `com.novacrm:notification-client:1.0.0`. Must be updated to the new version once the client is published.

### Patterns to follow

- Event-to-notification mapping uses `instanceof` pattern matching (see `mapToNotificationType`, `buildTitle`, `buildMessage` methods in `NotificationHandler`).
- The new `mapToPriority` method should follow the same pattern: `if (event instanceof LeadAssigned) return Priority.HIGH; else if (event instanceof DealStageChanged) return Priority.LOW;`.
- Logging uses SLF4J with parameterized messages (see existing log statements).

### Constraints

- **Coordinated change with notification-client**: The worker cannot compile until the updated notification-client is published to mavenLocal. The client must be built and published first.
- **Priority assignment is a business rule**: The story says the worker "receives and processes" the priority, but CRM events do not carry priority. The worker must define the mapping. The proposed mapping (LeadAssigned=HIGH, DealStageChanged=LOW) is a reasonable default but should be confirmed.
- **build.gradle targets Java 17** (`sourceCompatibility = JavaVersion.VERSION_17`), consistent with the notification-client. No change needed for this story.

## Implementation tasks

- [ ] **Task 1** (AC#3) -- Update `build.gradle` to depend on the new version of `notification-client` that includes the `Priority` enum. File: `build.gradle`. Change `implementation 'com.novacrm:notification-client:1.0.0'` to the new version (TBD, likely `1.1.0` or `1.0.0` if the client keeps the same version and is rebuilt).

- [ ] **Task 2** (AC#1, AC#2) -- Add a `mapToPriority(CrmEvent)` method to `NotificationHandler.java` that returns `Priority.HIGH` for `LeadAssigned` events and `Priority.LOW` for `DealStageChanged` events. Follow the same `instanceof` pattern as `mapToNotificationType()`. Add the import for `com.novacrm.notifications.client.model.Priority`. File: `src/main/java/com/novacrm/notifications/worker/handler/NotificationHandler.java`.

- [ ] **Task 3** (AC#2) -- Update the `handle(CrmEvent)` method in `NotificationHandler.java` to call `mapToPriority(event)` and pass the result as the 5th argument to `new CreateNotificationRequest(userId, type, title, message, priority)`. File: `src/main/java/com/novacrm/notifications/worker/handler/NotificationHandler.java`.

- [ ] **Task 4** (AC#4) -- Update the log message on line 48 to include the priority value: `"Created notification {} (priority={}) for user {} from event {}"`. File: `src/main/java/com/novacrm/notifications/worker/handler/NotificationHandler.java`.

- [ ] **Task 5** (AC#3) -- Verify the project compiles and runs: `./gradlew build` and `./gradlew bootRun` (with notification-api running). Confirm notifications are created with the correct priority.

- [ ] **Task 6** -- Write unit tests (see next section).

## Tests to write

- **Unit -- `NotificationHandler.mapToPriority`**: Test that `LeadAssigned` events map to `Priority.HIGH` and `DealStageChanged` events map to `Priority.LOW`.
- **Unit -- `NotificationHandler.handle` with priority**: Mock `NotificationClient` and `NotificationPreferencesClient`. Verify that when handling a `LeadAssigned` event, `createNotification` is called with a `CreateNotificationRequest` whose priority is `HIGH`. Similarly for `DealStageChanged` with `LOW`.
- **Integration**: Run the full `EventSimulator` flow and verify (via logs or mock verification) that the two `LeadAssigned` events produce HIGH priority notifications and the two `DealStageChanged` events produce LOW priority notifications.
- **Note**: No test framework is currently configured in `build.gradle`. Adding tests requires adding `testImplementation 'org.springframework.boot:spring-boot-starter-test'` (which brings JUnit 5 and Mockito).

## References

- [Source: stories/DEMO-002/story.md]
- [Source: stories/DEMO-002/architecture.md]
- [Source: stories/DEMO-002/analyses/notification-client.md]
- [Source: stories/DEMO-002/analyses/notification-api.md]
- [Source: contracts/events-crm/README.md]
- [Source: contracts/events-crm/schema.json]
- [Source: contracts/rest-api-notifications/README.md]
- [Source: components/notification-worker/description.md]
- [Source: components/notification-worker/implementation.md]
- [Source: src/main/java/com/novacrm/notifications/worker/handler/NotificationHandler.java]
- [Source: src/main/java/com/novacrm/notifications/worker/event/CrmEvent.java]
- [Source: src/main/java/com/novacrm/notifications/worker/event/LeadAssigned.java]
- [Source: src/main/java/com/novacrm/notifications/worker/event/DealStageChanged.java]
- [Source: src/main/java/com/novacrm/notifications/worker/simulator/EventSimulator.java]
- [Source: src/main/java/com/novacrm/notifications/worker/config/WorkerConfig.java]
- [Source: build.gradle]

## Questions for architect / developer

1. **Priority mapping for event types**: The analysis proposes `LeadAssigned` -> `HIGH` and `DealStageChanged` -> `LOW` as the default priority mapping. This is a business rule not specified in the story. Should both default to `LOW` instead, or is the proposed mapping correct? Alternatively, should the priority be configurable (e.g., via application.yml)?
2. **notification-client version**: The notification-client analysis does not specify whether the version will be bumped (from `1.0.0` to `1.1.0`) or kept at `1.0.0` with a rebuild. The worker's `build.gradle` needs to reference the correct version. What version should be used?
3. **Events carrying priority**: The current design has the worker determine priority. An alternative would be for CRM events to carry a priority field (updating the `events-crm` contract). The story AC#4 says "the worker receives and processes the priority" which could be interpreted either way. Clarification needed: does priority originate from the event producer or is it determined by the worker?
4. **Backward compatibility during rollout**: If the worker is deployed before the notification-api is updated to accept the `priority` field, the API will receive an unknown field. The API currently uses `@JsonIgnoreProperties(ignoreUnknown = true)` on its request DTO -- is this confirmed? If not, the worker should be deployed after the API.
