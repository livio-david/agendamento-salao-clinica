# Documentation

Spec-driven delivery docs. Read in this order; each layer answers a different question.

## Layer 1 — Discovery (what / why)

- `product/PRODUCT_VISION.md` — one-page canonical summary of the product. *(seeded by bootstrap)*
- `product/REQUIREMENTS.md` — functional + quality requirements, assumptions, non-goals. *(seeded by bootstrap)*
- `roadmap/DELIVERY_SCOPES.md` — phased scopes & release gates. *(seeded by bootstrap)*

## Layer 2 — Spec (how)

- `architecture/ARCHITECTURE.md` — components, boundaries, scalability model. *(seeded by bootstrap)*
- `architecture/DATA_MODEL.md` — the entity backbone. *(seeded only if the project is data-bearing)*
- `decisions/adr/` — Architecture Decision Records. Immutable; a changed decision gets a new superseding ADR.
  Template: `decisions/adr/TEMPLATE.md`. Index: `decisions/adr/README.md`.

## Layer 3 — Execution (agent-ready)

- `backlog/BACKLOG.md` — epics/stories with stable IDs & acceptance criteria.
- `specs/` — per-slice specs (single-app: `specs/<ID>.md`; multi-workstream: `specs/<workstream>/`).
- `specs/SPEC_TEMPLATE.md` — the template every spec follows.

## Supporting

- `risks/RISK_REGISTER.md` — product/data/operational risks.
- `decisions/OPEN_DECISIONS.md` — unresolved decisions.
- `research/` — dated research notes the skills write (stack practices, domain findings).

## Contracts (code, not prose)

- `packages/` — JSON Schema when the project uses cross-component contracts. Docs describe; schemas define.
  See `packages/SCHEMA_GUIDE.md`.
