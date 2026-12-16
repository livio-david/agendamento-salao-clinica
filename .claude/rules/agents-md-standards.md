# AGENTS.md Standards (always on)

How to keep `AGENTS.md`, `README.md`, and architecture docs healthy. The governing idea: these are a **short,
stable operating manual describing the present** — not a changelog, backlog, or wiki. Use the `sync-living-docs`
skill, which routes each learned fact to its one home.

---

## What belongs in AGENTS.md (AMD-IN)

- [AMD-001] Build/test/lint/run commands the agent should use.
- [AMD-002] Repo-specific conventions that differ from normal defaults (layout, naming, commit/PR rules).
- [AMD-003] Non-obvious quirks and gotchas not inferable from the code.
- [AMD-004] Verification expectations ("done" = …).
- [AMD-005] Pointers to deeper docs (ADRs, specs, rules, schema) — links, not copies.

## Not a changelog, not a backlog (AMD-PRESENT)

- [AMD-010] MUST write every doc in the present tense — how the system IS now.
- [AMD-011] NEVER write changelog lines: "added X", "now also handles Y", "changed from A to B", dated entries,
  or spec/ticket IDs as log lines. The changelog is git history; the backlog is `BACKLOG.md`.
- [AMD-012] MUST replace superseded wording in place — remove it, do not append beside it.
- [AMD-013] MUST keep each file short (≤ ~150 lines). If it drifts longer, prune low-value lines now.

## Route the fact to its one home (AMD-ROUTE)

Decide first: would a fresh-context agent fail or waste time without this fact in 20 sessions? If no, persist
nothing. If yes, write it in exactly one home:

| The fact is… | Home |
|---|---|
| WHY a design choice / trade-off was made | an ADR (`docs/decisions/adr/`, via `write-adr`) |
| HOW the system works now (component, boundary, flow) | `docs/architecture/ARCHITECTURE.md` |
| A data shape / entity relationship | `docs/architecture/DATA_MODEL.md` + `packages/` schema |
| WHAT shipped / slice status | `docs/backlog/BACKLOG.md` row + spec Status |
| A coding/testing standard | `.claude/rules/` |
| A domain term | `GLOSSARY.md` |
| A command, repo-specific convention, gotcha, or new-doc pointer | the right `AGENTS.md` |
| Already evident from the code | nowhere — delete it |
| Transient (true only for this task) | nowhere |

- [AMD-020] MUST make the doc edit in the SAME change as the convention/code it describes.
- [AMD-021] MUST route to the single home above — never duplicate the same fact across files; link instead.
- [AMD-022] MUST re-read each edited file after writing: if it reads like a log, fix it (AMD-010/011).

## Monorepo form (AMD-MONO)

- [AMD-030] Root `AGENTS.md` = always-relevant shared rules only. Push workstream detail into `apps/<ws>/AGENTS.md`,
  which only ADDS, never contradicts root.
