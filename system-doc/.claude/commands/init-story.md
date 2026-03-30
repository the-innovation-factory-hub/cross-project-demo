---
name: init-story
description: Initialize a story — creates branch, folder, templates. Run from system-doc repo.
disable-model-invocation: true
argument-hint: "PROJ-XXXX"
allowed-tools: Read, Glob, Grep, Write, Bash, Edit
---

# Initialize story: $ARGUMENTS

You are running `/init-story $ARGUMENTS`. This command prepares the system-doc repo for a new cross-project story.

## Pre-checks

1. Verify you are in the **system-doc** repository (check for `system/overview.md`).
2. Check if `stories/$ARGUMENTS/` already exists. If it does, display the current state and stop (idempotent).
3. Check if branch `story/$ARGUMENTS` already exists. If it does, switch to it and check the story state.

## Steps

### Step 1 — Create the story branch

```bash
git checkout -b story/$ARGUMENTS
```

If the branch already exists, just switch to it:
```bash
git checkout story/$ARGUMENTS
```

### Step 2 — Create the story folder

Create `stories/$ARGUMENTS/` with subdirectories:
```bash
mkdir -p stories/$ARGUMENTS/analyses stories/$ARGUMENTS/history
```

### Step 3 — Create story.md

Create `stories/$ARGUMENTS/story.md` with the following content (replacing `PROJ-XXXX` with `$ARGUMENTS` and setting "Fetched on" to today's date):

```markdown
# Story: $ARGUMENTS

## Source

| Field | Value |
|---|---|
| **Jira ID** | $ARGUMENTS |
| **Jira link** | <!-- https://jira.example.com/browse/$ARGUMENTS --> |
| **Epic** | <!-- Parent epic if applicable --> |
| **Priority** | <!-- Critical / High / Medium / Low --> |
| **Fetched on** | <!-- today's date --> |

## Summary

<!-- One sentence: what this story delivers from the user's or business's perspective. -->

## Description

<!-- The full context: why this is needed, what problem it solves, who asked for it, any relevant background. This is the "brief" that every agent reads first. Richer than the Jira description — add what Jira doesn't capture. -->

## Acceptance criteria

<!-- Numbered, testable criteria. These are the contract between the story and the implementation. -->

1. <!-- e.g., When a user searches for "laptop", products with "laptop" in title or description are returned. -->

## Components impacted

<!-- Quick assessment: which components are expected to be touched by this story. -->

- [ ] <!-- `component-name` — brief description of expected change -->

## Technical notes

<!-- Any technical context that helps the analysis: existing code to reuse, constraints, past decisions. This section is filled by the developer during the enrichment step (after /init-story, before /analyze). -->

## Out of scope

<!-- Explicitly list what this story does NOT cover. Helps agents avoid scope creep. -->

## Open questions

<!-- Unresolved questions that may need answers before or during analysis. -->
```

**If a Jira MCP server is available:** Try to fetch the story details from Jira using the story ID `$ARGUMENTS`. Fill in the Summary, Description, and Acceptance criteria from Jira data. If the MCP call fails, proceed with the empty template above.

**If no Jira MCP is available:** Use the empty template as-is.

### Step 4 — Initialize architecture.md

Create `stories/$ARGUMENTS/architecture.md` with the following content (replacing `PROJ-XXXX` with `$ARGUMENTS`):

```markdown
# Architecture: $ARGUMENTS

## Status

| Field | Value |
|---|---|
| **Current iteration** | 1 |
| **Status** | draft |
| **Validated by** | <!-- Name or role --> |
| **Validated on** | <!-- Date --> |

## Contracts impacted

<!-- Populated from system/dependencies.md -->

| Contract | Current version | Proposed changes |
|---|---|---|
<!-- One row per contract from dependencies.md, with "TBD" for proposed changes -->

## Proposed design

### Overview

<!-- To be filled by @architect during convergence. -->

### Sequence diagram

<!-- Mermaid diagram to be added during convergence. -->

### Contract changes (detailed)

<!-- To be filled by @architect during convergence. -->

## Decision log

| Decision | Rationale | Decided by | Iteration |
|---|---|---|---|

## Hints from developers

<!-- Hints provided between iterations to guide re-analysis. -->

## Open issues

<!-- Unresolved points. Empty when status is "validated". -->
```

Read `system/dependencies.md` to pre-populate the "Contracts impacted" table with all contracts listed there. Set "Proposed changes" to "TBD" for each.

### Step 5 — Auto-commit

```bash
git add stories/$ARGUMENTS/
git commit -m "[$ARGUMENTS] init: story initialized"
```

### Step 6 — Output

Report:
```
✓ Branch story/$ARGUMENTS created
✓ Folder stories/$ARGUMENTS/ created
✓ story.md created (from Jira / from template)
✓ architecture.md initialized with current contracts
✓ Committed: [$ARGUMENTS] init: story initialized
→ Review and enrich stories/$ARGUMENTS/story.md
```

Remind the developer to review and enrich `story.md` before running `/analyze`.
