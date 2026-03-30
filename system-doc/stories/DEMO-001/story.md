# DEMO-001 — Notification preferences filtering

## Metadata

| Field | Value |
|---|---|
| **Story ID** | DEMO-001 |
| **Status** | draft |
| **Created** | 2026-03-30 |
| **Components** | notification-api, notification-client, notification-worker |

## Summary

En tant que commercial utilisant NovaCRM, je veux pouvoir désactiver certains types de notifications (par exemple les alertes de nouveaux leads) pour ne recevoir que les notifications qui m'intéressent.

## Description

Les commerciaux reçoivent actuellement toutes les notifications sans distinction. Certains utilisateurs se plaignent d'être submergés par des alertes qui ne les concernent pas (ex: un commercial senior qui gère uniquement les gros deals ne veut pas être notifié des nouveaux leads). Cette story ajoute le filtrage par type de notification basé sur les préférences utilisateur.

## Acceptance criteria

- **AC#1**: Un utilisateur peut désactiver un ou plusieurs types de notification via l'endpoint PUT `/api/v1/users/{userId}/preferences`
- **AC#2**: Lorsqu'on tente de créer une notification dont le type est désactivé pour l'utilisateur, le backend rejette la création (HTTP 422)
- **AC#3**: La librairie client expose les méthodes `getPreferences(userId)` et `updatePreferences(userId, preferences)`
- **AC#4**: Le worker vérifie les préférences de l'utilisateur avant de créer une notification. Si le type est désactivé, il ne crée pas la notification et log un message d'info.
- **AC#5**: Les préférences par défaut sont vides (aucun type désactivé) — un nouvel utilisateur reçoit toutes les notifications

## Impact per component

### notification-api
Les endpoints de préférences existent déjà dans le contrat v1, mais l'implémentation est partielle : les préférences sont stockées mais **ne sont pas vérifiées lors de la création d'une notification**. Il faut que `NotificationService.create()` consulte les préférences et rejette la création si le type est désactivé (HTTP 422).

### notification-client
La librairie doit exposer les méthodes `getPreferences(userId)` et `updatePreferences(userId, preferences)` dans `NotificationPreferencesClient`.

### notification-worker
Le worker doit vérifier les préférences de l'utilisateur (via `NotificationPreferencesClient`) avant de créer une notification. Si le type correspondant à l'event est désactivé, le worker ne crée pas la notification et log un message d'info.

## Technical notes

- Le filtrage se fait côté serveur (dans `NotificationService`) ET côté worker (double check)
- Pas de cache des préférences pour l'instant — appel REST à chaque vérification
- Les préférences inexistantes signifient "tout activé" (comportement par défaut)

## Scope

- IN: Filtrage par type de notification, endpoints préférences, vérification worker
- OUT: UI de gestion des préférences, notification par email/push, cache des préférences
