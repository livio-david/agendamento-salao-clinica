# Routing table — where each learned fact lives

The single-home decision matrix for `sync-living-docs`. One fact, one owner. Never duplicate a fact across
files; link instead.

## First gate: is it worth persisting at all?

Ask: **would a fresh-context agent fail or waste time without this fact in 20 sessions?**
- No → persist nothing.
- The code/tests already make it obvious → persist nothing (delete any doc line that restates code).
- True only for this task (transient) → persist nothing.
- Yes, and durable → route it below.

## The matrix

| The fact is… | Home | Notes |
|---|---|---|
| WHY a design choice / trade-off was made | an ADR in `docs/decisions/adr/` (via `write-adr`) | immutable; a change = new superseding ADR |
| HOW the system works now — a component, boundary, data flow | `docs/architecture/ARCHITECTURE.md` | present tense; replace superseded text |
| A data shape or entity relationship | `docs/architecture/DATA_MODEL.md` + `packages/` schema | schema is authoritative |
| WHAT shipped / a slice's status | `docs/backlog/BACKLOG.md` row + the spec's Status line | not a prose log |
| A coding/testing/stack standard | `.claude/rules/` | imperative directive form |
| A domain term or distinction | `GLOSSARY.md` | one entry per term |
| A command, repo-specific convention, gotcha, or pointer to a new deep doc | the right `AGENTS.md` (root or workstream) | ≤ ~150 lines; prune on edit |

## Hard guardrail — present tense, never a changelog/backlog

`AGENTS.md`, `README.md`, and architecture docs state how the system IS now. They are NOT a changelog or backlog.

- Forbidden in these files: "added X", "now also handles Y", "changed from A to B", dated entries, spec/ticket
  IDs used as log lines, a running list of what changed.
- The changelog is git history. The backlog is `BACKLOG.md`. The decision trail is the ADRs.
- On every edit: REPLACE superseded wording in place — never append beside it.

## Examples (event → home → entry)

- "We chose Postgres over SQLite for concurrent writes" → ADR (Decision + Consequences), not AGENTS.md.
- "The ingest service now exposes a `/health` endpoint" → ARCHITECTURE.md component description (present tense),
  not "added /health endpoint".
- "Run tests with `uv run pytest`" → root AGENTS.md Build/test/lint section (command).
- "A Thing has many Variants" → GLOSSARY.md + DATA_MODEL.md.
