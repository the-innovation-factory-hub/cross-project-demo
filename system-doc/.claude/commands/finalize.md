---
name: finalize
description: Merge the story branch to main, update contracts, clean up. Run from system-doc repo.
disable-model-invocation: true
argument-hint: "PROJ-XXXX"
allowed-tools: Read, Glob, Grep, Bash
---

# Finalize story: $ARGUMENTS

You are running `/finalize $ARGUMENTS`. This command merges the story branch into main and cleans up.

## Pre-checks

1. **Verify system-doc.** Check for `system/overview.md`.

2. **Verify branch.** Ensure system-doc is on branch `story/$ARGUMENTS`:
   ```bash
   cd <system-doc-path> && git checkout story/$ARGUMENTS
   ```

3. **Check for uncommitted changes.** If there are uncommitted changes, warn and stop.

4. **Check architecture status.** Read `stories/$ARGUMENTS/architecture.md` and verify the status is `validated` or `implementing`. Warn if it's still `draft` or `in-review`.

5. **Check for conflicts with main.** Do a dry-run merge:
   ```bash
   cd <system-doc-path> && git fetch origin && git merge-tree $(git merge-base main story/$ARGUMENTS) main story/$ARGUMENTS
   ```
   Or attempt:
   ```bash
   git checkout main && git merge --no-commit --no-ff story/$ARGUMENTS
   ```
   If conflicts exist, abort and report them. The developer must resolve conflicts manually.
   ```bash
   git merge --abort
   git checkout story/$ARGUMENTS
   ```

## Confirmation

Display a summary of what will happen:

```
Finalizing story/$ARGUMENTS:
  Branch: story/$ARGUMENTS → main
  Commits: <N> commits to merge
  Files changed: <N>
  Contracts updated: <list or "none">

⚠ This will merge to main and delete the story branch.
→ Confirm? (yes/no)
```

Wait for the developer to confirm before proceeding.

## Merge

```bash
cd <system-doc-path>
git checkout main
git merge --no-ff story/$ARGUMENTS -m "[$ARGUMENTS] finalize: contracts updated, merged to main"
```

## Clean up

Delete the story branch:
```bash
git branch -d story/$ARGUMENTS
```

If the branch has a remote:
```bash
git push origin --delete story/$ARGUMENTS 2>/dev/null || true
```

## Push (with confirmation)

```
→ Push to remote? (yes/no)
```

If confirmed:
```bash
git push origin main
```

## Output

```
✓ Integration verified
✓ Branch story/$ARGUMENTS merged to main
✓ Contracts updated in contracts/
✓ Branch cleaned up
✓ Committed: [$ARGUMENTS] finalize: contracts updated, merged to main
```
