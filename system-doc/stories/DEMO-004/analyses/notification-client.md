# Analysis: `notification-client` -- DEMO-004

## Metadata

| Field | Value |
|---|---|
| **Story** | DEMO-004 |
| **Component** | `notification-client` |
| **Iteration** | 1 |
| **Analyst** | @analyst subagent |
| **Date** | 2026-04-02 |
| **Status** | draft |

## Story context

The story adds an optional "badge" to notifications. A badge is an image specified by a URL. The URL must be valid, use HTTPS, and point to the `actito.com` domain. The badge is optional -- notifications without a badge remain valid.

For the notification-client library, this means updating the model records to include the new `badgeUrl` field so that consumers of the library can set badges when creating notifications and read badges from existing notifications.

## Impact assessment

### Changes required

- **`Notification` record**: Add an optional `badgeUrl` field (String) for deserialization of API responses.
- **`CreateNotificationRequest` record**: Add an optional `badgeUrl` field (String) for sending badge URLs when creating notifications.
- **Tests**: Add serialization/deserialization tests for the new field.

### No change needed

- **`NotificationClient`**: No change to HTTP client logic. The client already serializes/deserializes models generically; adding a field to the records is sufficient.
- **`NotificationPreferencesClient`**: Not impacted (preferences are unrelated to badges).
- **`NotificationClientConfig`**: Not impacted.
- **`NotificationType`, `Priority` enums**: Not impacted.
- **`NotificationPreferences`, `UpdatePreferencesRequest` records**: Not impacted.

## Acceptance criteria (component-specific)

1. **(AC#1)** The `Notification` record includes a `badgeUrl` field of type `String` that can be `null` when absent from the JSON response.
2. **(AC#2)** The `CreateNotificationRequest` record includes an optional `badgeUrl` field of type `String`. When `null`, the field is omitted from the serialized JSON (consistent with existing `@JsonInclude(NON_NULL)` behavior).
3. **(AC#3)** Existing code that constructs `CreateNotificationRequest` without a badge continues to compile without changes (backward compatibility). This requires providing a constructor or factory method that does not require `badgeUrl`.
4. **(AC#4)** Deserialization of `Notification` JSON that does not contain `badgeUrl` succeeds with `badgeUrl` set to `null` (forward compatibility, already handled by `@JsonIgnoreProperties(ignoreUnknown = true)`).

## Contracts

### Produced contracts (this component owns)

This component does not own any contracts.

### Consumed contracts (this component depends on)

#### `rest-api-notifications` -- expected changes

The contract (currently v1.2.0, owned by `notification-api`) will need to be updated to add the `badgeUrl` field. The expected schema changes are:

**`Notification` schema -- add field:**
```yaml
badgeUrl:
  type: string
  format: uri
  description: Optional badge image URL. Must be HTTPS on actito.com domain.
  nullable: true
```

**`CreateNotificationRequest` schema -- add field:**
```yaml
badgeUrl:
  type: string
  format: uri
  description: Optional badge image URL. Must be HTTPS on actito.com domain.
```

The field should NOT be in the `required` list of either schema since the badge is optional.

**Validation rules** (enforced by notification-api, not by this client library):
- URL format must be valid
- Scheme must be HTTPS
- Domain must be `actito.com` (or a subdomain of `actito.com`)

**Note:** The client library does NOT perform URL validation. Validation is the responsibility of the `notification-api` backend. The client passes through whatever value is provided and relies on the API to return a 400/422 error for invalid badge URLs.

## Technical context

### Existing code to build on

- **`Notification.java`** (`src/main/java/com/novacrm/notifications/client/model/Notification.java`): Java record with `@JsonIgnoreProperties(ignoreUnknown = true)`. Currently has fields: `id`, `userId`, `type`, `title`, `message`, `read`, `createdAt`, `priority`. The `priority` field (added in a previous story) is a good precedent for adding an optional field.

- **`CreateNotificationRequest.java`** (`src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java`): Java record with `@JsonInclude(JsonInclude.Include.NON_NULL)`. Currently has fields: `userId`, `type`, `title`, `message`, `priority`. The `priority` field is optional and omitted from JSON when null -- `badgeUrl` should follow the same pattern.

- **`NotificationTest.java`** (`src/test/java/.../model/NotificationTest.java`): Tests deserialization with and without the `priority` field. The same pattern should be used for `badgeUrl`.

- **`CreateNotificationRequestTest.java`** (`src/test/java/.../model/CreateNotificationRequestTest.java`): Tests serialization with `priority` present and omission when null. The same pattern should be used for `badgeUrl`.

### Patterns to follow

- Java records for immutable model objects.
- `@JsonIgnoreProperties(ignoreUnknown = true)` on response records for forward compatibility.
- `@JsonInclude(NON_NULL)` on request records to omit optional null fields.
- Test pattern: one test with the field present, one test with the field absent/null.
- ObjectMapper with `JavaTimeModule` registered in tests that involve `Instant`.

### Constraints

- **Java 21** (CLAUDE.md says 21; implementation.md says 17 -- code uses records which are available in both; follow CLAUDE.md as ground truth).
- **No validation in client**: The client library is a thin HTTP wrapper. URL validation (HTTPS, actito.com domain) is the API server's responsibility.
- **Backward compatibility**: Adding a field to a Java record changes its canonical constructor. All call sites that construct `Notification` or `CreateNotificationRequest` must be updated. For `Notification`, this is only deserialization (Jackson handles it). For `CreateNotificationRequest`, the `notification-worker` constructs instances directly -- it will need to be updated too (but that is outside this component's scope). Within this library, the test files construct these records and will need updating.

## Implementation tasks

- [ ] **Task 1** (AC#1, AC#4) -- Add `String badgeUrl` parameter to the `Notification` record in `src/main/java/com/novacrm/notifications/client/model/Notification.java`. Place it after `priority` to maintain logical grouping. The `@JsonIgnoreProperties(ignoreUnknown = true)` annotation already handles missing fields gracefully.

- [ ] **Task 2** (AC#2, AC#3) -- Add `String badgeUrl` parameter to the `CreateNotificationRequest` record in `src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java`. The existing `@JsonInclude(NON_NULL)` ensures the field is omitted from JSON when null.

- [ ] **Task 3** (AC#1, AC#4) -- Update `NotificationTest.java`: add test `shouldDeserializeWithBadgeUrl` that includes a `badgeUrl` field in the JSON and asserts it is deserialized correctly. Update existing test `shouldDeserializeWithPriority` to include `badgeUrl` in the JSON. Update `shouldDeserializeWithoutPriorityField` to verify `badgeUrl` is null when absent.

- [ ] **Task 4** (AC#2, AC#3) -- Update `CreateNotificationRequestTest.java`: add test `shouldSerializeWithBadgeUrl` that constructs a request with a badge URL and verifies the JSON contains it. Add test `shouldOmitBadgeUrlWhenNull` that constructs a request with null badgeUrl and verifies the JSON does not contain it. Update existing tests to pass the additional `badgeUrl` parameter (null for existing tests).

- [ ] **Task 5** -- Run `./gradlew build` to verify compilation and all tests pass.

## Tests to write

- **Unit -- `NotificationTest`**:
  - `shouldDeserializeWithBadgeUrl` -- JSON with `"badgeUrl": "https://cdn.actito.com/badges/lead.png"` deserializes to a `Notification` with the correct `badgeUrl` value.
  - Verify existing `shouldDeserializeWithoutPriorityField` (updated) still passes with `badgeUrl` being null when absent from JSON.

- **Unit -- `CreateNotificationRequestTest`**:
  - `shouldSerializeWithBadgeUrl` -- A request with `badgeUrl` set serializes to JSON containing the URL string.
  - `shouldOmitBadgeUrlWhenNull` -- A request with `badgeUrl` as null produces JSON that does not contain `"badgeUrl"`.

- **Contract**: No contract tests exist in this project currently. The client relies on `@JsonIgnoreProperties(ignoreUnknown = true)` for forward compatibility. No new contract tests are proposed for this iteration.

## References

- [Source: stories/DEMO-004/story.md]
- [Source: stories/DEMO-004/architecture.md]
- [Source: contracts/rest-api-notifications/README.md]
- [Source: contracts/rest-api-notifications/openapi.yaml]
- [Source: components/notification-client/description.md]
- [Source: components/notification-client/implementation.md]
- [Source: src/main/java/com/novacrm/notifications/client/model/Notification.java]
- [Source: src/main/java/com/novacrm/notifications/client/model/CreateNotificationRequest.java]
- [Source: src/test/java/com/novacrm/notifications/client/model/NotificationTest.java]
- [Source: src/test/java/com/novacrm/notifications/client/model/CreateNotificationRequestTest.java]

## Questions for architect / developer

1. **Field name**: The story says "badge" is an image URL. Should the field be named `badgeUrl` (explicit about being a URL) or just `badge` (shorter)? This analysis assumes `badgeUrl` for clarity, but the contract owner (notification-api) will set the canonical name.
YES badgeUrl
2. **Client-side validation**: Should the client library validate the badge URL format (HTTPS, actito.com domain) before sending the request, or should it rely entirely on server-side validation? This analysis assumes no client-side validation (consistent with the existing pattern where the client is a thin wrapper), but adding basic validation could improve developer experience with earlier error messages.
No client side validattion 
3. **Contract update timing**: The `rest-api-notifications` contract (owned by notification-api) must be updated to include the `badgeUrl` field before this component's changes are finalized. The notification-api analysis should propose the exact schema changes.
YES