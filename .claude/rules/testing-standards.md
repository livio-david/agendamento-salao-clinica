# Testing Standards (always on)

Imperative directives for all tests. Tests are specifications, not setup scripts. Few, meaningful tests beat
many shallow ones. Enforced in `implement-slice` (plan) and `verify-slice` (gate).

---

## The behaviour budget (TST-BUDGET)

- [TST-001] MUST write exactly one test per named behaviour of the slice. The budget IS: one per happy path +
  one per named edge case in the spec + one per failure behaviour + one per idempotency point (where
  background work exists). Nothing else.
- [TST-002] MUST tag every test with the behaviour/AC it covers in its name or a one-line `covers:` note.
  A test that cannot name a spec behaviour does not belong — add the behaviour to the spec or delete the test.
- [TST-003] MUST count a behaviour needing two assertions as one test, not two.

## Banned shallow patterns (TST-SHALLOW)

- [TST-010] MUST NOT write a test whose only assertion is "no exception", "not null", "length > 0", trivial
  equality on a fixture just built, or re-asserting a type the type checker already guarantees — unless tied to
  a specific documented contract or invariant.
- [TST-011] MUST NOT duplicate an assertion path already covered by another test.

## Extend, don't pile on (TST-SPRAWL)

- [TST-020] When a slice modifies or extends a feature that already has tests, MUST extend/adjust the existing
  test for that behaviour. Decision rule: same purpose/user-journey → edit the existing test; a genuinely new
  behaviour or branch → add one test for it.
- [TST-021] MUST NOT add a parallel test file/suite that re-covers a behaviour an existing suite already owns.
- [TST-022] MUST share code, not coverage: reuse fixtures/builders across tests; never copy a scenario to get
  a variant — parameterise or extend.
- [TST-023] MUST decide same-vs-new by whether the CODE PATH differs, not the input value. Same path, different
  data → one parameterised test (e.g. list with 0/1/100 items; id=1 vs id=999). Different path — a new branch,
  state transition, error type, or access rule → one new test. "Different id" alone is NOT a new behaviour.
- [TST-024] MUST group a family of input variations (null, empty, whitespace, too-long, bad-encoding) into ONE
  edge-case test with parameterised inputs — never one test per variation.

## Slow tests: consolidate by journey (TST-SLOW)

- [TST-030] MUST keep integration and end-to-end tests the smallest, most selective layer (test pyramid):
  a handful of critical "money/trust" journeys only.
- [TST-031] MUST group related assertions into ONE journey flow — one slow test per journey, never one per
  small change. Fold a new assertion into the existing journey that already exercises that behaviour.
- [TST-032] MUST push edge cases and branching logic DOWN to fast unit tests, not up into slow tests.

## Construction & isolation (TST-FORM)

- [TST-040] MUST extract test-data construction into helper/fixture builders — no inline blobs duplicated across tests.
- [TST-041] MUST name tests by behaviour, not implementation (`rejects_empty_input`, not `test_validate_2`).
- [TST-042] MUST mock only at external boundaries (network, clock, filesystem, third-party) — never internal logic.
- [TST-043] MUST keep unit tests deterministic — no live network; use fixtures/recorded responses. Live checks
  are marked integration and run separately.

## Contract tests (TST-CONTRACT)

- [TST-050] Any code producing an inter-component record MUST have a test re-validating it against `packages/`
  schemas. Any code consuming one MUST test rejection of a non-conformant record. These contract tests count
  as named behaviours: list them in the spec's ACs.

Optional adequacy check: a project MAY enable mutation testing (e.g. mutmut/Stryker) in its
`<stack>-standards.md`; it is not a mandatory per-slice cost.
