---
name: implement
description: Load the validated analysis for the current component to start implementation. Run from the component's project.
disable-model-invocation: true
argument-hint: "PROJ-XXXX"
allowed-tools: Read, Glob, Grep, Bash
---

# Implement story: $ARGUMENTS

You are running `/implement $ARGUMENTS`. This command loads the validated analysis for the current component to prepare for implementation.

## Pre-checks

1. **Identify the current component.** Determine the component name from the project's `CLAUDE.md` or directory name.

2. **Locate system-doc.** Find the system-doc repo (added via `--add-dir`).

3. **Verify branch and pull.** Ensure system-doc is on branch `story/$ARGUMENTS` and up to date:
   ```bash
   cd <system-doc-path> && git checkout story/$ARGUMENTS && git pull --rebase 2>/dev/null || true
   ```

4. **Check analysis exists.** Verify `stories/$ARGUMENTS/analyses/<component>.md` exists. If not, tell the developer to run `/analyze $ARGUMENTS` first.

5. **Contract freshness check.** Compare the last modified date of `stories/$ARGUMENTS/architecture.md` with the analysis file. If `architecture.md` is newer than the analysis, warn:
   ```
   ⚠ architecture.md has been modified since the last analysis for <component>.
     Modified on: <date>
     Your analysis was produced on: <date>
   → Consider re-running /analyze $ARGUMENTS to incorporate latest changes.
   → Proceed anyway? (The analysis may be outdated.)
   ```

## Load analysis

Read `stories/$ARGUMENTS/analyses/<component>.md` and display a summary:

```
✓ Analysis loaded: stories/$ARGUMENTS/analyses/<component>.md
✓ Contract freshness verified: up to date
  Story: $ARGUMENTS
  Component: <component>
  Iteration: <N>
  Acceptance criteria: <count>
  Implementation tasks: <count>
  Open questions: <count>
→ Ready for implementation
```

If there are open questions (non-empty "Questions" section), display them prominently:

```
⚠ Open questions to resolve before implementing:
  1. <question 1>
  2. <question 2>
→ Resolve these before starting implementation, or proceed with your best judgment.
```

## What happens next

This command does NOT launch a subagent. Implementation happens in the developer's main Claude Code session. The loaded analysis provides the full context:
- Acceptance criteria to satisfy
- Implementation tasks as a checklist
- Contract details embedded in the analysis
- Technical context (existing code, patterns, constraints)

The developer works with Claude Code as usual, using the analysis as the guide.
