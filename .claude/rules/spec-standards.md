# Spec Standards (always on)

How every spec under `docs/specs/` is written. Specs precede code and double as the implementation prompt.
Follow `docs/specs/SPEC_TEMPLATE.md` exactly.

---

## Shape (SPEC)

- [SPEC-001] MUST follow the template sections: Objective · Scope (incl. explicit out-of-scope) · Behaviour/
  requirements (numbered, observable) · Contracts (by reference to `packages/`) · Edge cases & failure
  behaviour · Acceptance criteria · Verification commands · Files to touch.
- [SPEC-002] MUST keep each spec to one reviewable slice. Split a large story into numbered sub-slices; write the first.
- [SPEC-003] MUST name an explicit out-of-scope list — agents fill gaps, so bound them.
- [SPEC-004] MUST reference ADRs/schemas/glossary instead of restating them.

## Acceptance criteria (AC)

- [AC-001] MUST write each AC as an observable outcome, not a task. "Returns 404 with `{detail}` when id is
  unknown" is verifiable; "handle errors" is not.
- [AC-002] MUST name the specific file, component, field, URL shape, or invariant being checked — not "the page".
- [AC-003] MUST give every distinct error state and edge-case FAMILY its own AC item — but group variations of
  one behaviour (see AC-007), do not list each input value separately.
- [AC-004] MUST NOT use vague adjectives ("correctly", "properly", "as expected") — say what correct looks like.
- [AC-005] MUST keep one behaviour per AC; split anything with "and also".
- [AC-006] MUST make ACs map 1:1 to the tests the behaviour budget allows (see testing-standards TST-001).
- [AC-007] MUST NOT name trivial input variations as separate ACs when they exercise the same code path (null
  vs empty vs whitespace; id=1 vs id=999; unicode vs ascii). Group them into one AC covering the family
  ("rejects invalid input: null, empty, or whitespace") → one parameterised test. A new AC is justified only by
  a different code path: a new branch, state transition, error type, or access rule.

## Verification (VER)

- [VER-001] MUST end every spec with a Verification commands block: exact, runnable from the repo root or
  workstream dir, no placeholders. "All pass" = "done".
- [VER-002] MUST NOT write a spec you cannot give a runnable verification block — that means the slice is not
  understood yet.
