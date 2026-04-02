# Analysis: `notification-api` -- DEMO-004

## Metadata

| Field | Value |
|---|---|
| **Story** | DEMO-004 |
| **Component** | `notification-api` |
| **Iteration** | 1 |
| **Analyst** | @analyst subagent |
| **Date** | 2026-04-02 |
| **Status** | draft |

## Story context

The story DEMO-004 adds an optional **badge** field to notifications. A badge is an image specified by a URL. The URL must be valid, use HTTPS, and point to a domain under `actito.com`. This feature enriches notification display by allowing visual badges (e.g., brand icons, category markers) alongside notification text.

## Impact assessment

### Changes required

- **Domain model**: Add an optional `badgeUrl` field (String) to the `Notification` entity.
- **Domain service**: Add validation logic in `NotificationService.create()` to enforce badge URL rules (valid URL format, HTTPS scheme, `actito.com` domain). Allow null (optional).
- **REST DTO**: Add optional `badgeUrl` field to `CreateNotificationRequest`.
- **REST controller**: Pass `badgeUrl` through to the service; add exception handler for invalid badge URL.
- **Contract**: Update `rest-api-notifications` OpenAPI spec to include `badgeUrl` in `Notification` and `CreateNotificationRequest` schemas.

### No change needed

- `NotificationType` enum -- not impacted.
- `Priority` enum -- not impacted.
- `NotificationPreferences` / `PreferencesService` / `PreferencesController` -- not impacted.
- `NotificationRepository` port and JPA adapter -- no change needed (JPA auto-maps the new column).
- `BeanConfig` -- no change needed (service constructor unchanged).

## Acceptance criteria (component-specific)

1. **(AC#1)** The `Notification` entity has an optional `badgeUrl` field (nullable String column). Notifications can be created with or without a badge URL.
YES any depth
2. **(AC#2)** When `badgeUrl` is provided, it must be a valid URL. If not, the API returns HTTP 400 with a ProblemDetail explaining the validation failure.YES
YES 400 ERROR
3. **(AC#3)** When `badgeUrl` is provided, the URL scheme must be `https`. If not, the API returns HTTP 400.
YES
4. **(AC#4)** When `badgeUrl` is provided, the URL host must be under the `actito.com` domain (e.g., `images.actito.com`, `cdn.actito.com`, or `actito.com` itself). If not, the API returns HTTP 400.
YES
5. **(AC#5)** When `badgeUrl` is null or absent in the creation request, the notification is created successfully with a null `badgeUrl`.
YES
6. **(AC#6)** The `badgeUrl` field is returned in all API responses that include a `Notification` object (GET list, POST create, PUT mark-as-read).
YES
7. **(AC#7)** The `rest-api-notifications` OpenAPI contract is updated to version 1.3.0 to include the `badgeUrl` field.
YES
## Contracts

### Produced contracts (this component owns)

#### `rest-api-notifications` -- proposed changes

**Current version:** 1.2.0

**Proposed version:** 1.3.0

Changes to the `Notification` schema -- add optional field:

```yaml
badgeUrl:
  type: string
  format: uri
  description: Optional badge image URL. Must be HTTPS and hosted on actito.com domain.
  nullable: true
```

Changes to the `CreateNotificationRequest` schema -- add optional field:

```yaml
badgeUrl:
  type: string
  format: uri
  description: Optional badge image URL. Must be HTTPS and hosted on actito.com domain.
```

`badgeUrl` is NOT added to the `required` list in either schema (it is optional).

A new error response should be documented for POST `/api/v1/notifications`:

```yaml
'400':
  description: Invalid request (e.g., invalid badge URL format, non-HTTPS scheme, non-actito.com domain)
  content:
    application/json:
      schema:
        $ref: '#/components/schemas/ProblemDetail'
```

Note: A 400 response already exists implicitly for invalid content; this formalizes it in the spec.

**Changelog entry:**

| Version | Date | Description |
|---|---|---|
| 1.3.0 | 2026-04-02 | Add optional `badgeUrl` field (String, URI format) to Notification and CreateNotificationRequest. Must be HTTPS on actito.com domain when provided. |

### Consumed contracts

*None* -- notification-api is a leaf service with no consumed contracts.

## Technical context

### Existing code to build on

- **`Notification.java`** (`domain/model/Notification.java`) -- JPA entity with fields `id`, `userId`, `type`, `title`, `message`, `content`, `priority`, `read`, `createdAt`. Add `badgeUrl` as a new nullable `@Column`. Update the constructor to accept `badgeUrl` parameter.
- **`NotificationService.java`** (`domain/service/NotificationService.java`) -- `create()` method currently validates `content` and checks preferences. Add badge URL validation here, following the same pattern (throwing a domain exception on invalid input).
- **`CreateNotificationRequest.java`** (`infrastructure/adapter/in/rest/dto/CreateNotificationRequest.java`) -- Java record. Add `badgeUrl` field.
- **`NotificationController.java`** (`infrastructure/adapter/in/rest/NotificationController.java`) -- `createNotification()` passes request fields to service. Pass `badgeUrl`. Add `@ExceptionHandler` for the new badge validation exception.

### Patterns to follow

- **Domain validation pattern**: The `NotificationService` validates inputs and throws custom inner-class exceptions (`InvalidContentException`, `NotificationTypeDisabledException`). Follow this pattern by creating an `InvalidBadgeUrlException` inner class.
- **Exception handler pattern**: The `NotificationController` uses `@ExceptionHandler` methods that return `ProblemDetail` with appropriate HTTP status. Add one for `InvalidBadgeUrlException` returning HTTP 400.
- **Constructor-based entity creation**: `Notification` is constructed via a public constructor, not a builder. Extend the constructor with the new parameter.
- **Test patterns**: Unit tests use Mockito mocks for repositories (see `NotificationServiceTest`). Integration tests use `@SpringBootTest` + `MockMvc` with JSON content (see `NotificationControllerIntegrationTest`).

### Constraints

- The `badgeUrl` field is nullable in JPA (no `nullable = false` annotation needed).
- URL validation should use `java.net.URI` for format checking (available in Java 21 without external dependencies).
- Domain host validation: must check that the host equals `actito.com` or ends with `.actito.com`.
- H2 uses `ddl-auto: create-drop`, so no migration scripts are needed -- the schema is recreated on restart.

## Implementation tasks

- [ ] **Task 1** (AC#1, AC#5, AC#6) -- Add `badgeUrl` field to `Notification.java`: add a nullable `@Column` of type `String`, update the constructor to accept `String badgeUrl`, add getter `getBadgeUrl()`. The no-arg constructor remains unchanged (JPA).
- [ ] **Task 2** (AC#2, AC#3, AC#4, AC#5) -- Add badge URL validation to `NotificationService.create()`: if `badgeUrl` is not null, validate that it is a well-formed URI, uses HTTPS scheme, and the host is `actito.com` or a subdomain of `actito.com`. Throw `InvalidBadgeUrlException` (new inner class) on failure. If `badgeUrl` is null, skip validation. Pass `badgeUrl` to the `Notification` constructor.
- [ ] **Task 3** (AC#1) -- Add `badgeUrl` field to `CreateNotificationRequest` record: add `String badgeUrl` parameter.
- [ ] **Task 4** (AC#2, AC#3, AC#4) -- Update `NotificationController.createNotification()`: pass `request.badgeUrl()` to the service call. Add `@ExceptionHandler` for `InvalidBadgeUrlException` returning HTTP 400 ProblemDetail.
- [ ] **Task 5** (AC#7) -- Update the `rest-api-notifications` OpenAPI spec (`openapi.yaml`): add `badgeUrl` to `Notification` and `CreateNotificationRequest` schemas, add 400 error response to POST endpoint, bump version to 1.3.0, update README changelog.
- [ ] **Task 6** -- Write unit tests in `NotificationServiceTest`: badge URL null (pass), valid HTTPS actito.com URL (pass), HTTP URL (fail), non-actito.com domain (fail), malformed URL (fail), subdomain of actito.com (pass).
- [ ] **Task 7** -- Write integration tests in `NotificationControllerIntegrationTest`: create with badge URL returns it in response, create without badge URL succeeds with null, create with invalid badge URL returns 400, GET and mark-as-read return badgeUrl field.

## Tests to write

- **Unit** (`NotificationServiceTest`):
  - `create_withNullBadgeUrl_succeeds` (AC#5)
  - `create_withValidHttpsActitoUrl_succeeds` -- e.g., `https://images.actito.com/badge.png` (AC#2, AC#3, AC#4)
  - `create_withHttpBadgeUrl_throwsInvalidBadgeUrlException` (AC#3)
  - `create_withNonActitoDomain_throwsInvalidBadgeUrlException` -- e.g., `https://evil.com/badge.png` (AC#4)
  - `create_withMalformedUrl_throwsInvalidBadgeUrlException` -- e.g., `not-a-url` (AC#2)
  - `create_withActitoRootDomain_succeeds` -- e.g., `https://actito.com/badge.png` (AC#4)
  - `create_withActitoSubdomain_succeeds` -- e.g., `https://cdn.actito.com/img.png` (AC#4)

- **Integration** (`NotificationControllerIntegrationTest`):
  - `createNotification_withBadgeUrl_returnsBadgeUrlInResponse` (AC#6)
  - `createNotification_withoutBadgeUrl_succeedsWithNullBadge` (AC#5)
  - `createNotification_withInvalidBadgeUrl_returns400` (AC#2)
  - `createNotification_withHttpBadgeUrl_returns400` (AC#3)
  - `createNotification_withNonActitoDomain_returns400` (AC#4)
  - `getNotifications_returnsBadgeUrlField` (AC#6)
  - `markAsRead_returnsBadgeUrlField` (AC#6)

- **Contract**: Verify that the OpenAPI spec is consistent with the implemented endpoint (manual or automated spec validation).

## References

- [Source: stories/DEMO-004/story.md]
- [Source: stories/DEMO-004/architecture.md]
- [Source: contracts/rest-api-notifications/README.md]
- [Source: contracts/rest-api-notifications/openapi.yaml]
- [Source: components/notification-api/description.md]
- [Source: components/notification-api/implementation.md]
- [Source: system/overview.md]
- [Source: system/dependencies.md]
- [Source: src/main/java/com/novacrm/notifications/api/domain/model/Notification.java]
- [Source: src/main/java/com/novacrm/notifications/api/domain/service/NotificationService.java]
- [Source: src/main/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/NotificationController.java]
- [Source: src/main/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/dto/CreateNotificationRequest.java]
- [Source: src/test/java/com/novacrm/notifications/api/domain/service/NotificationServiceTest.java]
- [Source: src/test/java/com/novacrm/notifications/api/infrastructure/adapter/in/rest/NotificationControllerIntegrationTest.java]

## Questions for architect / developer

1. **Subdomain depth**: Should we accept any subdomain depth under `actito.com` (e.g., `https://a.b.c.actito.com/img.png`), or only direct subdomains (e.g., `https://cdn.actito.com/img.png`)? The current proposal accepts any depth (host equals `actito.com` or ends with `.actito.com`).
YES
2. **URL path/query restrictions**: The story specifies domain and scheme constraints. Are there additional constraints on the URL path (e.g., must end in an image extension like `.png`, `.jpg`)? The current proposal does not restrict the path.
YES the allowed extension are PNG and JPEG

3. **Maximum badge URL length**: Should there be a maximum length for the `badgeUrl` field? If so, what limit? The current proposal does not specify a length constraint beyond what the database column supports (default VARCHAR 255 in JPA).
MAX 1024
4. **Spoofing risk**: Should we guard against domain confusion attacks like `actito.com.evil.com`? The proposed implementation checks `host.equals("actito.com") || host.endsWith(".actito.com")`, which correctly rejects `actito.com.evil.com` (since its host does not end with `.actito.com` -- it ends with `.evil.com`).
YES 
