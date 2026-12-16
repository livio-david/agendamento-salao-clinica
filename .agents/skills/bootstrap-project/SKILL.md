---
name: bootstrap-project
description: Use once in an empty clone of this template to turn a project idea into a working spec-driven repo. Runs a gated pipeline — interview, research, stack decision (ADR-0001), constitution, adaptive scaffold, and seeded docs + backlog — each phase approved before the next.
---

# Bootstrap Project

Turn a project idea into a grounded, scaffolded, spec-driven repo. Six phases. Each phase ends by showing the
human its artifact and WAITING for approval before the next — a wrong early assumption is cheap to fix at a
gate and expensive afterwards. Create a todo per phase.

## Phase 1 — Interview

Elicit the idea per [references/interview-handbook.md](references/interview-handbook.md): what it is, who it's
for, why now, success/failure, prior art, current state, constraints, single-vs-multi shape, data. One question
at a time, each paired with your recommended answer and a one-line why. Produce a written intent summary.
→ Show it, get approval.

## Phase 2 — Research

Research the domain and candidate stacks using the available tool ladder in
[the research how-to](../setup-best-practices/references/research-howto.md). State which tool you used; write
dated findings to `docs/research/`. Never fabricate. → Show the findings + candidate stacks, get approval.

## Phase 3 — Stack decision + ADR-0001

Recommend a stack with reasons grounded in the research; let the human confirm or override. Then use the
`write-adr` skill to write `docs/decisions/adr/0001-technology-stack.md` and its index row.
→ Show ADR-0001, get approval.

## Phase 4 — Constitution

Fill the project's guardrails and vocabulary: write `GLOSSARY.md` from the interview (one entry per core term
that passes the 20-session litmus); confirm the root `AGENTS.md` Hard guardrails read true for this domain;
note any data invariants for `DATA_MODEL.md` (Phase 6). → Show the glossary + guardrails, get approval.

## Phase 5 — Adaptive scaffold

Ask single-app vs multi-workstream and scaffold per
[references/scaffold-recipes.md](references/scaffold-recipes.md). Create ONLY what the size justifies — a small
idea gets a flat `src/` + one `AGENTS.md`, never `apps/*`/`packages/`. Fill the root `AGENTS.md` "Repo map" to
the real tree (via `sync-living-docs`). → Show the tree, get approval.

## Phase 6 — Seed docs + backlog

Generate the vision/requirements/roadmap/architecture (+ data model if data-bearing) and a first-phase backlog
per [references/doc-seeding-recipe.md](references/doc-seeding-recipe.md). Seed vision + backlog, NOT detailed
specs (those come just-in-time via `write-spec`). Fill the root `AGENTS.md` "What this is" from the vision.
→ Show the seeded docs, get approval.

## Close

Point the human at `setup-best-practices` as the next step, then the per-slice loop (`start-workstream` →
`discover-feature` (new idea) → `write-spec` → `implement-slice` → `verify-slice` → `sync-living-docs` → commit).

## Guardrails

- Never skip a gate. Never scaffold ceremony a small idea doesn't need. Never fabricate research.
- Keep every generated doc present-tense and short; route facts via `sync-living-docs`.
