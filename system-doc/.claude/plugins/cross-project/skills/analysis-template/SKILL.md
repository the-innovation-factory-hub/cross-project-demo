---
name: analysis-template
description: Template and formatting rules for component analysis files. Injected into @analyst to produce self-contained analyses.
user-invocable: false
---

# Analysis template

The analysis file serves TWO purposes:
1. **Input for @architect** during convergence (Phase 1)
2. **Implementation brief** for the developer during Phase 2

It must be **self-contained**: a developer reading only this file should have everything needed to implement, without navigating the rest of the repo doc.

## Template location

The full template is in `${CLAUDE_SKILL_DIR}/template.md`. Use it as the structure for every analysis you produce.

## Mandatory sections

Every analysis MUST include all of these sections:

1. **Metadata** — Story ID, component, iteration, date, status.
2. **Story context** — 2-3 sentences summarizing the story and why it matters. Copied/adapted from story.md.
3. **Impact assessment** — What changes are needed and what is NOT impacted.
4. **Acceptance criteria** — Numbered, testable, scoped to this component only.
5. **Contracts** — Embed the relevant contract details directly (not just links).
6. **Technical context** — Existing code to build on, patterns to follow, constraints.
7. **Implementation tasks** — Ordered checklist, each referencing an AC.
8. **Tests to write** — Unit, integration, contract tests.
9. **References** — Explicit `[Source: path/to/file]` links for traceability.
10. **Questions** — Open points for architect or developer.

## Key rules

- **Embed, don't link.** Contract details, code patterns, and constraints must be written directly in the analysis. The developer should never need to open another file.
- **Read the real code.** Use Grep, Glob, and Read to examine the component's source code. Base your analysis on the actual code, not just the documentation.
- **Number acceptance criteria.** Use (AC#1), (AC#2), etc. Tasks reference these numbers.
- **Be specific about files.** Name the exact files, classes, and methods to modify or create.
- **Flag unknowns.** If you cannot determine something, add it to "Questions" rather than guessing.
