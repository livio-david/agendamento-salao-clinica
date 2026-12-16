---
name: discover-feature
description: Use when a new feature or epic idea needs to be understood, researched, and shaped into the backlog BEFORE a spec exists — the gap between bootstrap-project (whole project, once) and write-spec (shapes an already-grounded story). Runs a gated pipeline — orient, interview, research (Perplexity/Exa/ctx7/web + the existing codebase), explore approaches, then route the outcome into BACKLOG/requirements/ADR and hand off to write-spec. Does NOT write the spec itself.
---

# Discover a Feature

Turn a raw feature or epic idea for an already-bootstrapped project into a grounded, researched backlog entry
that `write-spec` can pick up. Five gated phases. Each phase ends by showing the human its artifact and WAITING
for approval before the next — a wrong assumption is cheap to fix at a gate and expensive once it hardens into a
spec. Create a todo per phase.

This skill ends where `write-spec` begins. It produces understanding + a decision + backlog rows (and an ADR if
one is warranted). It does NOT write the spec — `write-spec` owns that single responsibility.

## Phase 1 — Orient (silent)

Ground yourself in what already exists before asking anything. Read: root `AGENTS.md` (+ the relevant
`apps/<ws>/AGENTS.md` if multi-workstream), `docs/architecture/ARCHITECTURE.md` (and `DATA_MODEL.md` if present),
`GLOSSARY.md`, `docs/backlog/BACKLOG.md`, and the most recent specs/ADRs touching this area. Do not narrate the
read; let it sharpen your questions. In one or two sentences, state where this feature lands and what it most
plausibly touches. → Confirm that framing, then interview.

## Phase 2 — Interview

Elicit the idea per [references/discovery-handbook.md](references/discovery-handbook.md): the problem and who has
it, current behaviour, the shape of the change, scope + explicit non-goals, integration points, and data impact.
One question at a time, each paired with your recommended answer and a one-line why. Do NOT re-ask what Phase 1
already told you — confirm it instead. Run the decomposition check (if the idea is several independent
subsystems, flag it and propose splitting before going deeper) and push back on scope (YAGNI). Produce a written
intent summary. → Show it, get approval.

## Phase 3 — Research

Research both directions, then write ONE dated note to `docs/research/<feature>-discovery.md`:

- **External** — current best practice / prior art / library capabilities via the tool ladder in
  [the research how-to](../setup-best-practices/references/research-howto.md) (Perplexity → Exa → ctx7 →
  WebSearch). State which tool you used. Never fabricate.
- **Codebase** — how the touched area works TODAY. Describe what exists, not what should exist. Map each
  relevant concern with the reuse/modify/delete/new table in the discovery handbook; cite `file:line`.

→ Show the findings, get approval.

## Phase 4 — Explore approaches

Present 2–3 approaches with trade-offs (see the handbook). The first must keep the existing architecture and
make the smallest correct change; propose broader ones only when a real requirement justifies the cost. Lead with
your recommendation and why. Let the human choose. If the chosen approach carries a consequential decision
(multiple plausible options, costly to reverse, affects interfaces/data/deployment/security), record it now with
the `write-adr` skill. → Show the chosen approach (+ ADR if written), get approval.

## Phase 5 — Route to the backlog

Add or update rows in `docs/backlog/BACKLOG.md`: a new epic if warranted, stories with stable IDs and observable
AC summaries (per spec-standards), sliced small enough to review in one pass. Touch `docs/product/REQUIREMENTS.md`
or `docs/roadmap/DELIVERY_SCOPES.md` ONLY if this feature genuinely changes them. Run `sync-living-docs` so every
edit is present-tense and routed to its one home — never a changelog line. → Show the backlog diff, get approval.

## Close

Point the human at `write-spec` for the first (lowest-numbered, dependencies-met) new story, then the per-slice
loop. Do NOT write the spec yourself.

## Guardrails

- Never skip a gate. Never fabricate research — state the tool used; unknown stays unknown.
- Never write the spec — hand off to `write-spec`. Never expand scope past the approved intent summary.
- Keep every generated doc present-tense and short; route facts via `sync-living-docs`.
- Describe the codebase as it IS; requirements and solutions belong to later phases.
