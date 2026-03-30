---
name: cross-project-workflow
description: Cross-project workflow process — phases, convergence rules, go/no-go criteria, commit conventions. Injected into @analyst and @architect agents.
user-invocable: false
---

# Cross-project workflow

## Process overview

The cross-project workflow coordinates multi-component story implementation through three phases:

### Phase 1 — Analysis & convergence (iterative)

1. **Init** (`/init-story PROJ-XXXX`): Creates branch `story/PROJ-XXXX`, story folder, templates.
2. **Analyze** (`/analyze PROJ-XXXX`): Each component's @analyst produces a self-contained analysis in `stories/PROJ-XXXX/analyses/<component>.md`.
3. **Converge** (`/converge PROJ-XXXX`): The @architect synthesizes all analyses, identifies incoherences, updates `architecture.md`.
4. **HITL validation**: Developer reviews synthesis:
   - **Coherent** → Go to Phase 2.
   - **Incoherent** → Developer adds hints to `architecture.md` or `story.md`, re-runs `/analyze`.
   - **No convergence after ~3 iterations** → Split the story.

### Phase 2 — Implementation per component

- `/implement PROJ-XXXX` loads the validated analysis for the current component.
- Developer implements with Claude Code, reviews code, runs tests.
- If a contract must change: contract owner runs `/sync-docs` to update, commits, pushes.

### Phase 3 — Integration & finalization

- Integration testing across components.
- `/finalize PROJ-XXXX` merges `story/PROJ-XXXX` into `main`, updates contracts, cleans up branch.

## Convergence rules

- Contracts are **frozen after Phase 1 validation**. Implementation works against the frozen version.
- If implementation reveals a needed contract change, the **contract owner** (producer) updates via `/sync-docs`.
- Only the contract owner (declared in the contract's `README.md`) can modify a contract.
- Re-convergence is only needed if a contract changes, not for internal implementation details.

## Commit conventions

```
[PROJ-XXXX] init: story initialized
[PROJ-XXXX] init: story enriched (manual)
[PROJ-XXXX] analyze: <component> — iteration N
[PROJ-XXXX] converge: architect synthesis — iteration N
[PROJ-XXXX] hint: <description>
[sync] <component>: contracts updated
[sync] <component>: docs updated
[PROJ-XXXX] finalize: contracts updated, merged to main
```

## Branch strategy

- `main` = stable reference (official contracts, up-to-date architecture).
- `story/PROJ-XXXX` = per-story working branch.
- All commands auto-commit but never auto-push. Push is always explicit (`/push-analysis`, `/finalize` with confirmation).

## Idempotence

- `/init-story` on an already-initialized story does nothing.
- `/analyze` auto-detects the current iteration number.
- `/finalize` checks for conflicts before merging and asks for confirmation.

## Repo doc structure

```
system-doc/
├── system/          — overview.md, dependencies.md, conventions.md
├── components/      — <name>/description.md, <name>/implementation.md
├── contracts/       — <name>/README.md + spec files (openapi.yaml, schema.json, etc.)
├── stories/         — PROJ-XXXX/story.md, architecture.md, analyses/, history/
└── stories/         — PROJ-XXXX/story.md, architecture.md, analyses/, history/
```
