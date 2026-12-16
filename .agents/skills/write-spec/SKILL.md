---
name: write-spec
description: Use when a backlog story needs a detailed, agent-ready spec before implementation. Specs are written just-in-time per slice. Produces a spec that follows the template, references ADRs/schema/glossary, and ends with runnable verification.
---

# Write a Spec

Turn a backlog row into an agent-ready, dual-purpose spec. The spec precedes code and doubles as the
implementation prompt. Create a todo per step.

## 1. Ground the spec

- Read the backlog row in `docs/backlog/BACKLOG.md` for the story's ID, priority, and AC summary.
- Read `docs/specs/SPEC_TEMPLATE.md` — follow its shape exactly.
- Read the relevant ADRs, `packages/` contracts, `GLOSSARY.md`, and the rules in `.claude/rules/`
  ([spec-standards](../../../.claude/rules/spec-standards.md), [testing-standards](../../../.claude/rules/testing-standards.md),
  [coding-standards](../../../.claude/rules/coding-standards.md)). The spec references these; it does not restate them.

## 2. Keep it one reviewable slice

If the story is too big to review in one pass, split it into numbered sub-slices and write the first.
One task = one output + one dependency chain + one verification step.

## 3. Write every section

Objective · Scope (incl. explicit out-of-scope) · Behaviour/requirements (numbered, observable; implementation
detail goes here) · Contracts (point to schema) · Edge cases & failure behaviour · Acceptance criteria ·
Verification commands · Files to touch.

## 4. Write descriptive acceptance criteria

Each AC answers: what must be true when this is done? Make it observable and unambiguous — name the specific
file, component, URL, field, ADR, or invariant. Avoid "correctly/properly/as expected". One behaviour per item.
Cover every unhappy path. **ACs map 1:1 to the tests the behaviour budget allows** (testing-standards TST-001):
one AC → one test. If the slice extends an existing feature, note which ACs are already covered by existing
tests (extend them) versus new (one new test each).

## 5. Make it verifiable

End with a Verification commands block an agent can run so "all pass" = "done". Exact, runnable, no
placeholders. If you cannot write it, you do not understand the slice — go back to step 1.

## 5b. Brownfield extras (existing codebase only)

If the slice changes an area that already has behaviour, also capture: the integration points it touches, the
invariants that must NOT change in adjacent code (in Out of scope), and regression ACs asserting the existing
behaviour still holds. These stop a new feature from silently breaking what already works.

## 6. Save & link

- Single-app: `docs/specs/<ID>.md`. Multi-workstream: `docs/specs/<workstream>/<ID>.md`.
- Update the backlog row's Spec link and, if multi-workstream, the status in `docs/specs/<workstream>/README.md`.

Use glossary terms throughout. Honour the data-model invariants in any data-touching behaviour.
