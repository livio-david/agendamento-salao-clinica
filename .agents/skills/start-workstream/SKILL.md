---
name: start-workstream
description: Use when beginning or resuming work on a workstream (or the whole project, if single-app). Orients the agent in the right docs, rules, and contracts and makes it state the boundary before any code.
---

# Start a Workstream

Run once when entering a workstream so you are grounded before touching code. Create a todo per step.

## 1. Orient — read in order

1. Root `AGENTS.md` — shared rules, guardrails, repo map.
2. Multi-workstream only: `apps/<workstream>/AGENTS.md` — workstream rules (root wins on conflict).
3. `docs/architecture/ARCHITECTURE.md` — what this workstream owns and what it must NOT do.
4. `docs/architecture/DATA_MODEL.md` (if present) + `GLOSSARY.md` — the shared backbone and vocabulary.
5. The spec index — single-app: `docs/backlog/BACKLOG.md`; multi-workstream: `docs/specs/<workstream>/README.md`.
6. `.claude/rules/README.md` — the standards index; read the rules relevant to this work.

## 2. State the boundary

In one or two sentences, say this workstream's hard boundary — what it owns versus what belongs elsewhere.
For a single-app project, state what the app does and the one guardrail most likely to be crossed. Getting
this wrong corrupts the architecture — say it back before coding.

## 3. Pick the next slice

From the index, take the lowest-numbered unbuilt slice whose dependencies are met. If it has an approved
spec, go to `implement-slice`. If it is only a backlog row, use `write-spec` first.

## 4. Confirm contracts

If the slice produces or consumes an inter-component record, open the relevant `packages/` schema now. You
derive types from it; you never invent them.

Do not scaffold or implement features for a slice whose spec is not approved.
