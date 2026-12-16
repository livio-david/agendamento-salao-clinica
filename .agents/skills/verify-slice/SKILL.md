---
name: verify-slice
description: Use before claiming any slice is done, fixed, or passing, and before committing. Runs the slice's verification and the definition-of-done checklist, enforces the test-traceability and anti-sprawl gate, and requires real command output as evidence.
---

# Verify a Slice

Evidence before assertions. This skill produces the proof that a slice is actually done. Never claim
completion without running it. Create a todo per step.

## 1. Re-read the target

Open the slice's spec — its Acceptance criteria and Verification commands blocks — and
[definition-of-done.md](../../../.claude/rules/definition-of-done.md).

## 2. Run, capture, report

For each check, run it and capture the ACTUAL output:
1. The spec's Verification commands block (every command).
2. Stack lint + type + test.
3. Contract re-validation: any emitted inter-component record validates against `packages/` schemas.

Report each as PASS/FAIL with the output. A check you could not run is reported with the reason — never
silently skipped, never assumed.

## 3. The test gate (AC-traceability + anti-sprawl)

Enumerate the slice's named behaviours (happy + named edges + failures + idempotency). Then:
- **Traceability:** every test maps to exactly one named behaviour, and every named behaviour has a test.
  A test with no named behaviour → flag for deletion. An uncovered behaviour → a gap.
- **Over-granularity:** classify the behaviours — are any two the SAME code path with different input values
  (null/empty/whitespace; id=1 vs id=999; 0 vs 100 items)? If so, they are one behaviour: merge their tests
  into one parameterised test (testing-standards TST-023/024, spec-standards AC-007). Only a different branch,
  state transition, error type, or access rule earns a separate test.
- **Anti-sprawl:** a new test whose purpose duplicates an existing test's → should have extended it; flag for
  merge. An integration/e2e test re-exercising a journey already covered → should have folded in; flag.
- Confirm no banned shallow patterns (testing-standards TST-010/011).

## 4. Walk the checklist

Go through every numbered item in the definition of done. For each, state whether it holds and how you know.
Pay special attention to: scope (nothing beyond the slice changed), no fabricated values, failures visible,
background work idempotent (run twice → no duplicates), no secrets staged, code-size + comment discipline.

## 5. Verdict

- All pass → state it plainly with the evidence; safe to commit.
- Anything fails → say so, show the failing output, fix it (if in scope) or surface it as a blocker. Do NOT
  report success.

## 6. Sync status before committing

Stale status is the mistake that recurs most. Update everything that tracks progress: the slice's Status in
its spec and its `docs/backlog/BACKLOG.md` row; the workstream index (multi-workstream: `docs/specs/<workstream>/README.md`); roadmap status if a phase advanced.
Then run `sync-living-docs` so the durable facts are homed present-tense.

## Red flags

- "Tests should pass" / "that looks right" → run it, paste the output.
- "I edited the files so it's done" → editing ≠ verified.
- Skipping a check and not mentioning it → forbidden; report every skip.
