---
name: implement-slice
description: Use when implementing any backlog story or spec slice, before writing code. Enforces reading the spec/ADRs/schema/rules first, staying in scope, planning tests to avoid sprawl, and verifying against the definition of done before claiming completion.
---

# Implement a Slice

The disciplined loop for building one slice. Do not skip steps. Create a todo per numbered step.

## 1. Read before touching code

Read, in order:
1. The slice's spec (`docs/specs/.../<ID>.md`). If none exists, STOP and write one via `write-spec`.
2. Every ADR the spec lists in Depends on (`docs/decisions/adr/`).
3. Any `packages/` contract the slice produces or consumes.
4. `GLOSSARY.md` for every domain term you will use.
5. `.claude/rules/`: at minimum [coding-standards](../../../.claude/rules/coding-standards.md),
   [testing-standards](../../../.claude/rules/testing-standards.md), and the generated `<stack>-standards.md`.
6. The workstream's `AGENTS.md` and the root `AGENTS.md`.

Then inspect existing code/tests and follow established conventions.

## 2. State a plan

Briefly: the approach, which files you will touch (match the spec's Files to touch), any genuine blocker.
No blocker → proceed; don't ask approval for every edit.

## 3. Plan the tests FIRST (anti-sprawl)

Before writing code or tests, list the slice's named behaviours (happy + named edges + failures + idempotency).
Collapse any that share a code path and differ only by input value into ONE parameterised behaviour
(testing-standards TST-023/024) — "id=1 vs id=999" or "null vs empty" is one behaviour, not several. For each
remaining behaviour, locate the feature's existing tests and classify it:
- **already covered** → extend/adjust the existing test, do not add a parallel one;
- **same path, new data** → parameterise the existing test with the new input;
- **new code path** (branch / state transition / error type / access rule) → write exactly one new test.

State this classification explicitly before writing. Slow (integration/e2e) behaviour folds into the existing
journey, never a new per-slice journey. This plan is the budget — one test per behaviour (TST-001/020/030).

## 4. Implement — in scope only

- Only this slice. No future features, no unrelated refactors. Honour the out-of-scope list.
- Write the test first, watch it fail, then minimal code to pass (TDD). Derive data shapes from `packages/`.
- Obey coding-standards: self-documenting names, almost no comments (never a spec/ticket ID or filename header
  in one), files under 300 lines, no duplication, extract shared logic at the rule of three.

## 5. Verify (evidence, not assertion)

- Run the spec's Verification commands — all pass.
- Run lint + type + test for the stack.
- Walk the [definition-of-done](../../../.claude/rules/definition-of-done.md) checklist explicitly.
- Then use the `verify-slice` skill for the full gate.

## 6. Sync memory, report & commit

- Invoke `sync-living-docs` to route any fresh-agent-necessary fact to its one home (present-tense, not a log).
- Report: what changed, design decisions, the checks you ran WITH their output, what you skipped and why,
  known limitations, next backlog item. Never claim passing/done without the output.
- Commit the verified slice. Do not start the next unless asked.

## Red flags (stop and re-read)

- "I'll add this related thing too" → out of scope.
- "The schema probably looks like…" → read it.
- "I'll add a fresh test file for this change" → extend the existing test if it's the same behaviour.
- "It should pass" → run it and show output.
