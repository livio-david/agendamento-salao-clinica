# Doc-seeding recipe

How `bootstrap-project` phase 6 fills the doc stack from the approved interview + research. Seed the vision and
a first backlog — NOT detailed specs (those are written just-in-time per slice by `write-spec`). Apply the
"necessary, not everything" litmus throughout.

## PRODUCT_VISION.md (`docs/product/`)

One page: what the product is, who it serves, the problem, the core value, and the single success measure.
Present tense. No roadmap detail here.

## REQUIREMENTS.md (`docs/product/`)

Functional requirements (what it must do) + quality requirements (performance, reliability, security as they
actually matter here) + assumptions + explicit non-goals. Observable statements, not tasks.

## DELIVERY_SCOPES.md (`docs/roadmap/`)

Phased scopes with release gates. Phase 1 = the smallest thing that delivers the core value. Later phases
named but not detailed. Each phase has an exit gate (what must be true to move on).

## ARCHITECTURE.md (`docs/architecture/`)

The components, their boundaries (what each owns and must NOT do), and the scalability model — at the level
needed to make design decisions. For multi-workstream, include the boundary table. Present tense.

## DATA_MODEL.md (`docs/architecture/`) — only if data-bearing

The entity backbone and the relationships between entities, plus any invariants that keep the data honest. If
the project holds/produces data with meaningful shapes, also note which records need `packages/` schemas.

## BACKLOG.md (`docs/backlog/`)

The first epics → stories with stable IDs (pick a short prefix per epic) and observable AC summaries. Enough to
start slice 1; do not pre-write every story. One table per epic (see the stub's shape).

## ADR-0001

Already written in phase 3 (stack). Confirm its index row exists.

## Close

Point the human at `setup-best-practices` as the next step. Run `sync-living-docs` to confirm every seeded doc
reads present-tense and nothing duplicates another.
