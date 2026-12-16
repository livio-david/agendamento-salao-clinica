---
name: sync-living-docs
description: Use when a slice landed or a convention changed, to persist only the facts a fresh-context agent needs and route each to its one home. Keeps AGENTS.md, README, and architecture docs present-tense — never a changelog or backlog.
---

# Sync Living Docs

Keep the project's living memory current and minimal, so a fresh-context agent knows what already exists
without re-reading everything. Most "updates" do NOT belong in `AGENTS.md`. Follow
[agents-md-standards.md](../../../.claude/rules/agents-md-standards.md).

## 1. Gate: is the fact worth persisting?

For each thing you learned this slice, ask: **would a fresh-context agent fail or waste time without it in 20
sessions?** If no → persist nothing. If the code/tests already make it obvious, or it is transient → persist
nothing. Only durable, non-obvious, fresh-agent-necessary facts continue.

## 2. Route to the single home

Send each surviving fact to exactly one home — see [references/routing-table.md](references/routing-table.md):

- WHY / trade-off → an ADR (via `write-adr`).
- HOW it works now → `docs/architecture/ARCHITECTURE.md` (+ `DATA_MODEL.md` / `packages/` for data shapes).
- WHAT shipped / status → `docs/backlog/BACKLOG.md` + spec Status.
- A standard → `.claude/rules/`. A term → `GLOSSARY.md`.
- A command / convention / gotcha / new-doc pointer → the right `AGENTS.md`.
- Evident from code, or transient → nowhere.

Never duplicate a fact across files; link instead. Make the doc edit in the SAME change as the code.

## 3. Hard guardrail — present tense, not a changelog

`AGENTS.md`, `README.md`, and architecture docs describe how the system IS now. NEVER turn them into a
changelog or backlog: no "added/now/changed", no dated entries, no spec/ticket IDs as log lines. The changelog
is git history; the backlog is `BACKLOG.md`. REPLACE superseded wording in place — do not append beside it.

## 4. Keep it short

Each file ≤ ~150 lines. Prune low-value lines as you edit. If removing a line would not cause a fresh agent to
make a mistake it would otherwise avoid, delete it.

## 5. Self-check

Re-read each file you edited. Rewrite or delete any line where ANY of these is true (all are changelog tells):
- it contains a date, or a spec/ticket ID used as a log entry;
- it starts with "added", "now", "changed", "fixed", "updated", or "removed" describing a change;
- it reads "here's what happened" instead of "here's how it works";
- the same fact now lives in two files (violates AMD-021).

Example — BAD: "The API now returns 200 for an invalid email (changed from 400)." → GOOD: "The API returns
200 for an invalid email." Confirm no fact lives in two places.

## Red flags

- "Add a note so we remember we did X" → that's a changelog; it belongs in git/specs, not here.
- "Document the decision's rationale here" → that's an ADR.
- "Explain what this file does" → the code already does; delete.
- The file got longer and nothing got removed → you probably bloated it; re-check step 1.
