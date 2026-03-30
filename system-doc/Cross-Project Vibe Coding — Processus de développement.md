![[cross_project_vibe_coding_workflow.svg|697]]

# Cross-Project Vibe Coding — Processus de développement

## 1. Vision et objectif

Ce document décrit un processus structuré pour implémenter des fonctionnalités qui traversent plusieurs projets (composants logiciels) en utilisant le vibe coding avec des agents IA (Claude Code). Il résout un problème fondamental : lorsqu'une story impacte plusieurs composants gérés par des équipes ou des développeurs différents, comment garantir la cohérence des contrats d'interface sans perdre le contrôle humain ni alourdir le workflow.

Le processus repose sur trois piliers :

- **Un repo de documentation partagé** qui sert de source de vérité entre tous les composants, héberge les contrats d'interface et distribue le workflow via un plugin Claude Code.
- **Un workflow itératif de convergence** où des subagents-analystes spécialisés par composant produisent des analyses d'impact, qu'un subagent architecte-orchestrateur synthétise en contrats cohérents, avec validation humaine à chaque étape.
- **Le développeur reste au contrôle** à chaque phase. L'IA propose, l'humain dispose.

### Convention linguistique

Tout le framework est en anglais : commandes slash, noms de subagents, skills, noms de fichiers et dossiers, messages de commit, noms de branches. Le contenu des documents (descriptions de composants, analyses, stories) peut être rédigé dans n'importe quelle langue selon les préférences de l'équipe.

---

## 2. Variantes supportées

Le processus est conçu pour être **unique quel que soit le contexte**. Il n'existe pas de mode allégé : cette uniformité garantit que les artefacts sont toujours au même format et que le workflow ne laisse pas de place à l'ambiguïté. Les variantes ci-dessous décrivent des situations différentes, toutes couvertes par le même processus.

### 2.1 Nombre de développeurs

**Développeur unique gérant plusieurs composants.** Le développeur lance les subagents-analystes séquentiellement pour chaque composant, joue le rôle de l'orchestrateur et du validateur, et implémente composant par composant. Le processus reste identique — la discipline des artefacts et des contrats versionnés est maintenue même en solo.

**Plusieurs développeurs, chacun responsable d'un composant.** Chaque développeur lance le subagent-analyste de son composant indépendamment. La coordination passe par le repo de documentation partagé et par la communication informelle (équipe colocalisée). Un développeur ou un tech lead est désigné comme responsable de la cohérence globale de la story pour la validation en phase 1.

### 2.2 Topologie des composants

**Backend + librairie partagée + worker.** Cas de référence avec une chaîne de dépendances linéaire. Le backend produit une API REST, la librairie la consomme et l'expose, le worker consomme la librairie.

**Backend + frontend.** Cas classique multi-équipes. Le contrat OpenAPI est l'artefact central partagé.

**Composants communicant via un bus de messages.** Les contrats sont les schémas de messages. Chaque composant peut être producteur ou consommateur, et le contrat est indépendant des deux.

**Système à N composants (jusqu'à ~20).** Le repo doc est structuré pour que chaque analyste ne charge en contexte que les contrats qui le concernent, pas les détails des 20 composants.

### 2.3 Point de départ de la story

**Story brute depuis Jira.** Besoin business ou technique sans spécification technique. Le document d'architecture de la story est initialisé vide.

**Story avec ébauche technique.** La story contient déjà des pistes de solution technique issues de discussions préalables. L'ébauche est intégrée au document d'architecture initial. Les agents-analystes sont instruits de la challenger, pas de la valider aveuglément.

**Story avec code existant (POC, hotfix).** Un composant a déjà du code écrit. L'analyse d'impact de ce composant en tient compte et les contrats sont déduits du code existant autant que possible.

### 2.4 Ordre d'implémentation

**Séquentiel (recommandé pour un développeur unique).** Implémentation dans l'ordre des dépendances : producteur d'abord, puis intermédiaires, puis consommateurs. Chaque implémentation terminée sert de validation du contrat.

**Parallèle (multi-développeurs).** Chaque développeur implémente son composant simultanément contre le contrat gelé. L'intégration se fait en fin de cycle.

**Hybride (cas le plus fréquent en pratique).** Les développeurs avancent à des rythmes différents. Le contrat gelé est la référence ; la communication informelle compense les décalages.

Le processus ne prescrit pas d'ordre. Il garantit le contrat ; les développeurs s'organisent librement.

---

## 3. Étapes du processus

```mermaid
flowchart TD
    S["/init-story PROJ-XXXX"] --> R["Dev reviews & enriches story.md"]
    R --> A["/analyze PROJ-XXXX<br/>(per component)"]
    A --> C["/converge PROJ-XXXX"]
    C --> H{"Dev validates<br/>(HITL)"}
    H -- "Coherent → Go" --> I["/implement PROJ-XXXX<br/>(per component)"]
    H -- "Incoherent → Hints" --> HINT["Dev edits architecture.md<br/>or story.md"]
    HINT --> A
    H -- "No convergence<br/>after ~3 iterations" --> SPLIT["Split story"]
    SPLIT --> S
    I --> MOD{"Contract<br/>change needed?"}
    MOD -- "Yes" --> REANALYZE["/analyze PROJ-XXXX<br/>re-analyze & commit"]
    REANALYZE --> I
    MOD -- "No" --> F["/finalize PROJ-XXXX"]

    style S fill:#f3e8ff,stroke:#7c3aed
    style R fill:#fef3c7,stroke:#d97706
    style A fill:#e0e7ff,stroke:#4338ca
    style C fill:#e0e7ff,stroke:#4338ca
    style H fill:#fef3c7,stroke:#d97706
    style HINT fill:#fef3c7,stroke:#d97706
    style I fill:#dcfce7,stroke:#16a34a
    style F fill:#dcfce7,stroke:#16a34a
    style SPLIT fill:#fee2e2,stroke:#dc2626
    style MOD fill:#fef3c7,stroke:#d97706
    style REANALYZE fill:#e0e7ff,stroke:#4338ca
```

### Phase 1 — Analyse et convergence (itérative)

Cette phase transforme une story business en une spécification technique cohérente validée par tous les composants concernés.

#### Étape 1.0 — Initialisation de la story

Le développeur (ou le tech lead) lance `/init-story PROJ-XXXX`. Cette commande prépare le terrain sans lancer d'analyse :

- Crée la branche `story/PROJ-XXXX` dans le repo doc.
- Crée le dossier `stories/PROJ-XXXX/`.
- Récupère la story depuis Jira (si le MCP Jira est connecté) et la formate dans `stories/PROJ-XXXX/story.md` selon le template. Sans Jira, un `story.md` avec le template vide est créé.
- Initialise `stories/PROJ-XXXX/architecture.md` avec les contrats actuels concernés (déduits de `system/dependencies.md`).
- Auto-commite : `[PROJ-XXXX] init: story initialized`.

Le développeur review et enrichit `story.md` : il ajoute du contexte technique, précise des contraintes, corrige ce que Jira ne capture pas bien. Il commite ses modifications quand il est satisfait. Ce moment de cadrage humain avant toute analyse IA est un HITL essentiel.

Cette séparation permet aussi à un tech lead d'initialiser les stories d'un sprint en amont, pour que les devs n'aient plus qu'à lancer `/analyze` sur leurs composants.

#### Étape 1.1 — Analyse d'impact par composant

Le développeur lance `/analyze PROJ-XXXX` depuis le projet de son composant. La commande vérifie que la branche `story/PROJ-XXXX` existe (sinon elle renvoie vers `/init-story`) puis lance le subagent `@analyst`.

Le subagent travaille dans son propre contexte isolé. Il reçoit automatiquement (via les skills injectés) la story, le document d'architecture, la vue système, la description de son composant, et les contrats pertinents.

L'analyse produite est **auto-contenue** (inspirée des story files BMAD) : elle contient tout ce dont le développeur aura besoin en phase 2 pour implémenter, sans avoir à reconstituer le contexte. Elle suit un template structuré comprenant :

- **Résumé de la story et du "pourquoi"** — le contexte business.
- **Critères d'acceptance spécifiques au composant** — numérotés, testables.
- **Contrats impactés** — le contenu pertinent embarqué dans l'analyse, pas un simple lien.
- **Contexte technique** — extraits d'architecture, patterns à suivre, contraintes.
- **Tâches d'implémentation proposées** — chacune liée à un critère d'acceptance (ex : "Task 1 (AC: #1)").
- **Références explicites** — liens vers les sources dans le repo doc (`[Source: contracts/rest-api-backend/openapi.yaml]`).
- **Questions ouvertes** — points qui nécessitent un arbitrage de l'architecte ou du développeur.

L'analyse est auto-commitée : `[PROJ-XXXX] analyze: backend-api — iteration 1`.

Le développeur review, amende si nécessaire, et pousse via `/push-analysis PROJ-XXXX` quand il est prêt.

#### Étape 1.2 — Synthèse par l'architecte-orchestrateur

Le développeur (ou le tech lead) lance `/converge PROJ-XXXX`. Le subagent `@architect` travaille dans un contexte isolé, recevant l'ensemble des analyses et le document d'architecture. Il identifie les incohérences entre les propositions des analystes, produit un **diff du document d'architecture** (nouvelles versions des contrats, diagrammes de séquence, etc.), et liste les points de décision qui nécessitent un arbitrage humain.

La synthèse est auto-commitée : `[PROJ-XXXX] converge: architect synthesis — iteration 1`.

#### Étape 1.3 — Validation humaine (HITL)

Le développeur (ou le tech lead pour les stories multi-devs) examine la synthèse de l'architecte dans sa session Claude Code principale, qui reste propre et non polluée par le travail des subagents. Trois issues possibles :

**Cohérent → Go.** Le document d'architecture est validé. Le développeur pousse la branche. La phase 2 peut commencer.

**Incohérent mais remédiable → Hints.** Le développeur modifie le document d'architecture ou la story pour donner des orientations (par exemple : "utiliser du asynchrone pour cet endpoint", "le format de réponse doit rester rétrocompatible"). Il commite ses hints et relance `/analyze PROJ-XXXX` — la commande détecte qu'il s'agit de l'itération 2 et ajuste les messages de commit en conséquence.

**Pas de convergence après ~3 itérations → Découper.** La story est trop grosse ou trop ambiguë. Le développeur la redécoupe en stories plus petites et relance le processus pour chacune.

### Phase 2 — Implémentation par composant

Le développeur lance `/implement PROJ-XXXX` qui charge l'analyse validée de son composant. Cette analyse étant auto-contenue, elle fournit directement le contexte complet pour l'implémentation : critères d'acceptance, contrats, tâches, contraintes techniques.

Le CLAUDE.md de chaque projet contient une instruction de vérification de fraîcheur : avant de commencer l'implémentation, l'agent vérifie que le document d'architecture dans le repo doc n'a pas changé depuis la dernière analyse. Si un autre développeur a modifié un contrat, l'agent le signale.

#### Gestion des modifications de contrat en cours d'implémentation

La règle de re-convergence est simple et binaire :

**L'implémentation ne modifie aucun contrat → pas de re-convergence.** Le développeur implémente librement dans son composant. Les détails d'implémentation internes n'impactent pas les autres composants.

**L'implémentation nécessite de modifier un contrat → le contract owner met à jour.** Le développeur du composant producteur (contract owner) lance `/sync-docs PROJ-XXXX` depuis son projet. Le subagent compare le code réel avec les contrats du repo doc, produit un diff, et propose une mise à jour. Le développeur review, amende, et commite dans le repo doc. Les développeurs des composants consommateurs voient le changement via Git. Si un consommateur a déjà implémenté sa partie contre l'ancien contrat, il doit adapter son implémentation — la communication informelle au bureau complète le signal Git.

#### Synchronisation documentation ↔ code (`/sync-docs`)

La commande `/sync-docs` est utilisable à tout moment, pas seulement lors d'un changement de contrat en cours de story. Elle sert à maintenir l'alignement entre le code réel et la documentation du repo doc :

- Le subagent compare l'état actuel du code (OpenAPI générée, interfaces, schémas) avec `contracts/` et `components/<component>/` du repo doc.
- Il produit un diff et propose des mises à jour (contrats, description.md, implementation.md).
- Le développeur review et commite.

Seul le contract owner (le producteur déclaré dans le `README.md` du contrat) peut mettre à jour un contrat. Tout développeur peut mettre à jour la documentation de son propre composant (`description.md`, `implementation.md`).

Chaque implémentation est validée par le développeur responsable (HITL classique du vibe coding : revue du code généré, exécution des tests).

### Phase 3 — Validation d'intégration et finalisation

Une fois tous les composants implémentés, une validation d'intégration vérifie que les composants fonctionnent ensemble conformément aux contrats.

Le développeur (ou le tech lead) lance `/finalize PROJ-XXXX` qui merge la branche `story/PROJ-XXXX` dans `main`, met à jour les contrats dans `contracts/` si nécessaire, et nettoie la branche. C'est l'équivalent du `git flow feature finish`.

---

## 4. Guide d'utilisation — point de vue du développeur

Cette section décrit concrètement ce que fait un développeur au quotidien avec le framework. Deux scénarios sont détaillés : un développeur seul qui gère tous les composants, et une équipe où chaque développeur est responsable d'un composant.

### 4.1 Scénario solo-dev

Alice est seule sur un système composé d'un backend Spring Boot, d'une librairie client partagée, et d'un worker. La story PROJ-1234 demande d'ajouter un endpoint de recherche fulltext sur les produits.

```mermaid
sequenceDiagram
    actor Alice
    participant SD as system-doc
    participant BE as backend-api
    participant LIB as shared-library
    participant WK as worker-payments

    rect rgb(243, 232, 255)
        note over Alice,WK: Phase 1 — Analysis & convergence
        Alice->>SD: /init-story PROJ-1234
        SD-->>Alice: story.md + architecture.md created
        Alice->>SD: Reviews & enriches story.md
        Alice->>BE: /analyze PROJ-1234
        BE-->>SD: analyses/backend-api.md committed
        Alice->>LIB: /analyze PROJ-1234
        LIB-->>SD: analyses/shared-library.md committed
        Alice->>WK: /analyze PROJ-1234
        WK-->>SD: analyses/worker-payments.md committed
        Alice->>SD: /converge PROJ-1234
        SD-->>Alice: ⚠ Decision: pagination strategy
        Alice->>SD: Hint: cursor-based pagination
        Alice->>BE: /analyze PROJ-1234 (iteration 2)
        Alice->>LIB: /analyze PROJ-1234 (iteration 2)
        Alice->>SD: /converge PROJ-1234 (iteration 2)
        SD-->>Alice: ✓ Coherent
        Alice->>SD: /push-analysis PROJ-1234
    end

    rect rgb(220, 252, 231)
        note over Alice,WK: Phase 2 — Sequential implementation
        Alice->>BE: /implement PROJ-1234
        note right of BE: Implement & test
        Alice->>LIB: /implement PROJ-1234
        note right of LIB: Implement & test
        Alice->>WK: /implement PROJ-1234
        note right of WK: Implement & test
    end

    rect rgb(224, 231, 255)
        note over Alice,WK: Phase 3 — Integration & finalization
        Alice->>SD: /finalize PROJ-1234
        SD-->>Alice: ✓ Merged to main
    end
```

#### Étape 1 — Cadrage de la story

Alice ouvre Claude Code dans le repo `system-doc`.

```
> /init-story PROJ-1234
  ✓ Branch story/PROJ-1234 created
  ✓ Folder stories/PROJ-1234/ created
  ✓ Story fetched from Jira
  ✓ architecture.md initialized with current contracts
  ✓ Committed: [PROJ-1234] init: story initialized
  → Review and enrich stories/PROJ-1234/story.md
```

Alice ouvre `story.md`, ajoute des notes techniques ("l'index Elasticsearch existe déjà, il faut réutiliser le mapping produit existant"), commite ses ajouts.

#### Étape 2 — Analyses composant par composant

Alice ouvre Claude Code dans le projet **backend-api** (avec `--add-dir` vers `system-doc`).

```
> /analyze PROJ-1234
  ✓ Branch story/PROJ-1234 detected
  ✓ @analyst launched for backend-api
  ✓ Analysis produced: stories/PROJ-1234/analyses/backend-api.md
  ✓ Committed: [PROJ-1234] analyze: backend-api — iteration 1
  → Review stories/PROJ-1234/analyses/backend-api.md
```

Alice review l'analyse. Elle est satisfaite. Elle passe au composant suivant en ouvrant Claude Code dans le projet **shared-library**.

```
> /analyze PROJ-1234
  ✓ @analyst launched for shared-library
  ✓ Committed: [PROJ-1234] analyze: shared-library — iteration 1
```

Puis dans le projet **worker-payments** :

```
> /analyze PROJ-1234
  ✓ @analyst launched for worker-payments
  ✓ Committed: [PROJ-1234] analyze: worker-payments — iteration 1
```

#### Étape 3 — Convergence

Alice revient dans le repo `system-doc`.

```
> /converge PROJ-1234
  ✓ 3 analyses found (backend-api, shared-library, worker-payments)
  ✓ @architect launched
  ✓ Synthesis produced, architecture diff committed
  ✓ Committed: [PROJ-1234] converge: architect synthesis — iteration 1
  ⚠ Decision points: pagination strategy (cursor vs offset)
  → Review stories/PROJ-1234/architecture.md
```

Alice review la synthèse. L'architecte a détecté que le backend proposait du cursor-based paging mais la librairie cliente modélisait un offset. Alice tranche : "cursor-based". Elle édite `architecture.md`, commite un hint (`[PROJ-1234] hint: cursor-based pagination`), et relance les analyses des composants impactés.

Après la deuxième itération, tout converge. Alice pousse la branche.

```
> /push-analysis PROJ-1234
  ✓ Diff summary: 8 files changed
  ✓ Pushed to origin/story/PROJ-1234
```

#### Étape 4 — Implémentation séquentielle

Alice ouvre Claude Code dans le projet **backend-api**.

```
> /implement PROJ-1234
  ✓ Analysis loaded: stories/PROJ-1234/analyses/backend-api.md
  ✓ Contract freshness verified: up to date
  → Ready for implementation
```

Alice implémente avec Claude Code, review le code, lance les tests. En implémentant le backend, elle réalise que le format de réponse de l'endpoint de recherche nécessite un champ supplémentaire. Elle met à jour le contrat :

```
> /sync-docs PROJ-1234
  ✓ @sync launched for backend-api
  ✓ Diff detected: openapi.yaml — added field "highlight" to SearchResult
  ✓ Committed: [sync] backend-api: contracts updated
  → Review and push
```

Elle passe au composant suivant (**shared-library**), puis au **worker-payments**, dans l'ordre des dépendances.

#### Étape 5 — Finalisation

```
> /finalize PROJ-1234
  ✓ Integration verified
  ✓ Branch story/PROJ-1234 merged to main
  ✓ Contracts updated in contracts/
  ✓ Branch cleaned up
  ✓ Committed: [PROJ-1234] finalize: contracts updated, merged to main
```

**Temps total pour Alice :** le processus ajoute ~30 minutes de cadrage et d'analyse par rapport à un vibe coding non structuré, mais élimine les allers-retours et les incohérences entre composants qui coûtent habituellement des heures.

---

### 4.2 Scénario multi-dev

Bob (backend) et Carol (frontend) travaillent sur la story PROJ-5678 : ajouter un dashboard de suivi des commandes.

```mermaid
sequenceDiagram
    actor Dave as Dave (tech lead)
    actor Bob as Bob (backend)
    actor Carol as Carol (frontend)
    participant SD as system-doc
    participant BE as backend-api
    participant FE as frontend-web

    rect rgb(243, 232, 255)
        note over Dave,FE: Phase 1 — Analysis & convergence
        Dave->>SD: /init-story PROJ-5678
        Dave->>SD: Enriches story.md + pushes

        par Parallel analysis
            Bob->>BE: /analyze PROJ-5678
            BE-->>SD: analyses/backend-api.md
            Bob->>SD: /push-analysis PROJ-5678
        and
            Carol->>FE: /analyze PROJ-5678
            FE-->>SD: analyses/frontend-web.md
            Carol->>SD: /push-analysis PROJ-5678
        end

        Dave->>SD: /converge PROJ-5678
        SD-->>Dave: ⚠ Decisions: WS auth, error format

        note over Dave,Carol: Team discussion (10 min)

        Dave->>SD: Commits hints

        par Re-analysis (iteration 2)
            Bob->>BE: /analyze PROJ-5678
            Bob->>SD: /push-analysis PROJ-5678
        and
            Carol->>FE: /analyze PROJ-5678
            Carol->>SD: /push-analysis PROJ-5678
        end

        Dave->>SD: /converge PROJ-5678 (iteration 2)
        SD-->>Dave: ✓ Coherent
    end

    rect rgb(220, 252, 231)
        note over Dave,FE: Phase 2 — Parallel implementation
        par
            Bob->>BE: /implement PROJ-5678
            note right of BE: Implement & test
        and
            Carol->>FE: /implement PROJ-5678
            note right of FE: Implement & test
        end
    end

    rect rgb(224, 231, 255)
        note over Dave,FE: Phase 3 — Integration & finalization
        note over Bob,Carol: E2E testing together
        Dave->>SD: /finalize PROJ-5678
        SD-->>Dave: ✓ Merged to main
    end
```

#### Étape 1 — Cadrage (tech lead ou l'un des devs)

Le tech lead Dave initialise la story.

```
> /init-story PROJ-5678
  ✓ Branch story/PROJ-5678 created
  ✓ Story fetched from Jira
  ✓ Committed: [PROJ-5678] init: story initialized
```

Dave enrichit `story.md` avec des notes d'architecture ("utiliser des WebSockets pour le temps réel, API REST pour les données historiques"), commite, et pousse la branche.

#### Étape 2 — Analyses en parallèle

Bob ouvre Claude Code dans le projet **backend-api** :

```
> /analyze PROJ-5678
  ✓ @analyst launched for backend-api
  ✓ Committed: [PROJ-5678] analyze: backend-api — iteration 1
```

Bob review son analyse, amende si nécessaire, et pousse :

```
> /push-analysis PROJ-5678
  ✓ Pushed to origin/story/PROJ-5678
```

En parallèle, Carol fait la même chose dans le projet **frontend-web** :

```
> /analyze PROJ-5678
  ✓ @analyst launched for frontend-web
  ✓ Committed: [PROJ-5678] analyze: frontend-web — iteration 1

> /push-analysis PROJ-5678
  ✓ Pushed to origin/story/PROJ-5678
```

Carol doit faire un `git pull` avant de pousser si Bob a poussé en premier (mécanique Git classique, pas de magie).

#### Étape 3 — Convergence (tech lead)

Dave pull la branche story, vérifie que les deux analyses sont présentes, et lance la convergence :

```
> /converge PROJ-5678
  ✓ 2 analyses found (backend-api, frontend-web)
  ✓ @architect launched
  ✓ Synthesis produced
  ✓ Committed: [PROJ-5678] converge: architect synthesis — iteration 1
  ⚠ Decision points:
    - WebSocket auth: token in query param vs first-message auth
    - Error format: backend proposes RFC 7807, frontend expects {code, message}
  → Review stories/PROJ-5678/architecture.md
```

Dave review avec Bob et Carol (10 minutes devant un écran au bureau). Ils tranchent : token dans le header du WebSocket upgrade, error format aligné sur RFC 7807 avec un wrapper côté frontend. Dave commite les hints, Bob et Carol relancent chacun `/analyze PROJ-5678`. Deuxième itération, tout converge. Dave pousse.

#### Étape 4 — Implémentation en parallèle

Bob et Carol implémentent chacun de leur côté.

**Bob** dans le projet backend-api :

```
> /implement PROJ-5678
  ✓ Analysis loaded: stories/PROJ-5678/analyses/backend-api.md
  → Ready for implementation
```

**Carol** dans le projet frontend-web :

```
> /implement PROJ-5678
  ✓ Analysis loaded: stories/PROJ-5678/analyses/frontend-web.md
  → Ready for implementation
```

Chacun implémente contre le contrat gelé. Si Bob doit modifier l'API en cours de route, il utilise `/sync-docs` pour mettre à jour le contrat (il est le contract owner du backend) :

```
> /sync-docs PROJ-5678
  ✓ Diff detected: openapi.yaml — changed error format to RFC 7807
  ✓ Committed: [sync] backend-api: contracts updated
```

Bob pousse et signale le changement à Carol (même bureau). Carol fait un pull du repo doc et voit le changement.

#### Étape 5 — Intégration et finalisation

Bob et Carol font l'intégration ensemble (tests end-to-end). Dave finalise :

```
> /finalize PROJ-5678
  ✓ Branch story/PROJ-5678 merged to main
  ✓ Contracts updated
  ✓ Branch cleaned up
```

---

### 4.3 Résumé des commandes par rôle

| Rôle | Commandes utilisées | Moment |
|---|---|---|
| Tech lead / initiateur | `/init-story`, `/converge`, `/finalize` | Cadrage, arbitrage, clôture |
| Dev composant | `/analyze`, `/push-analysis`, `/implement`, `/sync-docs` | Analyse, implémentation, synchronisation |
| Dev solo (tous les rôles) | Toutes les commandes | Bout en bout |
| Contract owner | `/sync-docs` | Maintien de l'alignement code ↔ documentation |

### 4.4 Conseils pratiques

**Ne pas sauter le cadrage.** La tentation est de lancer `/analyze` immédiatement après `/init-story`. Prendre 5 minutes pour enrichir `story.md` avec du contexte technique améliore drastiquement la qualité des analyses.

**Pousser après chaque analyse.** En multi-dev, pousser son analyse rapidement permet aux autres de la voir et à l'architecte de lancer la convergence. Ne pas accumuler les analyses locales.

**Lire la synthèse de l'architecte, pas juste la valider.** Le subagent `@architect` peut identifier des incohérences subtiles (mismatch de formats, hypothèses contradictoires sur la pagination, etc.). La synthèse mérite une lecture attentive — c'est souvent là qu'on évite des heures de debug en intégration.

**En cas de doute, découper.** Si la convergence ne vient pas après deux itérations, la story est probablement trop grosse. La découper coûte moins cher que de forcer une convergence artificielle.

**Le repo doc est le canal de communication formel.** Même si l'équipe est colocalisée et que les discussions se font à l'oral, les décisions doivent être commitées dans le repo doc. "On en a parlé ce matin" ne suffit pas — les agents ne lisent pas les conversations de bureau.

**Utiliser `/sync-docs` régulièrement.** Ne pas attendre la fin d'une story pour synchroniser la documentation. Chaque fois qu'un contrat ou une interface change dans le code, un `/sync-docs` rapide garde le repo doc aligné avec la réalité. C'est moins coûteux que de rattraper une divergence accumulée.

---

## 5. Mécanique Git (style git-flow)

### 5.1 Stratégie de branching

Le repo doc utilise une branche `main` comme référence stable (contrats officiels, architecture à jour) et des branches `story/PROJ-XXXX` pour le travail en cours. Chaque story a sa branche, ce qui évite les conflits entre stories parallèles et rend visible d'un coup d'œil ce qui est en cours.

```mermaid
gitGraph
    commit id: "contracts v1"
    branch story/PROJ-1234
    checkout story/PROJ-1234
    commit id: "init: story initialized"
    commit id: "init: story enriched"
    commit id: "analyze: backend-api iter 1"
    commit id: "analyze: shared-lib iter 1"
    commit id: "converge: synthesis iter 1"
    commit id: "hint: cursor pagination"
    commit id: "analyze: backend-api iter 2"
    commit id: "converge: synthesis iter 2"
    checkout main
    branch story/PROJ-5678
    checkout story/PROJ-5678
    commit id: "init: PROJ-5678"
    commit id: "analyze: frontend iter 1"
    checkout story/PROJ-1234
    commit id: "finalize: contracts updated"
    checkout main
    merge story/PROJ-1234 id: "PROJ-1234 done"
    checkout story/PROJ-5678
    commit id: "converge: PROJ-5678"
    commit id: "finalize: PROJ-5678"
    checkout main
    merge story/PROJ-5678 id: "PROJ-5678 done"
```

### 5.2 Commandes et leur comportement Git

| Commande | Action Git | Auto-commit | Push |
|---|---|---|---|
| `/init-story PROJ-XXXX` | Crée la branche `story/PROJ-XXXX` | Oui | Non |
| `/analyze PROJ-XXXX` | Vérifie la branche, lance l'analyste | Oui | Non |
| `/push-analysis PROJ-XXXX` | Push la branche après diff résumé | Non | Oui (avec confirmation) |
| `/converge PROJ-XXXX` | Vérifie la branche, lance l'architecte | Oui | Non |
| `/implement PROJ-XXXX` | Charge l'analyse validée | Non | Non |
| `/sync-docs` | Compare code vs repo doc, propose diff | Oui | Non |
| `/finalize PROJ-XXXX` | Merge dans `main`, nettoie la branche | Oui | Oui (avec confirmation) |

### 5.3 Conventions de commit

Les messages de commit suivent un format structuré qui encode la phase, le composant et l'itération :

```
[PROJ-XXXX] init: story initialized
[PROJ-XXXX] init: story enriched (manual)
[PROJ-XXXX] analyze: backend-api — iteration 1
[PROJ-XXXX] analyze: frontend-web — iteration 1
[PROJ-XXXX] converge: architect synthesis — iteration 1
[PROJ-XXXX] hint: async required for payment endpoint
[PROJ-XXXX] analyze: backend-api — iteration 2
[PROJ-XXXX] converge: architect synthesis — iteration 2
[sync] backend-api: contracts updated
[sync] backend-api: docs updated
[PROJ-XXXX] finalize: contracts updated, merged to main
```

### 5.4 Idempotence et sécurité

Les commandes sont idempotentes et safe :

- `/init-story PROJ-XXXX` sur une story déjà initialisée ne fait rien (ou affiche l'état actuel).
- `/analyze PROJ-XXXX` détecte automatiquement le numéro d'itération en cours.
- `/finalize PROJ-XXXX` vérifie qu'il n'y a pas de conflits avec `main` avant de merger et demande confirmation.
- Aucune commande ne force un push. Le push est toujours explicite (via `/push-analysis` ou confirmation dans `/finalize`).

### 5.5 Intégration Jira (optionnelle)

L'intégration Jira est un facilitateur, pas une dépendance. Le processus fonctionne identiquement avec ou sans Jira.

**Avec MCP Jira connecté :** `/init-story PROJ-XXXX` récupère le titre, la description, les critères d'acceptance, les labels et les liens vers d'autres tickets. Le contenu est formaté dans `story.md` selon le template. Le développeur review et enrichit.

**Sans MCP Jira :** `/init-story PROJ-XXXX` crée un `story.md` avec le template vide. Le développeur le remplit manuellement.

---

## 6. Architecture du plugin Claude Code

### 6.1 Pourquoi un plugin plutôt que de simples skills

Un skill partagé unique qui couvrirait l'analyse, l'orchestration et l'implémentation surchargerait le contexte de l'agent principal. Le processus nécessite des rôles distincts avec des contextes différents : l'analyste a besoin de la connaissance profonde de son composant, l'architecte a besoin de la vue transverse, le développeur en implémentation a besoin du contrat et des tâches.

L'architecture plugin de Claude Code résout ce problème en combinant trois mécanismes :

- **Subagents** — des agents spécialisés qui travaillent dans un contexte isolé, ne polluent pas la session principale, et renvoient un résultat synthétisé. Chaque rôle du processus (analyst, architect) est un subagent.
- **Skills** — du contexte de référence (templates, conventions, navigation dans le repo) injecté dans les subagents au démarrage. Les skills portent le savoir, les subagents l'appliquent.
- **Commandes slash** — des points d'entrée utilisateur qui lancent les subagents avec les bons paramètres et gèrent la mécanique Git. C'est l'interface du développeur avec le workflow.

Le plugin bundlerait tout cela en une unité distribuable via le repo doc.

### 6.2 Composants du plugin

#### Subagents

**`@analyst`** — Subagent de phase 1. Spécialisé dans l'analyse d'impact d'un composant. Reçoit en skills le template d'analyse, les conventions du repo doc, et la logique de navigation dans `system/` et `contracts/`. Le subagent tourne dans Claude Code ouvert dans le projet du composant : il lit le code source réel (fichiers impactés, interfaces existantes, tests) en plus de la documentation du repo doc, pour ancrer son analyse dans la réalité du code et non dans une documentation potentiellement périmée. Produit une analyse auto-contenue dans `stories/PROJ-XXXX/analyses/<component>.md`. Outils autorisés : Read, Grep, Glob sur le code source du composant + écriture limitée au dossier `stories/` du repo doc.

**`@sync`** — Subagent de synchronisation documentation ↔ code. Compare l'état actuel du code (OpenAPI générée, interfaces, schémas) avec les contrats et descriptions dans le repo doc. Produit un diff et propose des mises à jour. Utilisable à tout moment via `/sync-docs`. Outils autorisés : lecture du code source + lecture/écriture dans `contracts/` et `components/` du repo doc.

**`@architect`** — Subagent de phase 1 (convergence). Reçoit les analyses des différents composants et le document d'architecture. Identifie les incohérences, produit un diff d'architecture et une synthèse structurée. Outils autorisés : lecture + écriture dans `stories/` et `contracts/`.

D'autres subagents pourront être ajoutés au fur et à mesure (par exemple un subagent `@qa` pour la phase 3, ou un subagent `@reviewer` pour la revue de code en phase 2). Chaque composant peut aussi définir ses propres subagents spécialisés dans son `.claude/agents/` local.

#### Skills (injectés dans les subagents)

**`cross-project-workflow`** — Le processus complet : phases, règles de convergence, critères de go/no-go. Injecté dans `@analyst` et `@architect`.

**`contract-navigation`** — Logique de chargement sélectif du contexte : pour un composant donné, quels fichiers du repo doc charger. Encode la lecture de `system/dependencies.md` pour déterminer les contrats pertinents. Injecté dans `@analyst`.

**`analysis-template`** — Le template d'analyse auto-contenue (inspiré des story files BMAD) : structure, sections obligatoires, format des références. Injecté dans `@analyst`.

#### Commandes slash

**`/init-story PROJ-XXXX`** — Initialise la story : branche, dossier, fetch Jira (optionnel), template. Le développeur enrichit ensuite manuellement.

**`/analyze PROJ-XXXX`** — Lance le subagent `@analyst` pour le composant courant. Auto-commite l'analyse.

**`/push-analysis PROJ-XXXX`** — Affiche un diff résumé et pousse la branche story après confirmation.

**`/converge PROJ-XXXX`** — Lance le subagent `@architect` pour synthétiser les analyses. Auto-commite la synthèse.

**`/implement PROJ-XXXX`** — Charge l'analyse validée du composant courant. Pas de subagent — l'implémentation se fait dans la session principale du développeur.

**`/finalize PROJ-XXXX`** — Merge la branche story dans `main`, met à jour les contrats, nettoie. Avec confirmation.

**`/sync-docs`** — Lance le subagent `@sync` pour comparer le code du composant courant avec la documentation du repo doc (contrats, description, implementation). Produit un diff et propose des mises à jour. Le dev review et commite. Pour les contrats, seul le contract owner (producteur) peut mettre à jour. Auto-commite : `[sync] <component>: contracts updated` ou `[sync] <component>: docs updated`.

### 6.3 Structure du plugin dans le repo doc

```
system-doc/
├── .claude/
│   └── plugins/
│       └── cross-project/
│           ├── .claude-plugin/
│           │   └── plugin.json
│           ├── agents/
│           │   ├── analyst.md
│           │   ├── architect.md
│           │   └── sync.md
│           ├── skills/
│           │   ├── cross-project-workflow/
│           │   │   └── SKILL.md
│           │   ├── contract-navigation/
│           │   │   └── SKILL.md
│           │   └── analysis-template/
│           │       ├── SKILL.md
│           │       └── template.md
│           └── commands/
│               ├── init-story.md
│               ├── analyze.md
│               ├── push-analysis.md
│               ├── converge.md
│               ├── implement.md
│               ├── finalize.md
│               └── sync-docs.md
│
├── system/
│   ├── overview.md
│   ├── dependencies.md
│   └── conventions.md
│
├── components/
│   ├── backend-api/
│   │   ├── description.md
│   │   └── implementation.md
│   └── ...
│
├── contracts/
│   ├── rest-api-backend/
│   │   ├── openapi.yaml
│   │   └── README.md
│   └── ...
│
└── stories/
    ├── PROJ-1234/
    │   ├── story.md
    │   ├── architecture.md
    │   ├── analyses/
    │   │   ├── backend-api.md
    │   │   └── worker-payments.md
    │   └── history/
    │       └── iteration-1.md
    └── ...
```

### 6.4 Interaction entre le plugin partagé et les projets composants

Le plugin vit dans le repo doc et est chargé par chaque projet via `--add-dir`. Les subagents et commandes du plugin sont alors disponibles dans la session Claude Code de chaque développeur.

```mermaid
flowchart LR
    subgraph SD["system-doc (shared repo)"]
        direction TB
        PLUGIN["cross-project plugin<br/>@analyst · @architect<br/>/init-story · /analyze · /converge"]
        SYS["system/<br/>overview · dependencies"]
        CONTRACTS["contracts/<br/>openapi · schemas"]
        STORIES["stories/<br/>PROJ-1234/ · PROJ-5678/"]
    end

    subgraph BE["backend-api (project repo)"]
        direction TB
        BE_CLAUDE["CLAUDE.md<br/>(Java/Spring conventions)"]
        BE_AGENTS[".claude/agents/<br/>@dev-java"]
    end

    subgraph FE["frontend-web (project repo)"]
        direction TB
        FE_CLAUDE["CLAUDE.md<br/>(React/TS conventions)"]
        FE_AGENTS[".claude/agents/<br/>@dev-react"]
    end

    SD -- "--add-dir" --> BE
    SD -- "--add-dir" --> FE

    style SD fill:#f3e8ff,stroke:#7c3aed
    style BE fill:#dcfce7,stroke:#16a34a
    style FE fill:#e0e7ff,stroke:#4338ca
    style PLUGIN fill:#e9d5ff,stroke:#9333ea
```

Chaque projet composant conserve son propre CLAUDE.md (conventions de code, stack, structure) et peut définir ses propres subagents spécialisés dans `.claude/agents/` (par exemple un `@dev-java` pour le backend, un `@dev-react` pour le frontend). Ces agents locaux sont indépendants du plugin partagé et gèrent la phase 2 (implémentation) dans le contexte spécifique du composant.

La séparation est claire : le plugin partagé gère le **workflow inter-composants** (phases 1 et 3), les agents locaux gèrent le **workflow intra-composant** (phase 2).

---

## 7. Infrastructure documentaire

### 7.1 Le repo de documentation partagé

Un unique dépôt Git (`system-doc`) sert de source de vérité pour l'architecture, les contrats, le plugin partagé, et le travail en cours. Il est ajouté à chaque projet via `--add-dir` de Claude Code, ce qui rend son plugin, ses skills et ses fichiers accessibles aux agents.

### 7.2 Rôle de chaque section du repo

**`system/`** contient la vue d'ensemble du système. Ce sont des fichiers légers, stables, lus par tous les agents. `overview.md` décrit chaque composant en une phrase. `dependencies.md` liste les relations entre composants et les contrats qui les lient. `conventions.md` définit les standards partagés.

**`components/`** contient la documentation de chaque composant, séparée en deux niveaux. `description.md` est la vue externe : ce que le composant fait, ses responsabilités, ses interfaces. Tous les agents peuvent le lire pour comprendre le rôle d'un composant voisin. `implementation.md` est la vue interne : stack technique, patterns d'architecture, contraintes d'implémentation. Seul l'agent-analyste de ce composant a besoin de le lire.

**`contracts/`** contient les contrats d'interface, découplés des composants. Chaque contrat a son propre dossier avec les fichiers techniques (OpenAPI, schémas JSON, descriptions de messages) et un `README.md` qui déclare le producteur, les consommateurs et le changelog. Les contrats sont indépendants car un contrat (par exemple un format de message sur un bus) n'appartient ni au producteur ni au consommateur.

**`stories/`** contient un sous-dossier par story, identifié par le numéro Jira. Chaque sous-dossier est auto-contenu : la story, le document d'architecture, les analyses par composant (qui servent aussi de briefs d'implémentation), et l'historique des itérations de convergence.

### 7.3 Le CLAUDE.md de chaque projet composant

Chaque composant conserve son propre `CLAUDE.md` à la racine de son repo. Ce fichier décrit l'implémentation spécifique du composant (conventions de code, stack, structure du projet), référence le repo doc partagé via `--add-dir`, et contient une instruction de vérification de fraîcheur des contrats avant toute implémentation.

---

## 8. Gestion du contexte par les agents

Un système à 20 composants ne peut pas charger l'intégralité du repo doc dans le contexte de chaque agent. L'architecture en subagents résout ce problème : chaque subagent opère dans un contexte isolé et ne charge que ce qui est pertinent pour son rôle. Le skill `contract-navigation` encode les règles de chargement sélectif.

```mermaid
flowchart TD
    subgraph REPO["system-doc"]
        SYS["system/<br/>overview.md<br/>dependencies.md"]
        COMP_BE["components/backend-api/<br/>description.md<br/>implementation.md"]
        COMP_FE["components/frontend-web/<br/>description.md<br/>implementation.md"]
        COMP_OTHER["components/... (18 others)"]
        CONTRACTS["contracts/<br/>rest-api-backend/<br/>events-payments/"]
        STORY["stories/PROJ-XXXX/<br/>story.md<br/>architecture.md<br/>analyses/"]
    end

    subgraph ANALYST_BE["@analyst (backend-api)"]
        A1["Isolated context"]
    end

    subgraph ARCHITECT["@architect"]
        A2["Isolated context"]
    end

    subgraph DEV["Dev main session (phase 2)"]
        A3["Clean context"]
    end

    SYS --> ANALYST_BE
    COMP_BE --> ANALYST_BE
    CONTRACTS --> ANALYST_BE
    STORY --> ANALYST_BE
    COMP_FE -.->|"not loaded"| ANALYST_BE
    COMP_OTHER -.->|"not loaded"| ANALYST_BE

    SYS --> ARCHITECT
    STORY --> ARCHITECT
    COMP_BE -->|"description.md only"| ARCHITECT
    COMP_FE -->|"description.md only"| ARCHITECT

    STORY -->|"analyses/backend-api.md only"| DEV

    style ANALYST_BE fill:#e0e7ff,stroke:#4338ca
    style ARCHITECT fill:#f3e8ff,stroke:#7c3aed
    style DEV fill:#dcfce7,stroke:#16a34a
    style COMP_OTHER fill:#f5f5f4,stroke:#a8a29e,stroke-dasharray: 5 5
```

**Le subagent `@analyst` charge :** `system/overview.md` et `system/dependencies.md` (carte du système), `components/<component>/description.md` et `implementation.md` (connaissance du composant), les contrats dans `contracts/` pour lesquels son composant est producteur ou consommateur, la story et le document d'architecture courant dans `stories/PROJ-XXXX/`. Il lit également le **code source réel** du composant (fichiers impactés, interfaces, tests) via les outils Read/Grep/Glob de Claude Code.

**Le subagent `@architect` charge :** `system/overview.md` et `system/dependencies.md`, toutes les analyses dans `stories/PROJ-XXXX/analyses/`, le document d'architecture courant `stories/PROJ-XXXX/architecture.md`, et les descriptions (vue externe uniquement) des composants concernés.

**Le subagent `@sync` charge :** le code source du composant courant (OpenAPI générée, interfaces, schémas) et les fichiers correspondants dans `contracts/` et `components/<component>/` du repo doc. Il compare les deux et produit un diff.

**L'agent principal du développeur (en phase 2) charge :** l'analyse validée de son composant dans `stories/PROJ-XXXX/analyses/<component>.md` — et c'est tout. L'analyse étant auto-contenue, elle suffit à porter le contexte nécessaire.

**Aucun agent ne charge :** les descriptions ou implémentations de composants qui ne le concernent pas, ni les dossiers de stories autres que celle en cours.

---

## 9. Points de validation humaine (HITL)

Le développeur intervient à cinq moments clés du processus. Chaque intervention a un objectif précis.

**Cadrage de la story (après `/init-story`, avant `/analyze`).** Le développeur review et enrichit `story.md`. C'est le moment de poser le cadre, ajouter du contexte technique, corriger les imprécisions de Jira. L'IA ne travaille pas tant que le dev n'a pas validé l'input.

**Validation de l'analyse technique (fin de chaque itération de phase 1).** Le développeur vérifie que les analyses des composants sont complètes, que la synthèse de l'orchestrateur est cohérente, et que la solution technique fait sens. C'est le HITL le plus critique.

**Go/No-go sur l'architecture (fin de convergence, phase 1).** Le développeur confirme que le document d'architecture final est la référence pour l'implémentation. Sans ce feu vert explicite, la phase 2 ne démarre pas.

**Validation de l'implémentation (pendant la phase 2, par composant).** Le développeur review le code produit par Claude Code. C'est le HITL classique du vibe coding.

**Validation de l'intégration (phase 3).** Le développeur vérifie que les composants fonctionnent ensemble conformément aux contrats, avant de lancer `/finalize`.

En cas de multi-développeurs, la coordination de la validation globale en phase 1 est assurée par l'équipe scrum. Un responsable (tech lead ou développeur désigné) porte la responsabilité du go/no-go.

---

## 10. Compatibilité avec BMAD

Le processus est conçu pour cohabiter avec BMAD (niveau 1 : cohabitation sans dépendance). BMAD peut être installé dans chaque composant du monorepo pour le workflow intra-composant (phase 2 — implémentation), tandis que le repo `system-doc` avec son plugin gère le workflow inter-composants (phase 1 — convergence).

Les analyses auto-contenues produites en phase 1 suivent un format proche des story files BMAD (critères d'acceptance numérotés, tâches liées aux AC, références explicites, contexte technique embarqué). Cela facilite une migration future vers le niveau 2 (intégration) si les agents BMAD Dev/QA sont adoptés pour la phase 2.

Le concept de `project-context.md` de BMAD correspond à notre `system/overview.md` + `conventions.md`. Les deux peuvent coexister sans conflit.

---

## 11. Principes directeurs

**KISS.** Pas de framework lourd, pas de notification formelle, pas d'automatisation prématurée. Le processus repose sur des fichiers markdown versionnés dans Git et un plugin Claude Code.

**Process unique.** Le même workflow s'applique quel que soit le nombre de développeurs ou de composants. Pas de mode allégé en solo. L'uniformité garantit la qualité des artefacts et la prévisibilité du processus.

**Contexte isolé par rôle.** Chaque subagent (`@analyst`, `@architect`) travaille dans un contexte séparé, ne charge que ce qui est pertinent, et renvoie un résultat synthétisé. La session principale du développeur reste propre et focalisée.

**Git comme source de vérité.** Chaque décision, chaque itération, chaque modification de contrat est traçable dans l'historique Git du repo doc. La mécanique de branches par story garantit l'isolation et la visibilité.

**Le développeur est le mécanisme de convergence ultime.** L'IA propose des analyses et des synthèses. Le développeur arbitre, donne des hints, et valide. Si la convergence automatique échoue, c'est le développeur qui tranche — pas un agent.

**L'agent commite, le dev pousse.** Les subagents auto-commitent leurs résultats pour la traçabilité. Le push vers le remote reste toujours explicite et sous contrôle humain. Le dev peut amender les commits avant de pousser.

**Contrats gelés par défaut, re-convergence si modification.** Une fois validés en phase 1, les contrats sont la référence stable pour l'implémentation. Si l'implémentation ne touche aucun contrat, pas de re-convergence nécessaire. Si un contrat doit changer, le contract owner le met à jour via `/sync-docs`, commite, et les consommateurs sont informés via Git.

**Contract owner = producteur.** Chaque contrat a un propriétaire (le composant producteur, déclaré dans le `README.md` du contrat). Seul le owner peut modifier le contrat. Les consommateurs travaillent contre la version publiée.

**Le code est la vérité, la doc la reflète.** La documentation du repo doc doit refléter la réalité du code, pas l'inverse. `/sync-docs` permet de maintenir cet alignement. L'`@analyst` lit le code source réel, pas seulement la documentation, pour ancrer ses analyses dans la réalité.

**Analyses auto-contenues.** Chaque analyse de composant contient tout le contexte nécessaire pour l'implémentation : critères d'acceptance, contrats embarqués, tâches, contraintes. Le développeur en phase 2 n'ouvre qu'un seul fichier.

**Plugin partagé, agents locaux.** Le workflow inter-composants est porté par le plugin du repo doc. Le workflow intra-composant est porté par les agents et le CLAUDE.md propres à chaque projet. La frontière est nette.

---

## 12. Stratégie d'implémentation du plugin

Ce document de synthèse sert de spécification pour l'implémentation du plugin. Voici l'approche recommandée.

### 12.1 Prérequis

- Un repo Git `system-doc` initialisé avec la structure de dossiers décrite en section 6.3.
- Au moins deux projets composants (ex : un backend et un frontend) avec leurs propres repos et CLAUDE.md.
- Claude Code installé avec accès `--add-dir`.

### 12.2 Ordre d'implémentation recommandé

**Étape 1 — Structure du repo doc.** Créer le repo `system-doc` avec les dossiers `system/`, `components/`, `contracts/`, `stories/` et y placer le contenu initial (overview, dependencies, descriptions de composants, contrats existants).

**Étape 2 — Golden example.** Prendre une story réelle, traiter manuellement le processus complet (init, analyse, convergence, implémentation) et produire un exemple de référence. Cet exemple servira de calibration pour les subagents.

**Étape 3 — Commande `/init-story`.** Implémenter la commande d'initialisation avec la mécanique Git (branche, dossier, template). Tester avec et sans MCP Jira.

**Étape 4 — Subagent `@analyst`.** Implémenter `agents/analyst.md` avec ses skills injectés. Tester sur une story réelle : le subagent produit-il une analyse auto-contenue de la même qualité que le golden example ?

**Étape 5 — Subagent `@architect`.** Implémenter `agents/architect.md`. Tester la convergence : à partir de deux analyses, produit-il une synthèse cohérente avec un diff d'architecture clair ?

**Étape 6 — Commandes restantes.** Implémenter `/analyze`, `/push-analysis`, `/converge`, `/implement`, `/finalize` avec leur mécanique Git.

**Étape 7 — Packaging plugin.** Bundler le tout dans un plugin avec `plugin.json` et tester l'installation via `--add-dir` depuis un projet composant.

### 12.3 Approche d'implémentation avec Claude Code

Ce document peut être fourni à Claude Code comme spécification de départ. L'approche recommandée :

1. Ouvrir Claude Code dans le repo `system-doc` fraîchement créé.
2. Placer ce document dans le CLAUDE.md du repo ou le référencer comme fichier de contexte.
3. Procéder étape par étape (section 12.2), en validant chaque artefact produit avant de passer au suivant.
4. Tester chaque subagent sur une story réelle avant d'intégrer le suivant.

Le premier test complet du processus (une story traitée de bout en bout sur deux composants) servira de validation et de golden example pour le dossier `examples/` du plugin.
