---
name: sync-docs
description: Sync component's code reality back to system-doc documentation (contracts, description, implementation). Run from the component's project.
disable-model-invocation: true
argument-hint: "[PROJ-XXXX]"
allowed-tools: Read, Glob, Grep, Bash, Agent
---

# Sync documentation for current component

You are running `/sync-docs`. This command launches the @sync subagent to compare the component's actual code with its documentation in system-doc.

The optional argument `$ARGUMENTS` is a story ID. If provided, the sync is contextualized to that story. If omitted, it's a standalone documentation sync.

## Pre-checks

1. **Identify the current component.** Determine the component name from the project's `CLAUDE.md` or directory name.

2. **Locate system-doc.** Find the system-doc repo (added via `--add-dir`).

3. **Determine branch.** If a story ID is provided, switch to `story/$ARGUMENTS` in system-doc. Otherwise, work on the current branch (likely `main`).

4. **Verify ownership.** Read `system/dependencies.md` to confirm which contracts this component **produces** (owns). The component can only update contracts it owns.

## Launch @sync

Launch the **@sync** subagent with:

- **Component name**: the identified component
- **System-doc path**: path to the system-doc repo
- **Component source path**: the current working directory
- **Story ID**: `$ARGUMENTS` (if provided, empty otherwise)

The @sync agent will:
1. Read the component's source code (OpenAPI, interfaces, schemas)
2. Compare with contracts and documentation in system-doc
3. Propose and apply updates

## Post-sync

After the @sync completes:

1. **Auto-commit** changes based on what was updated:

   If contracts were updated:
   ```bash
   cd <system-doc-path>
   git add contracts/
   git commit -m "[sync] <component>: contracts updated"
   ```

   If component documentation was updated:
   ```bash
   cd <system-doc-path>
   git add components/<component>/
   git commit -m "[sync] <component>: docs updated"
   ```

   If both:
   ```bash
   cd <system-doc-path>
   git add contracts/ components/<component>/
   git commit -m "[sync] <component>: contracts and docs updated"
   ```

2. **Output summary:**
   ```
   ✓ @sync launched for <component>
   ✓ Compared code with system-doc
   ✓ Diff detected: <list of changes>
   ✓ Committed: [sync] <component>: <what was updated>
   → Review and push
   ```

   If no differences found:
   ```
   ✓ @sync launched for <component>
   ✓ Code and documentation are in sync
   → No changes needed
   ```

3. If contract changes were made, remind the developer to push and notify consumers.
