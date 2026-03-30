# Prompt pour Claude Code — Bootstrap de la démo multi-projets

## Contexte

Tu vas mettre en place une démo multi-projets pour un framework de cross-project vibe coding. Ce framework coordonne l'implémentation de fonctionnalités qui traversent plusieurs composants via un repo de documentation partagé (`system-doc`) et un plugin Claude Code.

Le dossier `system-doc/` existe déjà avec des templates vides (commentaires HTML explicatifs dans chaque fichier). Tu dois **remplir ces templates avec des données réelles et cohérentes** correspondant au système de notifications décrit ci-dessous. Ne modifie pas la structure des templates — remplis les sections en remplaçant les commentaires HTML par du contenu réel.

Tu dois aussi créer 3 projets Java à côté de `system-doc/` :

```
cross-project-demo/           ← dossier racine (PAS un monorepo)
├── system-doc/                ← EXISTE DÉJÀ — remplis les templates
├── notification-api/          ← À CRÉER — backend Spring Boot (projet Gradle autonome)
├── notification-client/       ← À CRÉER — librairie Java (projet Gradle autonome)
└── notification-worker/       ← À CRÉER — worker Java (projet Gradle autonome)
```

**IMPORTANT : ce n'est PAS un monorepo.** Les 4 dossiers sont côte à côte uniquement pour faciliter la démo avec Claude Code. En production, chaque dossier serait son propre repo Git. Par conséquent :
- **Pas de `settings.gradle` racine.** Chaque projet a son propre `build.gradle` et `settings.gradle` indépendant.
- **Pas de dépendance Gradle inter-projets** (pas de `implementation project(':notification-client')`). Le worker dépend de la librairie via un **JAR publié localement** (`mavenLocal()` ou un dossier `libs/`).
- Chaque projet doit pouvoir être buildé indépendamment : `cd notification-api && ./gradlew build`.
- Le `system-doc/` est référencé par chaque projet via `--add-dir` de Claude Code, pas via une dépendance Gradle.
- Chaque projet a son propre `.gitignore`, son propre `CLAUDE.md`, sa propre configuration complète.

## Système à implémenter

### Le contexte business : plateforme CRM

L'entreprise développe **NovaCRM**, une plateforme CRM SaaS destinée aux PME. Elle permet aux équipes commerciales de gérer leurs contacts, suivre les opportunités de vente, et piloter leur pipeline commercial. La plateforme est composée de plusieurs modules : gestion des contacts, pipeline de ventes, reporting, et **notifications** — le module sur lequel porte cette démo.

Le module de notifications est un sous-système transverse de NovaCRM. Il informe les commerciaux des événements importants : nouveau lead assigné, deal qui avance dans le pipeline, relance à faire, etc. C'est un module critique pour l'adoption de la plateforme car les commerciaux dépendent de ces alertes pour ne rien rater.

### Le domaine : notifications

Le sous-système de notifications se compose de trois composants :
- Un **backend** expose une API REST pour gérer les notifications et les préférences utilisateur
- Une **librairie client** wrappelle cette API pour les autres modules internes de NovaCRM (pipeline, contacts, reporting)
- Un **worker** écoute les événements métier émis par les autres modules (LeadAssigned, DealStageChanged) et crée les notifications correspondantes via la librairie

### Les contrats

**Contrat REST `rest-api-notifications`** (owner: `notification-api`) :
- `GET /api/v1/notifications?userId={id}` — liste les notifications d'un utilisateur
- `POST /api/v1/notifications` — crée une notification
- `PUT /api/v1/notifications/{id}/read` — marque comme lue
- `GET /api/v1/users/{userId}/preferences` — récupère les préférences de notification
- `PUT /api/v1/users/{userId}/preferences` — met à jour les préférences

**Contrat events `events-crm`** (owner: les autres modules de NovaCRM — le worker est consommateur) :
- `LeadAssigned` — { leadId, userId, leadName, source }
- `DealStageChanged` — { dealId, userId, dealName, fromStage, toStage, amount }

### Les entités

**Notification** : id (UUID), userId (UUID), type (enum: NEW_LEAD, DEAL_UPDATE, TASK_REMINDER, SYSTEM), title, message, read (boolean), createdAt (Instant)

**NotificationPreferences** : id (UUID), userId (UUID), disabledTypes (Set<NotificationType>)

## Ce que tu dois créer

### 1. `system-doc/` — remplir les templates existants

Les fichiers suivants existent déjà avec des templates vides. Remplis-les avec du contenu réel correspondant au système de notifications. Garde la structure et les sections des templates — remplace les commentaires HTML `<!-- ... -->` par du contenu concret.

#### `system-doc/system/overview.md`
Remplis avec le contexte business NovaCRM (plateforme CRM SaaS pour PME), la description fonctionnelle du module de notifications, le tableau des 3 composants, et un diagramme mermaid d'architecture.

#### `system-doc/system/dependencies.md`
Remplis le graphe des dépendances avec diagramme mermaid :
- `notification-client` → `notification-api` via `rest-api-notifications` (REST sync)
- `notification-worker` → `notification-client` (library dependency)
- `notification-worker` consomme `events-crm` (async, message bus — simulé en in-memory pour la démo)

Remplis le tableau des dépendances et l'index des contrats.

#### `system-doc/system/architecture.md`
Remplis avec : NFRs réalistes pour un module CRM (temps de réponse, volumétrie attendue), modèle d'auth simplifié (API key pour la démo, mais décris que la plateforme NovaCRM utilise OAuth2/JWT en production), modèle de données (Notification, NotificationPreferences avec les UUIDs), patterns d'intégration (REST sync + events async), infrastructure (H2 en mode embedded pour la démo, PostgreSQL en production). Mentionne que le backend suit une **architecture hexagonale**.

#### `system-doc/system/conventions.md`
Remplis avec : camelCase pour JSON, préfixe `/api/v1/` pour les endpoints REST, format d'erreur RFC 7807 simplifié, logging via SLF4J/Logback, format de log structuré.

#### `system-doc/components/notification-api/description.md`
Crée le dossier `notification-api/` dans `components/` et remplis `description.md` avec la vue externe du backend : rôle dans le contexte CRM, responsabilités, interfaces produites (REST API) et consommées (aucune externe).

#### `system-doc/components/notification-api/implementation.md`
Remplis avec la vue interne : Java 21, Spring Boot 3.2, **architecture hexagonale** (domain, application, infrastructure layers), JPA/Hibernate pour la persistence, H2 en mode embedded, SLF4J/Logback pour le logging, Gradle. Décris la structure hexagonale : le domaine ne dépend de rien, les ports définissent les interfaces, les adapters implémentent (REST controller = adapter in, JPA repository = adapter out).

#### `system-doc/components/notification-client/description.md`
Crée le dossier `notification-client/` dans `components/` et remplis `description.md` avec la vue externe : rôle (client Java utilisé par les autres modules NovaCRM pour interagir avec le service de notifications), interface produite (classes publiques du client), consommée (REST API notification-api).

#### `system-doc/components/notification-client/implementation.md`
Remplis avec la vue interne : Java 21, pas de framework lourd, utilise java.net.http.HttpClient, Jackson pour la sérialisation JSON, SLF4J pour le logging, Gradle avec le plugin `maven-publish` pour publication en `mavenLocal()`. Group: `com.novacrm`, artifact: `notification-client`, version: `1.0.0`.

#### `system-doc/components/notification-worker/description.md`
Crée le dossier `notification-worker/` dans `components/` et remplis `description.md` avec la vue externe : rôle (écoute les événements CRM et crée les notifications), interfaces consommées (events-crm, notification-client).

#### `system-doc/components/notification-worker/implementation.md`
Remplis avec la vue interne : Java 21, Spring Boot 3.2 (pour la config et le lifecycle), consomme les events depuis une queue in-memory (simulation), utilise notification-client, SLF4J/Logback, Gradle.

#### `system-doc/contracts/rest-api-notifications/openapi.yaml`
Crée le dossier `rest-api-notifications/` dans `contracts/` avec un fichier OpenAPI 3.0 complet : tous les endpoints (préfixés `/api/v1/`), les schémas Notification (avec UUID, Instant) et NotificationPreferences, les réponses, le format d'erreur RFC 7807.

#### `system-doc/contracts/rest-api-notifications/README.md`
Crée le `README.md` à partir du template `contracts/README.md`. Owner: notification-api. Consumers: notification-client. Version: 1.0.0. Status: active. Changelog initial.

#### `system-doc/contracts/events-crm/schema.json`
Crée le dossier `events-crm/` dans `contracts/` avec un JSON Schema pour les events LeadAssigned et DealStageChanged.

#### `system-doc/contracts/events-crm/README.md`
Crée le `README.md` à partir du template. Owner: (autres modules NovaCRM). Consumers: notification-worker. Version: 1.0.0. Status: active.

#### `system-doc/stories/`
Dossier vide (les stories seront créées via le plugin) — crée-le s'il n'existe pas.

#### `system-doc/.claude/plugins/cross-project/`
Ne crée PAS le plugin pour l'instant — il sera implémenté séparément. Crée juste le dossier vide avec un README qui dit "Plugin cross-project — à implémenter".

### 2. `notification-api/` — backend Spring Boot (architecture hexagonale)

Scaffolde un projet Spring Boot 3.2 avec une **architecture hexagonale** :

**Domain layer** (aucune dépendance externe) :
- `Notification` — entité JPA (id UUID, userId UUID, type enum, title, message, read, createdAt Instant)
- `NotificationPreferences` — entité JPA (id UUID, userId UUID, disabledTypes Set<NotificationType>)
- `NotificationType` — enum (NEW_LEAD, DEAL_UPDATE, TASK_REMINDER, SYSTEM)
- `NotificationRepository` — port (interface) pour la persistence des notifications
- `PreferencesRepository` — port (interface) pour la persistence des préférences
- `NotificationService` — logique métier (créer, lister, marquer comme lu)
- `PreferencesService` — logique métier (lire, mettre à jour les préférences)

**Application layer** (orchestration) :
- Use cases si nécessaire, sinon les services du domaine suffisent pour cette démo

**Infrastructure layer** (adapters) :
- `NotificationJpaRepository` — adapter out, implémente le port via Spring Data JPA / Hibernate / H2
- `PreferencesJpaRepository` — adapter out, idem
- `NotificationController` — adapter in, REST controller avec les endpoints définis dans le contrat OpenAPI (préfixe `/api/v1/`)
- `PreferencesController` — adapter in, REST controller pour les préférences

**Configuration** :
- `application.yml` — config H2 (mode embedded, console activée), JPA/Hibernate (ddl-auto: create-drop), logging SLF4J/Logback
- Le CLAUDE.md qui décrit le composant, l'architecture hexagonale, les conventions, et référence system-doc

Le code doit compiler et les endpoints doivent fonctionner. H2 en mode embedded fournit la persistence. Pas de sécurité, pas de tests pour l'instant.

### 3. `notification-client/` — librairie Java

Scaffolde un projet Gradle Java 21 avec :
- `NotificationClient` — classe principale qui wrappelle les appels HTTP vers le backend (java.net.http.HttpClient)
- `NotificationPreferencesClient` — classe pour les appels préférences (ou méthodes dans NotificationClient, au choix)
- `Notification`, `NotificationPreferences`, `NotificationType` — records Java miroir des entités du backend (modèle API, pas modèle JPA)
- `NotificationClientConfig` — configuration (baseUrl du backend)
- Jackson pour la sérialisation/désérialisation JSON
- SLF4J pour le logging
- Un `CLAUDE.md` qui décrit le composant

Le JAR doit pouvoir être utilisé comme dépendance par le worker. Le projet publie dans `mavenLocal()` via `./gradlew publishToMavenLocal`. Le worker le consomme via une dépendance Maven classique (`implementation 'com.novacrm:notification-client:1.0.0'`).

### 4. `notification-worker/` — worker Spring Boot

Scaffolde un projet Spring Boot 3.2 avec :
- `CrmEvent` — interface ou classe abstraite pour les events
- `LeadAssigned` et `DealStageChanged` — records Java implémentant CrmEvent
- `EventSimulator` — simule la réception d'events (queue in-memory, pour la démo)
- `NotificationHandler` — reçoit un event, utilise `NotificationClient` pour vérifier les préférences de l'utilisateur, et crée la notification via `NotificationClient` si le type n'est pas désactivé
- `application.yml` — config avec l'URL du backend (localhost:8080), logging SLF4J/Logback
- Un `CLAUDE.md` qui décrit le composant
- Dépendance vers `notification-client` via `mavenLocal()` (`implementation 'com.novacrm:notification-client:1.0.0'`)

## Contraintes

- **Java 21** pour les 3 projets
- **Gradle** comme build tool, chaque projet a son propre `build.gradle` et `settings.gradle` indépendant (pas de monorepo Gradle)
- **`notification-client` publie en `mavenLocal()`** via le plugin `maven-publish`. Le worker le consomme via `repositories { mavenLocal() }`
- **Spring Boot 3.2** pour notification-api et notification-worker
- **JPA / Hibernate** pour la persistence côté backend
- **H2** en mode embedded pour la base de données (pas de serveur externe)
- **SLF4J / Logback** pour le logging dans les 3 projets
- **Jackson** pour la sérialisation JSON
- **java.net.http.HttpClient** pour la librairie client (pas de dépendance Spring)
- **Pas de vrai message broker** : les events sont simulés (queue in-memory ou appel direct)
- **Pas de tests** pour l'instant
- **Le code doit compiler et être fonctionnel** : on doit pouvoir démarrer le backend (`cd notification-api && ./gradlew bootRun`), appeler l'API (curl), et exécuter le worker (`cd notification-worker && ./gradlew bootRun`). La librairie doit être publiée en local d'abord (`cd notification-client && ./gradlew publishToMavenLocal`).
- **Architecture hexagonale** pour le backend : domain (entités, ports, services), infrastructure (adapters JPA, controllers REST), pas de dépendance du domaine vers l'infrastructure
- **`system-doc/` existe déjà avec les templates** : ne change pas la structure des fichiers, remplis les sections existantes. Pour les sous-dossiers qui n'existent pas encore (les composants spécifiques, les contrats), crée-les en copiant le template correspondant et en le remplissant
- Tout le framework (noms de fichiers, commandes, structures) est en anglais. Le contenu des documents peut être en français ou anglais.

## Story de démonstration

Une fois les projets créés, crée un dossier `system-doc/stories/DEMO-001/` avec :

**`story.md`** rempli avec la story suivante :
> "En tant que commercial utilisant NovaCRM, je veux pouvoir désactiver certains types de notifications (par exemple les alertes de nouveaux leads) pour ne recevoir que les notifications qui m'intéressent."

Cette story impacte les 3 composants :
- Le **backend** expose déjà les endpoints de préférences dans le contrat v1, mais l'implémentation est partielle : les préférences sont stockées mais ne sont pas vérifiées lors de la création d'une notification. Il faut que `NotificationService.create()` consulte les préférences et rejette la création si le type est désactivé.
- La **librairie** doit exposer les méthodes `getPreferences(userId)` et `updatePreferences(userId, preferences)` dans le client.
- Le **worker** doit vérifier les préférences de l'utilisateur (via la librairie) avant de créer une notification. Si le type de notification correspondant à l'event est désactivé, le worker ne crée pas la notification et log un message d'info.

**`architecture.md`** initialisé avec le status draft et les contrats impactés.

C'est cette story qui servira de golden example pour tester le plugin une fois implémenté.
