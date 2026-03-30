# Conventions

Shared standards across all components. Component-specific conventions go in each project's CLAUDE.md.

## Error handling

All REST APIs use a simplified RFC 7807 Problem Details format for error responses:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Notification with id 550e8400-e29b-41d4-a716-446655440000 not found"
}
```

Fields: `type` (URI reference), `title` (short summary), `status` (HTTP status code), `detail` (human-readable explanation).

## Naming

- **JSON fields**: camelCase (`userId`, `createdAt`, `leadName`)
- **REST endpoints**: kebab-case paths, prefixed with `/api/v1/` (e.g., `/api/v1/notifications`)
- **Event names**: PastTense (`LeadAssigned`, `DealStageChanged`)
- **Java packages**: `com.novacrm.notifications.<component>`
- **Enums**: UPPER_SNAKE_CASE (`NEW_LEAD`, `DEAL_UPDATE`)

## Versioning

- Contracts follow semantic versioning. Current version: `1.0.0`.
- Breaking changes bump major version.
- REST API version is embedded in the URL path (`/api/v1/`).

## Documentation

- All contracts must have a `README.md` with producer, consumers, and changelog.
- Component descriptions are maintained in `system-doc/components/`, not in each repo.
- Each project's `CLAUDE.md` references `system-doc` for cross-project context.

## Authentication

- **Demo**: No auth enforcement — endpoints are open.
- **Production**: NovaCRM platform uses OAuth2/JWT. Internal modules authenticate via service-to-service JWT tokens. User identity is extracted from the JWT `sub` claim.

## Infrastructure

| Concern | Demo | Production |
|---|---|---|
| Database | H2 embedded (in-memory) | PostgreSQL |
| Message broker | In-memory simulation | RabbitMQ or Kafka |
| Auth | None (open endpoints) | OAuth2/JWT via NovaCRM platform |
| Build | Gradle 8.5, Java 17 | Same |

## Logging

- All components use **SLF4J** with **Logback** as the implementation.
- Structured log format: `timestamp level [thread] logger - message`
- Log levels: ERROR for failures, WARN for degraded states, INFO for business events, DEBUG for technical details.
