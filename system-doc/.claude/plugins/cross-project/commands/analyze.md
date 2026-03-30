---
name: analyze
description: Run @analyst for the current component on a story. Run from the component's project (with --add-dir to system-doc).
disable-model-invocation: true
argument-hint: "PROJ-XXXX"
allowed-tools: Read, Glob, Grep, Bash, Agent
---

# Analyze component for story: $ARGUMENTS

You are running `/analyze $ARGUMENTS`. This command launches the @analyst subagent to produce an impact analysis for the current component.

## Pre-checks

1. **Identify the current component.** You are running in a component project (not system-doc). Determine the component name from the project's `CLAUDE.md` or the directory name.

2. **Locate system-doc.** Find the system-doc repo (added via `--add-dir`). Verify it exists by checking for `system/overview.md`.

3. **Verify story branch.** Check that branch `story/$ARGUMENTS` exists in system-doc. If not, tell the developer to run `/init-story $ARGUMENTS` first in the system-doc repo.

4. **Switch to story branch** in system-doc:
   ```bash
   cd <system-doc-path> && git checkout story/$ARGUMENTS
   ```

5. **Detect iteration number.** Check if `stories/$ARGUMENTS/analyses/<component>.md` already exists:
   - If it does, read it and find the current iteration number, then increment by 1.
   - If it doesn't, this is iteration 1.

## Launch @analyst

Launch the **@analyst** subagent with the following context:

- **Story ID**: `$ARGUMENTS`
- **Component name**: the identified component
- **System-doc path**: path to the system-doc repo
- **Component source path**: the current working directory (the component project)
- **Iteration number**: detected above

The @analyst will:
1. Read system-doc context (story, architecture, contracts, component docs)
2. Read the component's actual source code
3. Produce an analysis in `stories/$ARGUMENTS/analyses/<component>.md`

## Post-analysis

After the @analyst completes:

1. **Auto-commit** in the system-doc repo:
   ```bash
   cd <system-doc-path>
   git add stories/$ARGUMENTS/analyses/<component>.md
   git commit -m "[$ARGUMENTS] analyze: <component> — iteration <N>"
   ```

2. **Output summary:**
   ```
   ✓ Branch story/$ARGUMENTS detected
   ✓ @analyst launched for <component>
   ✓ Analysis produced: stories/$ARGUMENTS/analyses/<component>.md
   ✓ Committed: [$ARGUMENTS] analyze: <component> — iteration <N>
   → Review stories/$ARGUMENTS/analyses/<component>.md
   ```

3. Remind the developer to review the analysis and push with `/push-analysis $ARGUMENTS` when ready.
