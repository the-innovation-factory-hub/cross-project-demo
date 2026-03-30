# Dependencies

Maps which components depend on which contracts. Used by the contract-navigation skill to determine what to load for each agent.

## Dependency graph

```mermaid
graph TD
    API[notification-api]
    Client[notification-client]
    Worker[notification-worker]

    API -- "produces" --> REST["rest-api-notifications<br/>(REST sync)"]
    Client -- "consumes" --> REST
    Worker -- "uses library" --> Client
    Worker -- "consumes" --> Events["events-crm<br/>(async, in-memory)"]
```

## Dependency matrix

| Component | Produces | Consumes |
|---|---|---|
| `notification-api` | `rest-api-notifications` | *(none)* |
| `notification-client` | *(none)* | `rest-api-notifications` |
| `notification-worker` | *(none)* | `events-crm`, `notification-client` (library) |

## Contract index

| Contract | Producer | Consumers | Type |
|---|---|---|---|
| `rest-api-notifications` | `notification-api` | `notification-client` | REST (synchronous) |
| `events-crm` | Other NovaCRM modules (pipeline, contacts) | `notification-worker` | Events (async, in-memory for demo) |
