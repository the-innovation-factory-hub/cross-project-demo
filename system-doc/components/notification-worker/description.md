# notification-worker — Description

## Role

The notification worker listens to CRM business events emitted by other NovaCRM modules (pipeline, contacts) and creates the corresponding notifications for users. It acts as the bridge between business events and the notification subsystem.

## Responsibilities

- Consume CRM events (`LeadAssigned`, `DealStageChanged`)
- Map each event to the appropriate notification type
- Check user preferences before creating a notification (skip if type is disabled)
- Create notifications via the notification-client library

## Interfaces

### Produced

*None* — the worker is a consumer only.

### Consumed

| Contract / Dependency | Type | Description |
|---|---|---|
| `events-crm` | Events (async) | Business events from other NovaCRM modules. Simulated in-memory for the demo. |
| `notification-client` | Library (Maven) | Java client library to interact with the notification API |
