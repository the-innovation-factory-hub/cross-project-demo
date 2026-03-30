---
name: converge
description: Run @architect to synthesize component analyses into a coherent architecture. Run from system-doc repo.
disable-model-invocation: true
argument-hint: "PROJ-XXXX"
allowed-tools: Read, Glob, Grep, Bash, Agent
---

# Converge analyses for story: $ARGUMENTS

You are running `/converge $ARGUMENTS`. This command launches the @architect subagent to synthesize all component analyses.

## Pre-checks

1. **Verify system-doc.** Check for `system/overview.md` in the current directory or added directories.

2. **Verify branch.** Ensure system-doc is on branch `story/$ARGUMENTS`. Switch if needed:
   ```bash
   cd <system-doc-path> && git checkout story/$ARGUMENTS
   ```

3. **Pull latest.** If the branch has a remote, pull latest:
   ```bash
   cd <system-doc-path> && git pull --rebase 2>/dev/null || true
   ```

4. **Check analyses exist.** List files in `stories/$ARGUMENTS/analyses/`:
   ```bash
   ls stories/$ARGUMENTS/analyses/
   ```
   If no analyses exist, tell the developer to run `/analyze $ARGUMENTS` first. Display which components have analyses.

5. **Detect iteration.** Check `stories/$ARGUMENTS/architecture.md` for the current iteration number.

## Launch @architect

Launch the **@architect** subagent with:

- **Story ID**: `$ARGUMENTS`
- **System-doc path**: path to the system-doc repo
- **Iteration number**: detected above

The @architect will:
1. Read all analyses in `stories/$ARGUMENTS/analyses/`
2. Read the current `architecture.md`
3. Cross-reference analyses for incoherences
4. Update `architecture.md` with the synthesis
5. Archive the previous iteration state to `history/`

## Post-convergence

After the @architect completes:

1. **Auto-commit:**
   ```bash
   cd <system-doc-path>
   git add stories/$ARGUMENTS/
   git commit -m "[$ARGUMENTS] converge: architect synthesis — iteration <N>"
   ```

2. **Display results:**

   If coherent:
   ```
   ✓ <N> analyses found (<component-list>)
   ✓ @architect launched
   ✓ Synthesis produced, architecture updated
   ✓ Committed: [$ARGUMENTS] converge: architect synthesis — iteration <N>
   ✓ Architecture is coherent — ready for implementation
   → Review stories/$ARGUMENTS/architecture.md
   ```

   If incoherent:
   ```
   ✓ <N> analyses found (<component-list>)
   ✓ @architect launched
   ✓ Synthesis produced, architecture updated
   ✓ Committed: [$ARGUMENTS] converge: architect synthesis — iteration <N>
   ⚠ Decision points:
     - <decision 1>
     - <decision 2>
   → Review stories/$ARGUMENTS/architecture.md
   → Add hints and re-run /analyze $ARGUMENTS for impacted components
   ```

3. Remind the developer to review `architecture.md` and either proceed to implementation or add hints for re-analysis.
