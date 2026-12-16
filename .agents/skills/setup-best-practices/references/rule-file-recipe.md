# Rule-file generation recipe

How to turn research findings into an enforced `.claude/rules/<stack>-standards.md`. Output shape matches the
built-in standards: imperative ID-tagged directives, ≤ ~120 lines, no prose, no tutorial code.

## Every generated file inherits the four non-negotiable groups

The base `coding-standards.md` already carries these; the stack file RESTATES only the stack-specific form of
each, never the generic rule:
1. **Comments** — never a spec/ticket ID or filename header; comment only a non-obvious WHY.
2. **File/function size** — a concrete line threshold for this language (default 300) + one-thing functions.
3. **Reuse/DRY** — extract to shared at the rule of three; no duplication; narrow public API.
4. **Structure** — feature modules + thin layers; inward-only dependencies; access via public API.

## Then add the stack's layer rules (from research)

Research the chosen element (per `research-howto.md`) and encode its current conventions as `MUST`/`MUST NOT`
directives. Illustrative shape (verify each against current docs — do not copy blindly):

- **Python / FastAPI** — `[PY-*]`: `src/` layout; thin routers → services → repositories → schemas; Pydantic
  v2 for I/O DTOs only; dependency injection for settings/DB/auth; ruff (format+lint) + mypy strict + pytest;
  migrations run as a separate step, never at app startup.
- **Next.js (App Router)** — `[WEB-*]`: Server Components by default; Client Components only for interactivity;
  fetch on the server, pass serialized data down; `loading.tsx`/`error.tsx`/`not-found.tsx` per segment;
  cache intentionally (static vs per-request vs user-specific).
- **PostgreSQL** — `[DB-*]`: versioned migrations; backward-compatible rollout (add nullable → backfill →
  switch → drop later); migrations as a separate release step; no manual prod schema edits.

## Format rules

- ID-tag every directive (`[PREFIX-NNN]`), grouped under `## <Area>` headings.
- Imperative only: `MUST`, `MUST NOT`, `NEVER`, `ALWAYS`. No "why" prose, no code examples.
- ≤ ~120 lines. If longer, you are explaining — cut to directives.
- Link the dated research note in `docs/research/` for the reasoning (which stays out of the rule file).

## Also generate the tooling config

Produce the config the rules reference so lint/type/test run from day one (e.g. `pyproject.toml` ruff+mypy
sections; `eslint`/`vitest`/`tsconfig`). Config values come from the research, not memory.
