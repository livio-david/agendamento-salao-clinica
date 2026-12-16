# Scaffold recipes

How `bootstrap-project` phase 5 scaffolds to fit the project's size. Create only what the size justifies —
a small idea must NOT get a heavy monorepo (anti-ceremony).

## Decide: single-app or multi-workstream?

- **Single-app** — one deployable/service/app, one team-of-one mental model, no internal contract boundary
  between cooperating components. (A CLI tool, one web app, one API, one script.)
- **Multi-workstream** — two or more components that are developed and reasoned about separately and exchange
  records (e.g. a producer and a consumer, or backend + frontend + worker).

When unsure, choose single-app — splitting later is cheap; premature `apps/*` ceremony is not.

## Single-app layout

```
src/                 # feature modules with thin internal layers (see coding-standards ARC)
tests/               # behaviour tests
docs/specs/<ID>.md   # specs live flat — no workstream subfolders
AGENTS.md            # one root AGENTS.md; no per-workstream files
```

- No `apps/`. No `packages/` schemas unless an internal contract genuinely appears later.
- `start-workstream` runs in its degraded single-app mode (orient + state the one boundary).

## Multi-workstream layout

```
apps/<ws>/           # each workstream: its own src/tests + an AGENTS.md that ADDS to root
apps/<ws>/AGENTS.md  # workstream rules (root wins on conflict)
packages/            # JSON Schema contracts — only if components exchange records
docs/specs/<ws>/     # per-workstream spec folders, each with a README index
```

- Add `packages/<record>.schema.json` only for records that cross a component boundary (see SCHEMA_GUIDE).
- Root `AGENTS.md` repo-map section is filled to match whatever was actually created.

## After scaffolding

Update the root `AGENTS.md` "Repo map" to the real tree (remove the placeholder), via `sync-living-docs`.
