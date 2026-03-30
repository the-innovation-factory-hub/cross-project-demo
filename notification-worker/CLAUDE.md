# CLAUDE.md — notification-worker

## What is this project?

Event-driven worker that listens to CRM business events (LeadAssigned, DealStageChanged) and creates notifications for NovaCRM users via the notification-client library.

## Tech stack

Java 21, Spring Boot 3.2, notification-client 1.0.0 (via mavenLocal), SLF4J/Logback, Gradle

## Build & run

```bash
# First, publish the client library:
cd ../notification-client && ./gradlew publishToMavenLocal

# Then build and run:
cd ../notification-worker
./gradlew build      # compile
./gradlew bootRun    # start (requires notification-api running on localhost:8080)
```

## How it works

1. `EventSimulator` generates sample CRM events on startup
2. Events are dispatched to `NotificationHandler`
3. Handler checks user preferences via `NotificationPreferencesClient`
4. If notification type is enabled, creates notification via `NotificationClient`
5. If disabled, logs info and skips

## Key classes

- `event/CrmEvent` — sealed interface for CRM events
- `event/LeadAssigned`, `event/DealStageChanged` — event records
- `handler/NotificationHandler` — event processing logic
- `simulator/EventSimulator` — demo event generation
- `config/WorkerConfig` — Spring bean configuration

## Cross-project context

This project is part of the NovaCRM notification subsystem. Use `claude --add-dir /path/to/system-doc` to access shared documentation, contracts, and the cross-project workflow plugin.
