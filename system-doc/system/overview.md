# System overview

**NovaCRM** is a SaaS CRM platform for small and medium businesses. It helps sales teams manage contacts, track sales opportunities, and drive their commercial pipeline. The platform is composed of several modules: contact management, sales pipeline, reporting, and **notifications** — the module covered by this demo.

The notification subsystem is a cross-cutting module that keeps sales reps informed of important events: new lead assignments, deal stage changes, task reminders, etc. It is critical for platform adoption as sales reps depend on these alerts to stay on top of their work.

## Components

| Component | Description | Repository |
|---|---|---|
| `notification-api` | REST API backend for notifications and user notification preferences. Spring Boot 3.2, hexagonal architecture, H2 embedded. | `../notification-api` |
| `notification-client` | Java HTTP client library wrapping the notification API, used by other NovaCRM modules. | `../notification-client` |
| `notification-worker` | Event-driven worker that listens to CRM business events and creates notifications via the client library. | `../notification-worker` |

## Non-functional requirements

| NFR | Target | Notes |
|---|---|---|
| Response time (REST) | < 200ms p95 | For standard CRUD operations |
| Throughput | 10,000 notifications/day | Typical SMB CRM usage |
| Availability | 99.5% | Non-critical module, acceptable for SMBs |
| Data retention | 90 days | Notifications older than 90 days can be archived |

## Data model

**Notification**: `id` (UUID), `userId` (UUID), `type` (NotificationType: NEW_LEAD, DEAL_UPDATE, TASK_REMINDER, SYSTEM), `title` (String), `message` (String), `read` (boolean), `createdAt` (Instant)

**NotificationPreferences**: `id` (UUID), `userId` (UUID, unique), `disabledTypes` (Set\<NotificationType\>)

## Architecture diagram

```mermaid
graph LR
    subgraph NovaCRM Modules
        Pipeline[Pipeline Module]
        Contacts[Contacts Module]
    end

    subgraph Notification Subsystem
        API[notification-api<br/>REST API + H2]
        Client[notification-client<br/>Java HTTP Library]
        Worker[notification-worker<br/>Event Consumer]
    end

    Pipeline -- "LeadAssigned<br/>DealStageChanged" --> Worker
    Contacts -- "LeadAssigned" --> Worker
    Worker -- uses --> Client
    Client -- "REST /api/v1/*" --> API
```
