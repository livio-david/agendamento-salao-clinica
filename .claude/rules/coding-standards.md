# Coding Standards (always on)

Imperative directives for all code in this repo. Enforced by lint/type/test + review. No prose, no tutorials —
the stack-specific `setup-best-practices`-generated rules extend these with layer rules. Keep code boring and
navigable. Professional, not AI-slop.

---

## Naming & structure (STR)

- [STR-001] MUST use self-documenting names; names carry the meaning that comments would.
- [STR-002] MUST name higher in the call hierarchy shorter; lower = longer, more descriptive.
- [STR-003] MUST NOT use magic numbers or strings — name every hardcoded value (limits, intervals, statuses).
- [STR-004] MUST keep each function doing one thing. If "and" describes it, split it.
- [STR-005] MUST NOT use boolean parameters that select behaviour — split into two functions.
- [STR-006] MUST keep one module/type per file; put technical detail deep, business logic at the top.
- [STR-007] MUST create a named type/alias for any non-trivial domain shape — no inline anonymous shapes.

## File & function size (SIZE)

- [SIZE-001] MUST keep files under 300 lines — split a larger file by responsibility, not by layer.
- [SIZE-002] MUST keep functions short enough to read without scrolling; extract a well-named helper otherwise.
- [SIZE-003] MUST maintain one abstraction level per function — do not mix low-level checks with orchestration.

## Comments (CMT)

- [CMT-001] DEFAULT is NO comment. Names, types, and structure carry meaning. A comment is a last resort.
- [CMT-002] A comment is allowed ONLY for a non-obvious WHY a reader cannot recover from the code: a hidden
  constraint, an external-bug workaround, a subtle invariant, a precision note (units, null semantics). One line.
- [CMT-003] MUST NOT write WHAT-comments, docstrings restating a signature, or section dividers.
- [CMT-004] NEVER put a spec/ticket ID, a filename/module header, or change history ("was X, now Y") in a comment.
- [CMT-005] MUST delete a stale comment rather than rewrite it; when touching code, remove comments that fail CMT-002.

## Reuse & DRY (DRY)

- [DRY-001] MUST NOT leave duplicated logic. Factor it out.
- [DRY-002] MUST extract shared logic to a `shared/` (or equivalent) module only when 3+ features consume it
  (rule of three) and it is stable — not for speculative future reuse.
- [DRY-003] MUST give shared code a single responsibility and a narrow public API; organise shared by
  capability (`auth`, `search`), never by type (`utils`, `helpers`) dumping grounds.
- [DRY-004] MUST NOT make `shared/` depend on a feature — shared depends on nothing feature-specific.

## Module structure & dependencies (ARC)

- [ARC-001] MUST organise code by feature/domain, with thin internal layers inside each feature.
- [ARC-002] MUST keep dependency flow inward only: entry points → services → adapters/repositories.
- [ARC-003] MUST route cross-module access through a module's public API — no deep imports of internals.
- [ARC-004] MUST NOT create circular dependencies between modules.
- [ARC-005] MUST validate external input at the boundary; handle timeouts/retries/errors deliberately, never swallow.

## Contracts & safety (SAFE)

- [SAFE-001] MUST define inter-component data shapes only in `packages/` schemas; code derives, never redefines.
  If code and schema disagree, fix the code.
- [SAFE-002] MUST NOT model a value as unknown with a guess — use an explicit null/absent + a recorded failure.
- [SAFE-003] NEVER put secrets, credentials, or prod URLs in code. Env/secret manager only; `.env` is gitignored.
- [SAFE-004] MUST keep background work idempotent — a retry never duplicates a record, event, or side effect.

Per-language tooling and layer rules are added by `setup-best-practices` as `<stack>-standards.md`.
All checks MUST pass before a slice is done (see [definition-of-done.md](./definition-of-done.md)).
