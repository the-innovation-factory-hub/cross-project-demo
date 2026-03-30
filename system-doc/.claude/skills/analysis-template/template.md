# Analysis: `<component-name>` — PROJ-XXXX

<!-- This file is produced by the @analyst subagent and serves TWO purposes:
     1. INPUT for @architect during convergence (phase 1)
     2. IMPLEMENTATION BRIEF for the developer during phase 2
     It must be SELF-CONTAINED: a developer reading only this file should have everything needed to implement, without navigating the rest of the repo doc. -->

## Metadata

| Field | Value |
|---|---|
| **Story** | PROJ-XXXX |
| **Component** | `<component-name>` |
| **Iteration** | <!-- 1, 2, 3... --> |
| **Analyst** | @analyst subagent |
| **Date** | <!-- Auto-filled --> |
| **Status** | <!-- draft / validated --> |

## Story context

<!-- 2-3 sentences summarizing the story and why it matters. Copied/adapted from story.md so this file is self-contained. The developer should not need to open story.md to understand what they're building. -->

## Impact assessment

<!-- What changes are needed in this component. High-level summary before the details. -->

### Changes required

- <!-- e.g., New REST endpoint: GET /products/search -->
- <!-- e.g., New service: ProductSearchService -->

### No change needed

- <!-- e.g., Payment processing: not impacted -->

## Acceptance criteria (component-specific)

<!-- Numbered, testable. Derived from the story's AC but scoped to this component only. Each AC must be verifiable by the developer independently of other components. -->

1. <!-- e.g., (AC#1) GET /products/search?q={term} returns matching products ranked by relevance. -->
2. <!-- e.g., (AC#2) Results are paginated with cursor-based pagination, 20 items per page. -->

## Contracts

<!-- Embed the relevant contract details directly. Do NOT just link — the developer must be able to read this file standalone. -->

### Produced contracts (this component owns)

#### `<contract-name>` — proposed changes

<!-- The specific changes to the contract this component produces. Enough detail for implementation. -->

### Consumed contracts (this component depends on)

<!-- Relevant excerpts from contracts this component consumes, if impacted by the story. -->

## Technical context

<!-- Implementation-relevant details extracted from the component's code and documentation. -->

### Existing code to build on

<!-- Key files, classes, patterns in the current codebase. The @analyst reads the source code to find these. -->

- <!-- e.g., `ProductController.java` — add new search endpoint alongside existing CRUD endpoints -->

### Patterns to follow

- <!-- e.g., Controller -> Service -> Repository pattern (consistent with existing endpoints) -->

### Constraints

- <!-- e.g., Elasticsearch index "products" already exists with mapping for title, description, sku -->

## Implementation tasks

<!-- Ordered task list. Each task references the AC it fulfills. This is the developer's checklist during phase 2. -->

- [ ] **Task 1** (AC#1, AC#2) — <!-- Description -->
- [ ] **Task 2** (AC#1) — <!-- Description -->

## Tests to write

<!-- Specific tests that the implementation should include. -->

- **Unit:** <!-- e.g., ProductSearchService: pagination logic, empty results, special characters in query -->
- **Integration:** <!-- e.g., Full search flow with Testcontainers Elasticsearch -->
- **Contract:** <!-- e.g., OpenAPI spec validation against implemented endpoint -->

## References

<!-- Explicit links to source documents in the repo doc. For traceability. -->

- [Source: stories/PROJ-XXXX/story.md]
- [Source: stories/PROJ-XXXX/architecture.md]
- [Source: contracts/<contract>/README.md]
- [Source: components/<component>/implementation.md]

## Questions for architect / developer

<!-- Open questions that the @analyst could not resolve alone. Empty when status is "validated". -->
