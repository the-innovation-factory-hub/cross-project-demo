# Story: DEMO-002

## Source

| Field | Value |
|---|---|
| **Jira ID** | DEMO-002 |
| **Jira link** | <!-- https://jira.example.com/browse/DEMO-002 --> |
| **Epic** | <!-- Parent epic if applicable --> |
| **Priority** | <!-- Critical / High / Medium / Low --> |
| **Fetched on** | 2026-03-30 |

## Summary

Ajouter la notion de priorité (HIGH / LOW) sur les notifications.

## Description

Les notifications du système NovaCRM doivent supporter un niveau de priorité. Deux valeurs sont possibles : **HIGH** et **LOW**. Cette priorité doit être propagée depuis la création de la notification jusqu'à son traitement, en passant par l'API REST, le client et le worker.

## Acceptance criteria

1. Le modèle de notification inclut un champ `priority` de type enum avec les valeurs `HIGH` et `LOW`.
2. L'API REST permet de créer une notification avec une priorité.
3. Le client transmet correctement la priorité lors de l'appel API.
4. Le worker reçoit et traite la priorité des notifications.
5. Une notification sans priorité explicite utilise une valeur par défaut (`LOW`).

## Components impacted

- [ ] `notification-api` — ajout du champ priority dans le modèle et l'endpoint REST
- [ ] `notification-client` — propagation de la priorité dans les appels client
- [ ] `notification-worker` — prise en compte de la priorité lors du traitement

## Technical notes

<!-- Any technical context that helps the analysis: existing code to reuse, constraints, past decisions. This section is filled by the developer during the enrichment step (after /init-story, before /analyze). -->

## Out of scope

- Logique de tri ou de priorisation dans le traitement (file de priorité, ordering).
- Valeurs de priorité additionnelles (MEDIUM, CRITICAL, etc.).

## Open questions

<!-- Unresolved questions that may need answers before or during analysis. -->
