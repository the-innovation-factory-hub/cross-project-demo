---
name: push-analysis
description: Push the story branch to remote after showing a diff summary. Run from system-doc or any project with --add-dir.
disable-model-invocation: true
argument-hint: "PROJ-XXXX"
allowed-tools: Read, Bash, Glob
---

# Push analysis for story: $ARGUMENTS

You are running `/push-analysis $ARGUMENTS`. This command pushes the story branch to the remote after showing a summary of changes.

## Pre-checks

1. **Locate system-doc.** Find the system-doc repo. Verify by checking for `system/overview.md`.

2. **Verify branch.** Ensure the current branch in system-doc is `story/$ARGUMENTS`:
   ```bash
   cd <system-doc-path> && git branch --show-current
   ```
   If not on the right branch, switch to it.

3. **Check for uncommitted changes.** Run `git status` in system-doc. If there are uncommitted changes, warn the developer and ask if they want to commit first.

## Show diff summary

Run:
```bash
cd <system-doc-path> && git log origin/main..HEAD --oneline 2>/dev/null || git log main..HEAD --oneline
```

Display the summary:
```
Diff summary for story/$ARGUMENTS:
  <N> commits ahead of main
  <list of commit messages>
  <N> files changed
```

## Push with confirmation

Ask the developer to confirm the push. Then:

```bash
cd <system-doc-path> && git push -u origin story/$ARGUMENTS
```

## Output

```
✓ Diff summary: <N> files changed
✓ Pushed to origin/story/$ARGUMENTS
```
