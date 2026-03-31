# Analysis: `notification-api` -- DEMO-003

## Metadata

| Field | Value |
|---|---|
| **Story** | DEMO-003 |
| **Component** | `notification-api` |
| **Iteration** | 1 |
| **Analyst** | @analyst subagent |
| **Date** | 2026-03-31 |
| **Status** | draft |

## Story context

The story requests adding a textual content field (`content`) to the Notification entity. The content is mandatory and limited to 255 characters. This enriches notifications with a structured body text distinct from the existing `title` and `message` fields, providing a dedicated content area that enforces a size constraint.

Original story (French): "Ajoute une notion de type de contenu textuel a ma notification. Le contenu est obligatoire. Il est limite a 255 caracteres."

## Impact assessment

### Changes required

- **Domain model `Notification`**: Add a new `content` field (String, non-null, max 255 characters).
- **Domain service `NotificationService.create()`**: Accept a new `content` parameter, validate length constraint (max 255 chars), pass to `Notification` constructor.
- **REST DTO `CreateNotificationRequest`**: Add `content` field (required).
- **REST controller `NotificationController.createNotification()`**: Pass `content` from the request DTO to the service.
- **OpenAPI contract `rest-api-notifications`**: Add `content` field to `Notification` schema (required) and `CreateNotificationRequest` schema (required), with `maxLength: 255`.

### No change needed

- **`NotificationPreferences`** / `PreferencesService` / `PreferencesController`: Not impacted (preferences are about notification types, unrelated to content).
- **`NotificationType` enum**: Not impacted.
- **`Priority` enum**: Not impacted.
- **Port interfaces** (`NotificationRepository`, `PreferencesRepository`): No signature changes needed (the repository saves/loads `Notification` entities; JPA handles the new field automatically).
- **JPA adapters** (`NotificationJpaAdapter`, `NotificationJpaRepository`): No changes needed (Spring Data JPA will pick up the new column from the entity annotation).
- **`BeanConfig`**: No changes needed.

## Acceptance criteria (component-specific)

1. **(AC#1)** The `Notification` entity has a `content` field of type `String`, persisted as a non-null column with a maximum length of 255 characters.
2. **(AC#2)** The `POST /api/v1/notifications` endpoint accepts a `content` field in the request body. The field is required -- requests without it are rejected with a `400 Bad Request`.
3. **(AC#3)** If `content` exceeds 255 characters, the API returns a `400 Bad Request` error with a meaningful error message.
4. **(AC#4)** The `GET /api/v1/notifications?userId={id}` endpoint includes the `content` field in each notification object in the response.
5. **(AC#5)** The `PUT /api/v1/notifications/{id}/read` endpoint includes the `content` field in the response.
6. **(AC#6)** The OpenAPI contract (`rest-api-notifications`) is updated to include `content` in both `Notification` and `CreateNotificationRequest` schemas, marked as required, with `maxLength: 255`.

## Contracts

### Produced contracts (this component owns)

#### `rest-api-notifications` -- proposed changes

**Current version**: 1.1.0

**Proposed changes (version 1.2.0)**:

1. **`Notification` schema** -- add `content` field:
   ```yaml
   content:
     type: string
     maxLength: 255
   ```
   Add `content` to the `required` list: `[id, userId, type, title, message, content, priority, read, createdAt]`

2. **`CreateNotificationRequest` schema** -- add `content` field:
   ```yaml
   content:
     type: string
     maxLength: 255
   ```
   Add `content` to the `required` list: `[userId, type, title, message, content]`

3. **Version bump**: `info.version` from `1.1.0` to `1.2.0`.

**No changes to**: `NotificationPreferences`, `NotificationType`, `Priority`, `UpdatePreferencesRequest`, `ProblemDetail` schemas. No changes to endpoint paths or methods.

### Consumed contracts (this component depends on)

*None* -- `notification-api` does not consume any contract.

## Technical context

### Existing code to build on

- **`Notification.java`** (`domain/model/Notification.java`): JPA entity with fields `id`, `userId`, `type`, `title`, `message`, `priority`, `read`, `createdAt`. Constructor takes `(UUID userId, NotificationType type, String title, String message, Priority priority)`. Add `content` parameter and field.
- **`NotificationService.java`** (`domain/service/NotificationService.java`): `create()` method signature: `create(UUID userId, NotificationType type, String title, String message, Priority priority)`. Add `String content` parameter with validation.
- **`CreateNotificationRequest.java`** (`infrastructure/adapter/in/rest/dto/CreateNotificationRequest.java`): Java record `(UUID userId, NotificationType type, String title, String message, Priority priority)`. Add `String content` component.
- **`NotificationController.java`** (`infrastructure/adapter/in/rest/NotificationController.java`): `createNotification()` passes DTO fields to `notificationService.create()`. Must pass `request.content()`.

### Patterns to follow

- **Domain validation**: The existing `NotificationService.create()` already validates business rules (checking disabled types and defaulting priority). The content length validation should follow this pattern -- validate in the service layer and throw a domain exception.
- **Exception handling in controller**: The controller uses `@ExceptionHandler` methods returning `ProblemDetail` (RFC 7807). Add a similar handler for content validation errors, or use Jakarta Bean Validation (`@NotBlank`, `@Size`) on the DTO.
- **JPA column constraints**: Existing fields use `@Column(nullable = false)`. Follow the same pattern and add `@Column(nullable = false, length = 255)` for `content`.
- **Test patterns**: Unit tests use Mockito mocks for repositories, AssertJ for assertions. Integration tests use `@SpringBootTest` + `MockMvc` with JSON request bodies.

### Constraints

- Java source compatibility is set to 17 in `build.gradle` (despite documentation saying Java 21).
- Spring Boot 3.2.0 with `spring-boot-starter-web` and `spring-boot-starter-data-jpa`.
- H2 in-memory database with `ddl-auto: create-drop` -- schema is auto-generated from entity annotations.

## Implementation tasks

- [ ] **Task 1** (AC#1) -- Add `content` field to `Notification.java` entity: add `@Column(nullable = false, length = 255) private String content;`, update the constructor to accept `String content`, add getter `getContent()`.
  - File: `src/main/java/com/novacrm/notifications/api/domain/model/Notification.java`

- [ ] **Task 2** (AC#2) -- Add `content` to `CreateNotificationRequest.java` record: add `String content` component to the record.
  - File: `src/main/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/dto/CreateNotificationRequest.java`

- [ ] **Task 3** (AC#2, AC#3) -- Update `NotificationService.create()`: add `String content` parameter, validate that content is not null/blank and does not exceed 255 characters, throw a new `InvalidContentException` if validation fails. Pass `content` to `Notification` constructor.
  - File: `src/main/java/com/novacrm/notifications/api/domain/service/NotificationService.java`

- [ ] **Task 4** (AC#2) -- Update `NotificationController.createNotification()`: pass `request.content()` to `notificationService.create()`. Add `@ExceptionHandler` for `InvalidContentException` returning 400 Bad Request with `ProblemDetail`.
  - File: `src/main/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/NotificationController.java`

- [ ] **Task 5** (AC#6) -- Update OpenAPI contract: add `content` field to `Notification` and `CreateNotificationRequest` schemas with `maxLength: 255` and mark as required. Bump version to 1.2.0. Update contract README changelog.
  - Files: `contracts/rest-api-notifications/openapi.yaml`, `contracts/rest-api-notifications/README.md`

- [ ] **Task 6** (AC#1, AC#2, AC#3, AC#4, AC#5) -- Write unit and integration tests (see Tests section below).

## Tests to write

- **Unit (`NotificationServiceTest.java`)**:
  - `create_withValidContent_setsContentOnNotification` -- verify content is stored
  - `create_withNullContent_throwsInvalidContentException` -- verify null rejection
  - `create_withBlankContent_throwsInvalidContentException` -- verify blank rejection
  - `create_withContentExceeding255Chars_throwsInvalidContentException` -- verify length enforcement
  - `create_withContentExactly255Chars_succeeds` -- boundary test

- **Integration (`NotificationControllerIntegrationTest.java`)**:
  - `createNotification_withContent_returnsContentInResponse` -- happy path via REST
  - `createNotification_withoutContent_returns400` -- missing required field
  - `createNotification_withContentTooLong_returns400` -- length validation via REST
  - `getNotifications_returnsContentField` -- verify GET response includes content
  - `markAsRead_returnsContentField` -- verify mark-as-read response includes content

## References

- [Source: stories/DEMO-003/story.md]
- [Source: stories/DEMO-003/architecture.md]
- [Source: contracts/rest-api-notifications/openapi.yaml]
- [Source: contracts/rest-api-notifications/README.md]
- [Source: components/notification-api/description.md]
- [Source: components/notification-api/implementation.md]
- [Source: system/overview.md]
- [Source: system/dependencies.md]
- [Source: notification-api/src/main/java/com/novacrm/notifications/api/domain/model/Notification.java]
- [Source: notification-api/src/main/java/com/novacrm/notifications/api/domain/service/NotificationService.java]
- [Source: notification-api/src/main/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/NotificationController.java]
- [Source: notification-api/src/main/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/dto/CreateNotificationRequest.java]
- [Source: notification-api/src/test/java/com/novacrm/notifications/api/domain/service/NotificationServiceTest.java]
- [Source: notification-api/src/test/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/NotificationControllerIntegrationTest.java]

## Questions for architect / developer

1. **Story interpretation**: The story says "Ajoute une notion de type de contenu textuel" -- this analysis interprets this as adding a new `content` String field to Notification. Could it instead mean something else, such as a content type enum (e.g., PLAIN_TEXT, HTML, MARKDOWN) rather than a content body? The phrase "Le contenu est obligatoire. Il est limite a 255 caracteres" strongly suggests a text body field, but confirmation is welcome.
Only text
2. **Relationship to existing `message` field**: The `Notification` entity already has a `message` field (String, non-null). Is `content` a separate field alongside `message`, or should `message` be renamed to `content`? This analysis assumes `content` is a new, additional field. If the intent is to replace `message`, that would be a breaking change requiring migration of existing consumers.
Separte field, other purpose
3. **Validation approach**: Should content length validation use Jakarta Bean Validation annotations (`@NotBlank @Size(max=255)` on the DTO) or domain-level validation in `NotificationService`? This analysis proposes domain-level validation to keep business rules in the domain layer, consistent with the hexagonal architecture. Bean Validation on the DTO could be added as a complementary measure.
YEs
4. **Impact on `notification-client` and `notification-worker`**: Adding a required `content` field to `CreateNotificationRequest` is a breaking change for consumers. The `notification-client` will need to be updated to include `content` in its request model, and `notification-worker` will need to provide content when creating notifications. The architect should confirm this cross-component impact during convergence.
OK