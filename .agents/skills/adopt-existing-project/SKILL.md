---
name: adopt-existing-project
description: Use once in a repo that already has code but no spec-driven docs/skills set up — the brownfield counterpart to bootstrap-project. Runs a gated pipeline — read-only survey of the existing code, confirm the detected profile, derive baseline docs + ADR-0001 from evidence, seed a thin backlog for NEW work only — then hands off to the per-slice loop. Does NOT retro-spec existing behaviour or change existing files during the survey.
---

# Adopt an Existing Project

Bring spec-driven discipline to a codebase that already exists but has no specs/docs/rules yet. This is the
brownfield counterpart to `bootstrap-project`: instead of inventing a project from an idea, you survey what is
already there and anchor it, so every NEW feature runs the spec-driven loop. Four gated phases. Each ends by
showing the human its artifact and WAITING for approval before the next. Create a todo per phase.

**The one rule that shapes everything:** do NOT retro-spec what is already built. The code is the source of
truth for existing behaviour. You capture a thin baseline and spec only the work going forward.

## Phase 1 — Survey (read-only, change nothing)

Scan the repo and build a profile from evidence. Touch no existing file in this phase. Detect:
- **Stack** — languages, frameworks, runtime, package manifests, versions.
- **Architecture & boundaries** — the module/service layout, entry points, what talks to what, single-app vs
  multi-component.
- **Conventions** — naming, file organisation, layering, error handling, as the code actually does them.
- **Tests & CI** — test runner, where tests live, lint/type/format tools, CI checks.
- **Data model** — entities and invariants inferred from migrations/schemas (if data-bearing).

Delegate noisy globbing/grepping/reading to subagents; keep only a compact profile. Cite `file:line` for each
claim; a claim with no citation is a guess — drop it or list it as unknown. → Show the profile, get approval.

## Phase 2 — Confirm the profile (interview only the gaps)

Interview the human ONLY about what the code cannot reveal — product purpose and the job it does, business
rules, planned direction or migrations, and any boundary the code does not make obvious. One question at a time,
each paired with your recommended answer and a one-line why. Do not ask about anything Phase 1 already
established; confirm it instead. → Show the corrected profile, get approval.

## Phase 3 — Baseline from evidence (never invent)

Write the thin anchor docs, every statement traceable to the survey or the confirmed interview. Invent no
standard, convention, or value the repo does not actually exhibit; unknown stays unknown.
- Fill root `AGENTS.md` "What this is" + "Repo map" to the real tree; confirm the Hard guardrails read true.
- Write `docs/architecture/ARCHITECTURE.md` describing the system AS IT IS NOW (components, boundaries). Add
  `docs/architecture/DATA_MODEL.md` only if data-bearing.
- Fill `GLOSSARY.md` with the project's real vocabulary (terms passing the 20-session litmus).
- Write **ADR-0001** via the `write-adr` skill documenting the EXISTING stack as the adopted baseline — Context
  = "adopted from an existing codebase", Decision = the stack as-is. It is a record of reality, not a greenfield
  choice.

Route every edit through `sync-living-docs` so docs stay present-tense — no changelog lines. → Show the baseline
docs + ADR-0001, get approval.

## Phase 4 — Seed a thin backlog for NEW work only

Add `docs/backlog/BACKLOG.md` rows for the work going forward — the features/changes the human actually wants
next. Do NOT create retro-specs or backlog rows for already-built behaviour. If the human wants a risky existing
area documented before changing it, capture that as one explicit backlog item, not a blanket inventory.
→ Show the backlog, get approval.

## Close

Point the human at `setup-best-practices` to generate `.claude/rules/<stack>-standards.md` FROM the detected
conventions (reuse, do not reinvent, that skill). Then the per-slice loop for each new feature: `discover-feature` (understand + research a new
idea) → `write-spec` → `implement-slice` → `verify-slice` → `sync-living-docs` → commit.

**Brownfield specs carry three extra things** (remind the human, enforced later in `write-spec`): the integration
points the change touches, the invariants that must NOT change in adjacent code, and regression acceptance
criteria asserting existing behaviour still holds.

## Guardrails

- Never skip a gate. Phase 1 changes no existing file. Never fabricate — every baseline fact traces to evidence.
- Never retro-spec existing behaviour; spec only work going forward. Coverage expands where you next work.
- Reuse `setup-best-practices` (rules), `write-adr` (ADR-0001), `discover-feature`/`write-spec` (new features),
  `sync-living-docs` (present-tense docs). Add nothing those already own.
