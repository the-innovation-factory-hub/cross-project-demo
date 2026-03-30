# CLAUDE.md — system-doc

This is the shared documentation repository for the cross-project workflow. It serves as the single source of truth for system architecture, inter-component contracts, and story coordination.

## Repository structure

```
system-doc/
├── system/          — System-level docs (overview, dependencies, conventions)
├── components/      — Per-component documentation (description.md, implementation.md)
├── contracts/       — Inter-component contracts (OpenAPI, schemas, message formats)
└── stories/         — Story working directories (created by /init-story)
```

## Cross-project plugin

The plugin at `.claude/plugins/cross-project/` provides the workflow commands:

| Command | Purpose |
|---|---|
| `/init-story PROJ-XXXX` | Initialize a story: branch, folder, templates |
| `/analyze PROJ-XXXX` | Run @analyst for the current component |
| `/push-analysis PROJ-XXXX` | Push the story branch after review |
| `/converge PROJ-XXXX` | Run @architect to synthesize analyses |
| `/implement PROJ-XXXX` | Load validated analysis for implementation |
| `/sync-docs` | Sync code reality back to documentation |
| `/finalize PROJ-XXXX` | Merge story branch to main, clean up |

## Conventions

- All framework files (commands, agents, skills, filenames, branches, commits) are in **English**.
- Document content (stories, analyses, descriptions) can be in **any language**.
- Commit messages follow the format: `[PROJ-XXXX] phase: description`.
- Branches follow the format: `story/PROJ-XXXX`.

## Adding a new component

1. Create `components/<name>/description.md` (external view: role, responsibilities, interfaces).
2. Create `components/<name>/implementation.md` (internal view: tech stack, patterns, modules).
3. Add the component to `system/overview.md` and `system/dependencies.md`.
4. If the component produces a contract, create `contracts/<name>/` with the spec file and a `README.md` (owner, consumers, changelog).

## Using from a component project

Open Claude Code in your component's project with:
```bash
claude --add-dir /path/to/system-doc
```

This makes all plugin commands, agents, and skills available in your session.
