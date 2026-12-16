# Definition of Done

A slice is done only when ALL of these hold. "I edited the files" is NOT done.

1. **Scope respected.** Only the slice's spec was implemented — no future features, no unrelated refactors.
   Out-of-scope items were left alone.
2. **Code standards met.** Follows [coding-standards.md](./coding-standards.md): self-documenting names, almost
   no comments (and never a spec/ticket ID or filename header in one), files under 300 lines, no duplication,
   shared logic extracted at the rule of three.
3. **Contracts hold.** Any inter-component record validates against `packages/` schemas; code derives from the
   schema, never redefines it.
4. **Tests present, green, and within budget.** Per [testing-standards.md](./testing-standards.md): one test
   per named behaviour (happy + named edges + failures + idempotency), each tagged to its behaviour; existing
   tests extended rather than duplicated; slow tests consolidated by journey. Contract records re-validate.
5. **AC-traceability + anti-sprawl gate passed.** Every test maps to exactly one named behaviour; no test
   duplicates existing coverage; no uncovered named behaviour remains.
6. **Verification commands pass.** The spec's own Verification block was run and every command passed — report
   the actual output.
7. **Checks run.** Lint + type + test all pass. Any check that could not run is reported with the reason, never
   silently skipped.
8. **No fabrication / honesty held.** No invented values; failures are visible, not swallowed.
9. **Living docs synced — present-tense.** Facts a fresh agent needs are routed to their single home via
   `sync-living-docs`; AGENTS.md/README/architecture read as present state, with no changelog/backlog lines.
10. **Status synced.** The slice's Status in its spec + `docs/backlog/BACKLOG.md` row match reality.
11. **Evidence reported.** State what changed, what was verified (with output), what was skipped, and known
    limitations. Never claim "passing" without the command output.
12. **Committed.** A completed, verified slice is committed before the next begins.

If any item fails, the slice is not done — fix it or surface the blocker. Do not report success.
