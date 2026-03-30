---
name: contract-navigation
description: Selective context loading logic — determines which contracts, components, and system files to read for a given component. Injected into @analyst.
user-invocable: false
---

# Contract navigation

This skill provides the logic for loading only the relevant subset of the system-doc repository into an agent's context.

## How to determine relevant files for a component

### Step 1 — Read the dependency map

Read `system/dependencies.md`. Find the row for the current component. Extract:
- **Produced contracts**: contracts this component owns (is the producer of).
- **Consumed contracts**: contracts this component depends on.

### Step 2 — Load system context (always)

Always read these files — they are small and provide the system map:
- `system/overview.md`
- `system/dependencies.md`

### Step 3 — Load component documentation

For the **current component** (the one being analyzed):
- `components/<component>/description.md` (external view)
- `components/<component>/implementation.md` (internal view)

For **neighbor components** (those that share a contract with the current component):
- `components/<neighbor>/description.md` only (external view — never load their `implementation.md`)

### Step 4 — Load relevant contracts

For each contract in the "Produced" and "Consumed" lists:
- `contracts/<contract>/README.md` (metadata, consumers, changelog)
- `contracts/<contract>/` spec files (openapi.yaml, schema.json, etc.)

### Step 5 — Load story context

For the current story `PROJ-XXXX`:
- `stories/PROJ-XXXX/story.md`
- `stories/PROJ-XXXX/architecture.md`
- Previous analyses in `stories/PROJ-XXXX/analyses/` (if this is iteration 2+)

### What NOT to load

- `components/<other>/implementation.md` for components that are NOT the current one.
- `stories/` folders for stories other than the current one.
- Contracts that the current component neither produces nor consumes.

## Context loading for @architect

The @architect has a different loading profile:
- `system/overview.md` and `system/dependencies.md` (always)
- ALL analyses in `stories/PROJ-XXXX/analyses/`
- `stories/PROJ-XXXX/architecture.md`
- `components/<name>/description.md` for each component that has an analysis (external view only)
- Relevant contracts referenced in the analyses

## Context loading for @sync

The @sync agent loads:
- The current component's source code (read via Grep/Glob/Read)
- `contracts/` entries where this component is the producer
- `components/<component>/description.md` and `implementation.md`
