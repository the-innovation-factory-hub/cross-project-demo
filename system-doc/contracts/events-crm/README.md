# Contract: events-crm

| Field | Value |
|---|---|
| **Owner** | Other NovaCRM modules (pipeline, contacts) |
| **Consumers** | `notification-worker` |
| **Type** | Events (asynchronous) |
| **Version** | 1.0.0 |
| **Status** | Active |
| **Spec file** | [schema.json](schema.json) |

## Description

Business events emitted by NovaCRM modules when significant CRM actions occur. The notification-worker consumes these events to create user notifications.

In production, events are published via a message broker (RabbitMQ or Kafka). For the demo, they are simulated in-memory by the worker's `EventSimulator`.

## Events

| Event | Description |
|---|---|
| `LeadAssigned` | A new lead has been assigned to a sales rep. Fields: `leadId`, `userId`, `leadName`, `source`. |
| `DealStageChanged` | A deal has moved to a different pipeline stage. Fields: `dealId`, `userId`, `dealName`, `fromStage`, `toStage`, `amount`. |

## Changelog

| Version | Date | Description |
|---|---|---|
| 1.0.0 | 2026-03-30 | Initial contract — LeadAssigned + DealStageChanged events |
